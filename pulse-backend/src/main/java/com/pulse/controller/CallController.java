package com.pulse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pulse.dto.CallResponse;
import com.pulse.dto.EndCallResponse;
import com.pulse.dto.HeartbeatRequest;
import com.pulse.dto.HeartbeatResponse;
import com.pulse.dto.StartCallRequest;
import com.pulse.service.CallService;

@RestController
@RequestMapping("/api/calls")
public class CallController {
	private final CallService callService;

	public CallController(CallService callService) {
		this.callService = callService;
	}

	@PostMapping("/start")
	public ResponseEntity<CallResponse> startCall(@RequestBody StartCallRequest request) {

		CallResponse response = callService.startCall(request.getUserId(), request.getListenerId());

		return ResponseEntity.ok(response);
	}

	@PostMapping("/heartbeat")
	public ResponseEntity<HeartbeatResponse> heartbeat(@RequestBody HeartbeatRequest request) {

		HeartbeatResponse response = callService.processHeartbeat(request.getCallId());

		return ResponseEntity.ok(response);
	}

	@PostMapping("/{callId}/end")
	public EndCallResponse endCall(@PathVariable Long callId) {
		return callService.endCall(callId);
	}

	@GetMapping("/active")
	public ResponseEntity<CallResponse> getActiveCall(@RequestParam Long userId) {

		CallResponse response = callService.getActiveCall(userId);
		return ResponseEntity.ok(response);
	}
}
