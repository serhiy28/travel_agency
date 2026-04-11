package com.epam.finaltask.controller;

import com.epam.finaltask.auth.AuthenticationRequest;
import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.service.LocalizationService;
import com.epam.finaltask.service.UserService;
import com.epam.finaltask.service.VoucherService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
@RequestMapping
public class PageController {

    private final VoucherService voucherService;
    private final UserService userService;
    private final LocalizationService localizationService;

    public PageController(
            VoucherService voucherService,
            UserService userService,
            LocalizationService localizationService
    ) {
        this.voucherService = voucherService;
        this.userService = userService;
        this.localizationService = localizationService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String tourType,
            @RequestParam(required = false) String transferType,
            @RequestParam(required = false) String hotelType,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String logout,
            Model model,
            Authentication authentication
    ) {
        populateCommonModel(model, authentication);

        List<VoucherDTO> vouchers = voucherService.findAll()
                .stream()
                .filter(voucher -> isBlank(tourType) || Objects.equals(voucher.getTourType(), tourType))
                .filter(voucher -> isBlank(transferType) || Objects.equals(voucher.getTransferType(), transferType))
                .filter(voucher -> isBlank(hotelType) || Objects.equals(voucher.getHotelType(), hotelType))
                .filter(voucher -> maxPrice == null || voucher.getPrice() <= maxPrice)
                .collect(Collectors.toList());

        if (logout != null) {
            model.addAttribute("successMessage", localizationService.getMessage("auth.logout.success"));
        }
        model.addAttribute("pageTitle", localizationService.getMessage("ui.home.title"));
        model.addAttribute("vouchers", vouchers);
        model.addAttribute("selectedTourType", defaultString(tourType));
        model.addAttribute("selectedTransferType", defaultString(transferType));
        model.addAttribute("selectedHotelType", defaultString(hotelType));
        model.addAttribute("selectedMaxPrice", maxPrice);
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        populateCommonModel(model, authentication);
        UserDTO currentUser = getCurrentUser(authentication);

        model.addAttribute("pageTitle", localizationService.getMessage("ui.dashboard.title"));
        model.addAttribute("orderedVouchers", voucherService.findAllByUserId(currentUser.getId()));
        model.addAttribute("catalogVouchers", voucherService.findAll());

        if (isManager(authentication) || isAdmin(authentication)) {
            model.addAttribute("manageableVouchers", voucherService.findAll());
        }
        if (isAdmin(authentication)) {
            model.addAttribute("users", userService.findAllUsers());
        }
        return "user/dashboard";
    }

    @GetMapping("/auth/sign-in")
    public String signIn(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String registered,
            @RequestParam(required = false) String logout,
            Model model
    ) {
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new AuthenticationRequest());
        }
        if (error != null) {
            model.addAttribute("errorMessage", localizationService.getMessage("auth.invalid.credentials"));
        }
        if (registered != null) {
            model.addAttribute("successMessage", localizationService.getMessage("auth.register.success"));
        }
        if (logout != null) {
            model.addAttribute("successMessage", localizationService.getMessage("auth.logout.success"));
        }
        model.addAttribute("pageTitle", localizationService.getMessage("ui.auth.signin.title"));
        return "auth/sign-in";
    }

    @GetMapping("/auth/sign-up")
    public String signUp(Model model) {
        if (!model.containsAttribute("registrationForm")) {
            model.addAttribute("registrationForm", new UserDTO());
        }
        model.addAttribute("pageTitle", localizationService.getMessage("ui.auth.signup.title"));
        return "auth/sign-up";
    }

    @PostMapping("/auth/sign-up")
    public String register(
            @Valid @ModelAttribute("registrationForm") UserDTO registrationForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", localizationService.getMessage("ui.auth.signup.title"));
            return "auth/sign-up";
        }

        try {
            userService.register(registrationForm);
            redirectAttributes.addAttribute("registered", "true");
            return "redirect:/auth/sign-in";
        } catch (IllegalStateException exception) {
            bindingResult.reject("registration", localizationService.resolveMessage(exception.getMessage(), registrationForm.getUsername()));
            model.addAttribute("pageTitle", localizationService.getMessage("ui.auth.signup.title"));
            return "auth/sign-up";
        }
    }

    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    @PostMapping("/dashboard/vouchers/{voucherId}/order")
    public String orderVoucher(
            @PathVariable String voucherId,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        UserDTO currentUser = getCurrentUser(authentication);
        voucherService.order(voucherId, currentUser.getId());
        redirectAttributes.addFlashAttribute("successMessage", localizationService.getMessage("voucher.ordered"));
        return "redirect:/dashboard";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping("/dashboard/vouchers/{voucherId}/hot")
    public String changeHotStatus(
            @PathVariable String voucherId,
            @RequestParam boolean isHot,
            @RequestParam(defaultValue = "/dashboard") String redirectTo,
            RedirectAttributes redirectAttributes
    ) {
        VoucherDTO voucherDTO = new VoucherDTO();
        voucherDTO.setIsHot(isHot);
        voucherService.changeHotStatus(voucherId, voucherDTO);
        redirectAttributes.addFlashAttribute("successMessage", localizationService.getMessage("voucher.hot.changed"));
        return "redirect:" + safeRedirectTarget(redirectTo);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping("/dashboard/vouchers/{voucherId}/status")
    public String changeVoucherStatus(
            @PathVariable String voucherId,
            @RequestParam String status,
            @RequestParam(defaultValue = "/dashboard") String redirectTo,
            RedirectAttributes redirectAttributes
    ) {
        VoucherDTO voucherDTO = new VoucherDTO();
        voucherDTO.setStatus(status);
        voucherService.changeVoucherStatus(voucherId, voucherDTO);
        redirectAttributes.addFlashAttribute("successMessage", localizationService.getMessage("voucher.status.changed"));
        return "redirect:" + safeRedirectTarget(redirectTo);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/dashboard/users/{userId}/status")
    public String changeUserStatus(
            @PathVariable String userId,
            @RequestParam boolean active,
            RedirectAttributes redirectAttributes
    ) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(userId);
        userDTO.setActive(active);
        userService.changeAccountStatus(userDTO);
        redirectAttributes.addFlashAttribute("successMessage", localizationService.getMessage("user.status.changed"));
        return "redirect:/dashboard";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/vouchers/new")
    public String createVoucherPage(Model model, Authentication authentication) {
        populateCommonModel(model, authentication);
        if (!model.containsAttribute("voucherForm")) {
            VoucherDTO voucherDTO = new VoucherDTO();
            voucherDTO.setStatus(VoucherStatus.REGISTERED.name());
            voucherDTO.setIsHot(Boolean.FALSE);
            model.addAttribute("voucherForm", voucherDTO);
        }
        populateVoucherFormModel(
                model,
                localizationService.getMessage("ui.form.voucher.create"),
                "/admin/vouchers/new",
                localizationService.getMessage("ui.form.create")
        );
        return "admin/voucher-form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/vouchers/new")
    public String createVoucher(
            @Valid @ModelAttribute("voucherForm") VoucherDTO voucherForm,
            BindingResult bindingResult,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        populateCommonModel(model, authentication);
        if (bindingResult.hasErrors()) {
            populateVoucherFormModel(
                    model,
                    localizationService.getMessage("ui.form.voucher.create"),
                    "/admin/vouchers/new",
                    localizationService.getMessage("ui.form.create")
            );
            return "admin/voucher-form";
        }
        voucherService.create(voucherForm);
        redirectAttributes.addFlashAttribute("successMessage", localizationService.getMessage("voucher.created"));
        return "redirect:/dashboard";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/vouchers/{voucherId}/edit")
    public String editVoucherPage(@PathVariable String voucherId, Model model, Authentication authentication) {
        populateCommonModel(model, authentication);
        if (!model.containsAttribute("voucherForm")) {
            model.addAttribute("voucherForm", voucherService.getById(voucherId));
        }
        populateVoucherFormModel(
                model,
                localizationService.getMessage("ui.form.voucher.edit"),
                "/admin/vouchers/" + voucherId + "/edit",
                localizationService.getMessage("ui.form.save")
        );
        model.addAttribute("voucherId", voucherId);
        return "admin/voucher-form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/vouchers/{voucherId}/edit")
    public String editVoucher(
            @PathVariable String voucherId,
            @Valid @ModelAttribute("voucherForm") VoucherDTO voucherForm,
            BindingResult bindingResult,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        populateCommonModel(model, authentication);
        if (bindingResult.hasErrors()) {
            populateVoucherFormModel(
                    model,
                    localizationService.getMessage("ui.form.voucher.edit"),
                    "/admin/vouchers/" + voucherId + "/edit",
                    localizationService.getMessage("ui.form.save")
            );
            model.addAttribute("voucherId", voucherId);
            return "admin/voucher-form";
        }
        voucherService.update(voucherId, voucherForm);
        redirectAttributes.addFlashAttribute("successMessage", localizationService.getMessage("voucher.updated"));
        return "redirect:/dashboard";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/vouchers/{voucherId}/delete")
    public String deleteVoucher(
            @PathVariable String voucherId,
            @RequestParam(defaultValue = "/dashboard") String redirectTo,
            RedirectAttributes redirectAttributes
    ) {
        voucherService.delete(voucherId);
        redirectAttributes.addFlashAttribute("successMessage", localizationService.getMessage("voucher.deleted", voucherId));
        return "redirect:" + safeRedirectTarget(redirectTo);
    }

    @ModelAttribute("tourTypes")
    public TourType[] tourTypes() {
        return TourType.values();
    }

    @ModelAttribute("transferTypes")
    public TransferType[] transferTypes() {
        return TransferType.values();
    }

    @ModelAttribute("hotelTypes")
    public HotelType[] hotelTypes() {
        return HotelType.values();
    }

    @ModelAttribute("voucherStatuses")
    public VoucherStatus[] voucherStatuses() {
        return VoucherStatus.values();
    }

    private void populateCommonModel(Model model, Authentication authentication) {
        boolean authenticated = isAuthenticated(authentication);
        model.addAttribute("authenticated", authenticated);
        model.addAttribute("isAdmin", isAdmin(authentication));
        model.addAttribute("isManager", isManager(authentication));
        if (authenticated) {
            UserDTO currentUser = getCurrentUser(authentication);
            model.addAttribute("currentUser", currentUser);
        }
    }

    private void populateVoucherFormModel(Model model, String title, String formAction, String submitLabel) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", formAction);
        model.addAttribute("submitLabel", submitLabel);
    }

    private UserDTO getCurrentUser(Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            throw new IllegalStateException("Authenticated user is required");
        }
        return userService.getUserByUsername(authentication.getName());
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private boolean isAdmin(Authentication authentication) {
        return isAuthenticated(authentication)
                && authentication.getAuthorities().stream().anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private boolean isManager(Authentication authentication) {
        return isAuthenticated(authentication)
                && authentication.getAuthorities().stream().anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    private String safeRedirectTarget(String redirectTo) {
        if (redirectTo == null || redirectTo.isBlank()) {
            return "/dashboard";
        }
        if (!redirectTo.startsWith("/") || redirectTo.startsWith("//")) {
            return "/dashboard";
        }
        return redirectTo;
    }
}
