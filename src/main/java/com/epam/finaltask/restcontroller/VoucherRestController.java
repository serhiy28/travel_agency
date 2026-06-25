package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.ApiResponse;
import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.service.LocalizationService;
import com.epam.finaltask.service.UserService;
import com.epam.finaltask.service.VoucherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherRestController {

    private final VoucherService voucherService;
    private final UserService userService;
    private final LocalizationService localizationService;

    public VoucherRestController(
            VoucherService voucherService,
            UserService userService,
            LocalizationService localizationService
    ) {
        this.voucherService = voucherService;
        this.userService = userService;
        this.localizationService = localizationService;
    }

    @PostMapping({"", "/"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VoucherDTO>> create(@Valid @RequestBody VoucherDTO voucherDTO) {
        VoucherDTO createdVoucher = voucherService.create(voucherDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(localizationService.getMessage("voucher.created"), createdVoucher));
    }

    @GetMapping({"/user/{userId}", "/userId/{userId}"})
    public ResponseEntity<ApiResponse<List<VoucherDTO>>> findAllByUserId(@PathVariable("userId") String userId) {
        return ResponseEntity.ok(
                ApiResponse.success(localizationService.getMessage("voucher.list.fetched"), voucherService.findAllByUserId(userId))
        );
    }

    @RequestMapping(value = {"/{voucherId}", "/update/{voucherId}"}, method = {RequestMethod.PATCH, RequestMethod.PUT})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VoucherDTO>> update(
            @PathVariable("voucherId") String id,
            @RequestBody VoucherDTO voucherDTO
    ) {
        VoucherDTO updatedVoucher = voucherService.update(id, voucherDTO);
        return ResponseEntity.ok(ApiResponse.success(localizationService.getMessage("voucher.updated"), updatedVoucher));
    }

    @DeleteMapping({"/{voucherId}", "/delete/{voucherId}"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable("voucherId") String voucherId) {
        voucherService.delete(voucherId);
        return ResponseEntity.ok(ApiResponse.success(localizationService.getMessage("voucher.deleted", voucherId)));
    }

    @GetMapping("/tourType/{tourType}")
    public ResponseEntity<ApiResponse<List<VoucherDTO>>> findAllByTourType(@PathVariable("tourType") TourType tourType) {
        return ResponseEntity.ok(
                ApiResponse.success(localizationService.getMessage("voucher.list.fetched"), voucherService.findAllByTourType(tourType))
        );
    }

    @GetMapping("/transferType/{transferType}")
    public ResponseEntity<ApiResponse<List<VoucherDTO>>> findAllByTransferType(
            @PathVariable("transferType") TransferType transferType
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        localizationService.getMessage("voucher.list.fetched"),
                        voucherService.findAllByTransferType(String.valueOf(transferType))
                )
        );
    }

    @GetMapping("/price/{price}")
    public ResponseEntity<ApiResponse<List<VoucherDTO>>> findAllByPrice(@PathVariable("price") Double price) {
        return ResponseEntity.ok(
                ApiResponse.success(localizationService.getMessage("voucher.list.fetched"), voucherService.findAllByPrice(price))
        );
    }

    @GetMapping("/hotelType/{hotelType}")
    public ResponseEntity<ApiResponse<List<VoucherDTO>>> findAllByHotelType(
            @PathVariable("hotelType") HotelType hotelType
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(localizationService.getMessage("voucher.list.fetched"), voucherService.findAllByHotelType(hotelType))
        );
    }

    @GetMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<VoucherDTO>> getById(@PathVariable("voucherId") String voucherId) {
        return ResponseEntity.ok(
                ApiResponse.success(localizationService.getMessage("voucher.list.fetched"), voucherService.getById(voucherId))
        );
    }

    @GetMapping({"", "/"})
    public ResponseEntity<ApiResponse<List<VoucherDTO>>> findAll(
            @RequestParam(required = false) String tourType,
            @RequestParam(required = false) String transferType,
            @RequestParam(required = false) String hotelType,
            @RequestParam(required = false) Double maxPrice
    ) {
        List<VoucherDTO> vouchers = voucherService.findAll()
                .stream()
                .filter(voucher -> matches(voucher.getTourType(), tourType))
                .filter(voucher -> matches(voucher.getTransferType(), transferType))
                .filter(voucher -> matches(voucher.getHotelType(), hotelType))
                .filter(voucher -> maxPrice == null || voucher.getPrice() <= maxPrice)
                .toList();

        return ResponseEntity.ok(
                ApiResponse.success(localizationService.getMessage("voucher.list.fetched"), vouchers)
        );
    }

    @PatchMapping({"/{voucherId}/status", "/{voucherId}/hot-status", "/changeHotStatus/{voucherId}"})
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VoucherDTO>> changeHotStatus(
            @PathVariable("voucherId") String id,
            @RequestBody VoucherDTO voucherDTO
    ) {
        VoucherDTO updatedVoucher = voucherService.changeHotStatus(id, voucherDTO);
        return ResponseEntity.ok(ApiResponse.success(localizationService.getMessage("voucher.hot.changed"), updatedVoucher));
    }

    @PatchMapping("/{voucherId}/voucher-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VoucherDTO>> changeVoucherStatus(
            @PathVariable("voucherId") String id,
            @RequestBody VoucherDTO voucherDTO
    ) {
        VoucherDTO updatedVoucher = voucherService.changeVoucherStatus(id, voucherDTO);
        return ResponseEntity.ok(
                ApiResponse.success(localizationService.getMessage("voucher.status.changed"), updatedVoucher)
        );
    }

    @PutMapping("/{id}/order/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<VoucherDTO>> orderVoucher(
            @PathVariable("id") String id,
            @PathVariable("userId") String userId
    ) {
        VoucherDTO orderedVoucher = voucherService.order(id, userId);
        return ResponseEntity.ok(ApiResponse.success(localizationService.getMessage("voucher.ordered"), orderedVoucher));
    }

    @PostMapping("/{id}/order")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<VoucherDTO>> orderVoucherForCurrentUser(
            @PathVariable("id") String id,
            Authentication authentication
    ) {
        UserDTO currentUser = userService.getUserByUsername(authentication.getName());
        VoucherDTO orderedVoucher = voucherService.order(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(localizationService.getMessage("voucher.ordered"), orderedVoucher));
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<VoucherDTO>> payVoucherForCurrentUser(
            @PathVariable("id") String id,
            Authentication authentication
    ) {
        UserDTO currentUser = userService.getUserByUsername(authentication.getName());
        VoucherDTO paidVoucher = voucherService.pay(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(localizationService.getMessage("voucher.paid"), paidVoucher));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<VoucherDTO>> cancelVoucherForCurrentUser(
            @PathVariable("id") String id,
            Authentication authentication
    ) {
        UserDTO currentUser = userService.getUserByUsername(authentication.getName());
        VoucherDTO canceledVoucher = voucherService.cancel(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(localizationService.getMessage("voucher.canceled"), canceledVoucher));
    }

    private boolean matches(String actualValue, String expectedValue) {
        return expectedValue == null
                || expectedValue.isBlank()
                || (actualValue != null && actualValue.equalsIgnoreCase(expectedValue));
    }
}
