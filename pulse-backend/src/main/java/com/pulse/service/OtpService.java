package com.pulse.service;

import org.springframework.stereotype.Service;

import com.pulse.dto.AuthResponse;
import com.pulse.entity.User;
import com.pulse.entity.Wallet;
import com.pulse.repository.UserRepository;
import com.pulse.repository.WalletRepository;

@Service
public class OtpService {
	private final UserRepository userRepository;
	private final WalletRepository walletRepository;

	public OtpService(UserRepository userRepository, WalletRepository walletRepository) {
		super();
		this.userRepository = userRepository;
		this.walletRepository = walletRepository;
	}

	public String sendOtp(String phone) {

		if (phone == null || phone.isBlank()) {
			throw new RuntimeException("Phone number is required");
		}

		if (!userRepository.existsByPhone(phone)) {
			throw new RuntimeException("User not found");
		}

		return "123456";
	}

	public AuthResponse verifyOtp(String phone, String otp) {

		if (phone == null || phone.isBlank()) {
			throw new RuntimeException("Phone number is required");
		}

		if (!"123456".equals(otp)) {
			throw new RuntimeException("Invalid OTP");
		}

		User user = userRepository.findByPhone(phone).orElseThrow(() -> new RuntimeException("User not found"));

		Wallet wallet = walletRepository.findByUserId(user.getId())
				.orElseThrow(() -> new RuntimeException("Wallet not found"));

		return new AuthResponse(user.getId(), user.getPhone(), user.getName(), wallet.getBalance(),
				"OTP verified successfully");
	}
}
