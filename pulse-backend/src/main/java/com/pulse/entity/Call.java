package com.pulse.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "calls")
public class Call {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false)
	private User caller;

	@ManyToOne
	@JoinColumn(name = "listener_id", nullable = false)
	private Listener listener;

	private LocalDateTime startTime;

	private LocalDateTime endTime;

	private String status;

	@Column(precision = 10, scale = 2)
	private BigDecimal totalCharged = BigDecimal.ZERO;

	private long lastBilledMinute = 0;

	public Call() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getCaller() {
		return caller;
	}

	public void setCaller(User caller) {
		this.caller = caller;
	}

	public Listener getListener() {
		return listener;
	}

	public void setListener(Listener listener) {
		this.listener = listener;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getTotalCharged() {
		return totalCharged;
	}

	public void setTotalCharged(BigDecimal totalCharged) {
		this.totalCharged = totalCharged;
	}

	public long getLastBilledMinute() {
		return lastBilledMinute;
	}

	public void setLastBilledMinute(long lastBilledMinute) {
		this.lastBilledMinute = lastBilledMinute;
	}

}
