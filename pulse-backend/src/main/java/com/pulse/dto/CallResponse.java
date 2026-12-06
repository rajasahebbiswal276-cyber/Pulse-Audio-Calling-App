package com.pulse.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CallResponse {
	private Long callId;
	private String status;
	private LocalDateTime startTime;
	private BigDecimal balance;
	private String message;

	public CallResponse(Long callId, String status, LocalDateTime startTime, BigDecimal balance, String message) {
		this.callId = callId;
		this.status = status;
		this.startTime = startTime;
		this.balance = balance;
		this.message = message;
	}

	public Long getCallId() {
		return callId;
	}

	public String getStatus() {
		return status;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public String getMessage() {
		return message;
	}
}
