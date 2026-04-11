package com.epam.finaltask.model;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity
@Table(name = "users")
public class User implements UserDetails {

	@Id
	@Column(name = "user_id")
	@GeneratedValue
    private UUID id;

	@Column(name = "username")
    private String username;

	@Column(name = "password")
    private String password;

	@Enumerated(EnumType.STRING)
	@Column(name = "role")
    private Role role;

	@Column(name = "phone_number")
	private String phoneNumber;

	@Column(name = "balance")
	private BigDecimal balance;

	@Column(name = "is_active")
	private boolean active;
	@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
	@JsonManagedReference
    private List<Voucher> vouchers;


	public User() {
	}

	public User(UUID id, String username, String password, Role role, String phoneNumber, BigDecimal balance, boolean active, List<Voucher> vouchers) {
		this.id = id;
		this.username = username;
		this.password = password;
		this.role = role;
		this.phoneNumber = phoneNumber;
		this.balance = balance;
		this.active = active;
		this.vouchers = vouchers;
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return this.isActive();
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return this.role.getAuthorities();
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

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public List<Voucher> getVouchers() {
		return vouchers;
	}

	public void setVouchers(List<Voucher> vouchers) {
		this.vouchers = vouchers;
	}
}
