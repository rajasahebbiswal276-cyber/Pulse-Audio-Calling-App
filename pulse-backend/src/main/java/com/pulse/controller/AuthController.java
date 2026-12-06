package com.pulse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pulse.dto.AuthResponse;
import com.pulse.dto.SendOtpRequest;
import com.pulse.dto.VerifyOtpRequest;
import com.pulse.service.OtpService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final OtpService otpService;

	public AuthController(OtpService otpService) {
		this.otpService = otpService;
	}

	@PostMapping("/send-otp")
	public ResponseEntity<String> sendOtp(@RequestBody SendOtpRequest request) {

		String otp = otpService.sendOtp(request.getPhone());

		return ResponseEntity.ok("Mock OTP sent successfully. OTP: " + otp);
	}

	@PostMapping("/verify-otp")
	public ResponseEntity<AuthResponse> verifyOtp(@RequestBody VerifyOtpRequest request) {

		AuthResponse response = otpService.verifyOtp(request.getPhone(), request.getOtp());

		return ResponseEntity.ok(response);
	}

}
