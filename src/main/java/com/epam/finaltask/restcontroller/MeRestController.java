package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.BalanceRequest;
import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class MeRestController {

    private final UserService userService;

    public MeRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping({"", "/"})
    @PreAuthorize("isAuthenticated()")
    public UserDTO findCurrentUser(Authentication authentication) {
        return userService.getUserByUsername(authentication.getName());
    }

    @PostMapping({"/balance", "/balance/top-up"})
    @PreAuthorize("isAuthenticated()")
    public UserDTO topUpCurrentUserBalance(
            Authentication authentication,
            @Valid @RequestBody BalanceRequest balanceRequest
    ) {
        return userService.topUpBalance(authentication.getName(), balanceRequest.getAmount());
    }
}
