package com.pulse.dto;

import java.math.BigDecimal;

public class AuthResponse {
	private Long userId;
	private String phone;
	private String name;
	private BigDecimal balance;
	private String message;

	public AuthResponse(Long userId, String phone, String name, BigDecimal balance, String message) {
		super();
		this.userId = userId;
		this.phone = phone;
		this.name = name;
		this.balance = balance;
		this.message = message;
	}

	public AuthResponse() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

}
