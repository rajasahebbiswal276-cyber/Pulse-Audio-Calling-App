package com.pulse.dto;

public class StartCallRequest {
	private Long userId;
	private Long listenerId;

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getListenerId() {
		return listenerId;
	}

	public void setListenerId(Long listenerId) {
		this.listenerId = listenerId;
	}
}
