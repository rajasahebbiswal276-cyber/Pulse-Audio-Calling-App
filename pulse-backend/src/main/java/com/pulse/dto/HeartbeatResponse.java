package com.pulse.dto;

import java.math.BigDecimal;

public class HeartbeatResponse {
	private Long callId;
	private long elapsedSeconds;
	private BigDecimal totalCharged;
	private BigDecimal balance;
	private String status;
	private String message;

	public HeartbeatResponse(Long callId, long elapsedSeconds, BigDecimal totalCharged, BigDecimal balance,
			String status, String message) {

		this.callId = callId;
		this.elapsedSeconds = elapsedSeconds;
		this.totalCharged = totalCharged;
		this.balance = balance;
		this.status = status;
		this.message = message;
	}

	public Long getCallId() {
		return callId;
	}

	public long getElapsedSeconds() {
		return elapsedSeconds;
	}

	public BigDecimal getTotalCharged() {
		return totalCharged;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public String getStatus() {
		return status;
	}

	public String getMessage() {
		return message;
	}
}
