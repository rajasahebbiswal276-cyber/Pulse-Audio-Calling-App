package com.pulse.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pulse.dto.WalletResponse;
import com.pulse.entity.User;
import com.pulse.entity.Wallet;
import com.pulse.repository.UserRepository;
import com.pulse.repository.WalletRepository;

@Service
public class WalletService {
	private final UserRepository userRepository;
	private final WalletRepository walletRepository;

	public WalletService(UserRepository userRepository, WalletRepository walletRepository) {
		this.userRepository = userRepository;
		this.walletRepository = walletRepository;
	}

	@Transactional
	public WalletResponse topUp(Long userId, BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new RuntimeException("Top-up amount must be greater than zero");
		}

		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

		Wallet wallet = walletRepository.findByUserId(userId)
				.orElseThrow(() -> new RuntimeException("Wallet not found"));

		BigDecimal newBalance = wallet.getBalance().add(amount);

		wallet.setBalance(newBalance);

		walletRepository.save(wallet);

		return new WalletResponse(user.getId(), wallet.getBalance(), "Wallet topped up successfully");
	}

}
