package com.pulse.dto;

import java.math.BigDecimal;

public class WalletResponse {
	private Long userId;
	private BigDecimal balance;
	private String message;

	public WalletResponse(Long userId, BigDecimal balance, String message) {
		this.userId = userId;
		this.balance = balance;
		this.message = message;
	}

	public Long getUserId() {
		return userId;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public String getMessage() {
		return message;
	}
}
