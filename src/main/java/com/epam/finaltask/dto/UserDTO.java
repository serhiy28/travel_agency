package com.epam.finaltask.dto;

import java.util.List;

import com.epam.finaltask.model.Voucher;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserDTO {

	private String id;

	@NotBlank(message = "{validation.user.username.required}")
	private String username;

	@NotBlank(message = "{validation.user.password.required}")
	@Size(min = 6, message = "{validation.user.password.size}")
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private String password;

	private String role;

	private List<Voucher> vouchers;

	private String phoneNumber;

	private Double balance;

	private boolean active;

	public UserDTO() {
	}

	public UserDTO(
			String id,
			String username,
			String password,
			String role,
			List<Voucher> vouchers,
			String phoneNumber,
			Double balance,
			boolean active
	) {
		this.id = id;
		this.username = username;
		this.password = password;
		this.role = role;
		this.vouchers = vouchers;
		this.phoneNumber = phoneNumber;
		this.balance = balance;
		this.active = active;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public List<Voucher> getVouchers() {
		return vouchers;
	}

	public void setVouchers(List<Voucher> vouchers) {
		this.vouchers = vouchers;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public Double getBalance() {
		return balance;
	}

	public void setBalance(Double balance) {
		this.balance = balance;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
