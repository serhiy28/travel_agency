package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.BalanceRequest;
import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping({"", "/"})
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDTO> findAllUsers() {
        return userService.findAllUsers();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UserDTO findCurrentUser(Authentication authentication) {
        return userService.getUserByUsername(authentication.getName());
    }

    @PostMapping({"/me/balance", "/me/balance/top-up"})
    @PreAuthorize("isAuthenticated()")
    public UserDTO topUpCurrentUserBalance(
            Authentication authentication,
            @Valid @RequestBody BalanceRequest balanceRequest
    ) {
        return userService.topUpBalance(authentication.getName(), balanceRequest.getAmount());
    }

    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #p0")
    public UserDTO findUserByUsername(@PathVariable("username") String username) {
        return userService.getUserByUsername(username);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDTO findUserById(@PathVariable("id") UUID id) {
        return userService.getUserById(id);
    }

    @PutMapping("/update/{username}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #p0")
    public UserDTO updateUser(@PathVariable("username") String username, @RequestBody UserDTO userDTO) {
        return userService.updateUser(username, userDTO);
    }

    @PatchMapping("/changeStatus")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDTO changeAccountStatus(@RequestBody UserDTO userDTO) {
        return userService.changeAccountStatus(userDTO);
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDTO changeUserRole(@PathVariable("id") UUID id, @RequestBody UserDTO userDTO) {
        return userService.changeUserRole(id, userDTO.getRole());
    }
}
