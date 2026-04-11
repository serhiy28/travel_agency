package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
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
}
