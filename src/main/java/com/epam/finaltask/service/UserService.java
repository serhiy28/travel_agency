package com.epam.finaltask.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.epam.finaltask.dto.UserDTO;

public interface UserService {
    UserDTO register(UserDTO userDTO);

    UserDTO updateUser(String username, UserDTO userDTO);

    UserDTO getUserByUsername(String username);
    List<UserDTO> findAllUsers();
    UserDTO changeAccountStatus(UserDTO userDTO);
    UserDTO changeUserRole(UUID id, String role);
    UserDTO getUserById(UUID id);
    UserDTO topUpBalance(String username, BigDecimal amount);
}
