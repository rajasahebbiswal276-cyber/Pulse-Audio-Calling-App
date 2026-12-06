package com.pulse.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EndCallResponse {
	private Long callId;
	private String status;
	private LocalDateTime endTime;
	private long elapsedSeconds;
	private BigDecimal totalCharged;
	private BigDecimal balance;
	private String message;

	public EndCallResponse(Long callId, String status, LocalDateTime endTime, long elapsedSeconds,
			BigDecimal totalCharged, BigDecimal balance, String message) {

		this.callId = callId;
		this.status = status;
		this.endTime = endTime;
		this.elapsedSeconds = elapsedSeconds;
		this.totalCharged = totalCharged;
		this.balance = balance;
		this.message = message;
	}

	public Long getCallId() {
		return callId;
	}

	public String getStatus() {
		return status;
	}

	public LocalDateTime getEndTime() {
		return endTime;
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

	public String getMessage() {
		return message;
	}
}
