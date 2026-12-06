package com.pulse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pulse.dto.TopUpRequest;
import com.pulse.dto.WalletResponse;
import com.pulse.service.WalletService;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {
	private final WalletService walletService;

	public WalletController(WalletService walletService) {
		this.walletService = walletService;
	}

	@PostMapping("/top-up")
	public ResponseEntity<WalletResponse> topUp(@RequestBody TopUpRequest request) {

		WalletResponse response = walletService.topUp(request.getUserId(), request.getAmount());

		return ResponseEntity.ok(response);
	}
}
