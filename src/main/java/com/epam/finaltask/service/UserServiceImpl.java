package com.epam.finaltask.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

	private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public UserDTO register(UserDTO userDTO) {
		User user = userMapper.toUser(userDTO);

		if (userRepository.existsByUsername(user.getUsername())) {
			log.warn("Registration attempt for existing user '{}'", user.getUsername());
			throw new IllegalStateException("User with login " + user.getUsername() + " already exists!");
		}

		user.setPassword(passwordEncoder.encode(user.getPassword()));
		if (user.getRole() == null) {
			user.setRole(Role.USER);
		}
		if (user.getBalance() == null) {
			user.setBalance(BigDecimal.ZERO);
		}
		user.setActive(true);

		User savedUser = userRepository.save(user);
		log.info("User '{}' registered successfully", savedUser.getUsername());
		return userMapper.toUserDTO(savedUser);
	}

	@Override
	public UserDTO updateUser(String username, UserDTO userDTO) {
		User user = userRepository.findUserByUsername(username)
				.orElseThrow(() -> new RuntimeException("User with login " + username + " not found!"));

		boolean adminRequest = isCurrentUserAdmin();

		if (userDTO.getUsername() != null) {
			user.setUsername(userDTO.getUsername());
		}
		if (userDTO.getPassword() != null) {
			user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
		}
		if (userDTO.getPhoneNumber() != null) {
			user.setPhoneNumber(userDTO.getPhoneNumber());
		}
		if (adminRequest && userDTO.getBalance() != null) {
			user.setBalance(BigDecimal.valueOf(userDTO.getBalance()));
		}
		if (adminRequest && userDTO.getRole() != null) {
			user.setRole(Role.valueOf(userDTO.getRole()));
		}

		User updatedUser = userRepository.save(user);
		log.info("User '{}' was updated by '{}'", username, currentPrincipalName());
		return userMapper.toUserDTO(updatedUser);
	}

	@Override
	public UserDTO getUserByUsername(String username) {
		User user = userRepository.findUserByUsername(username)
				.orElseThrow(() -> new RuntimeException("User with login " + username + " not found!"));
		log.info("User '{}' profile requested by '{}'", username, currentPrincipalName());
		return userMapper.toUserDTO(user);
	}

	@Override
	public List<UserDTO> findAllUsers() {
		log.info("All users requested by '{}'", currentPrincipalName());
		return userRepository.findAll()
				.stream()
				.map(userMapper::toUserDTO)
				.collect(Collectors.toList());
	}

	@Override
	public UserDTO changeAccountStatus(UserDTO userDTO) {
		User user = userRepository.findById(UUID.fromString(userDTO.getId()))
				.orElseThrow(() -> new RuntimeException("User with id " + userDTO.getId() + " not found!"));
		User mappedUser = userMapper.toUser(userDTO);
		user.setActive(mappedUser != null ? mappedUser.isActive() : userDTO.isActive());
		User savedUser = userRepository.save(user);
		log.info("User '{}' account status changed to {}", savedUser.getUsername(), savedUser.isActive());
		return userMapper.toUserDTO(savedUser);
	}

	@Override
	public UserDTO changeUserRole(UUID id, String role) {
		if (role == null || role.isBlank()) {
			throw new IllegalArgumentException("User role is required");
		}

		User user = userRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("User with id " + id + " not found!"));
		user.setRole(Role.valueOf(role.toUpperCase()));

		User savedUser = userRepository.save(user);
		log.info("User '{}' role changed to {}", savedUser.getUsername(), savedUser.getRole());
		return userMapper.toUserDTO(savedUser);
	}

	@Override
	public UserDTO getUserById(UUID id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("User with id " + id + " not found!"));
		log.info("User '{}' fetched by id request from '{}'", user.getUsername(), currentPrincipalName());
		return userMapper.toUserDTO(user);
	}

	@Override
	@Transactional
	public UserDTO topUpBalance(String username, BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("balance.amount.invalid");
		}

		User user = userRepository.findUserByUsername(username)
				.orElseThrow(() -> new RuntimeException("User with login " + username + " not found!"));

		BigDecimal currentBalance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
		user.setBalance(currentBalance.add(amount));

		User savedUser = userRepository.save(user);
		log.info("User '{}' topped up balance by {}", savedUser.getUsername(), amount);
		return userMapper.toUserDTO(savedUser);
	}

	private boolean isCurrentUserAdmin() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication != null
				&& authentication.getAuthorities().stream().anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
	}

	private String currentPrincipalName() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication != null ? authentication.getName() : "anonymous";
	}
}
