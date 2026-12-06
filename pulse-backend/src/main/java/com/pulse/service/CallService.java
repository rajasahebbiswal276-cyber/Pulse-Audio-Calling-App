package com.pulse.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pulse.dto.CallResponse;
import com.pulse.dto.EndCallResponse;
import com.pulse.dto.HeartbeatResponse;
import com.pulse.entity.Call;
import com.pulse.entity.Listener;
import com.pulse.entity.User;
import com.pulse.entity.Wallet;
import com.pulse.repository.CallRepository;
import com.pulse.repository.ListenerRepository;
import com.pulse.repository.UserRepository;
import com.pulse.repository.WalletRepository;

@Service
public class CallService {
	private final CallRepository callRepository;
	private final UserRepository userRepository;
	private final ListenerRepository listenerRepository;
	private final WalletRepository walletRepository;

	public CallService(CallRepository callRepository, UserRepository userRepository,
			ListenerRepository listenerRepository, WalletRepository walletRepository) {

		this.callRepository = callRepository;
		this.userRepository = userRepository;
		this.listenerRepository = listenerRepository;
		this.walletRepository = walletRepository;
	}

	@Transactional
	public CallResponse startCall(Long userId, Long listenerId) {

		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Caller not found"));

		Listener listener = listenerRepository.findById(listenerId)
				.orElseThrow(() -> new RuntimeException("Listener not found"));

		if (!listener.isAvailable()) {
			throw new RuntimeException("Listener is not available");
		}

		Wallet wallet = walletRepository.findByUserId(userId)
				.orElseThrow(() -> new RuntimeException("Wallet not found"));

		if (wallet.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
			throw new RuntimeException("Insufficient wallet balance");
		}

		boolean alreadyActive = callRepository.existsByCallerIdAndStatus(userId, "ACTIVE");

		if (alreadyActive) {
			throw new RuntimeException("Caller already has an active call");
		}

		Call call = new Call();

		call.setCaller(user);
		call.setListener(listener);
		call.setStartTime(LocalDateTime.now());
		call.setStatus("ACTIVE");
		call.setTotalCharged(BigDecimal.ZERO);
		call.setLastBilledMinute(0);

		Call savedCall = callRepository.save(call);

		return new CallResponse(savedCall.getId(), savedCall.getStatus(), savedCall.getStartTime(), wallet.getBalance(),
				"Call started successfully");
	}

	@Transactional
	public HeartbeatResponse processHeartbeat(Long callId) {

		Call call = callRepository.findById(callId).orElseThrow(() -> new RuntimeException("Call not found"));

		if (!"ACTIVE".equals(call.getStatus())) {
			throw new RuntimeException("Call is not active");
		}

		Long userId = call.getCaller().getId();

		Wallet wallet = walletRepository.findByUserId(userId)
				.orElseThrow(() -> new RuntimeException("Wallet not found"));

		LocalDateTime now = LocalDateTime.now();

		long elapsedSeconds = Duration.between(call.getStartTime(), now).getSeconds();

		long requiredMinutes = (elapsedSeconds + 59) / 60;

		long minutesToCharge = requiredMinutes - call.getLastBilledMinute();

		BigDecimal charge = BigDecimal.valueOf(Math.max(0, minutesToCharge));

		BigDecimal currentBalance = wallet.getBalance();

		if (charge.compareTo(currentBalance) > 0) {
			charge = currentBalance;
		}

		BigDecimal newBalance = currentBalance.subtract(charge);
		wallet.setBalance(newBalance);
		walletRepository.save(wallet);

		call.setTotalCharged(call.getTotalCharged().add(charge));

		call.setLastBilledMinute(call.getLastBilledMinute() + charge.longValue());

		if (newBalance.compareTo(BigDecimal.ZERO) <= 0) {

			call.setStatus("COMPLETED");
			call.setEndTime(now);

			callRepository.save(call);

			return new HeartbeatResponse(call.getId(), elapsedSeconds, call.getTotalCharged(), newBalance,
					call.getStatus(), "Call automatically ended because wallet balance is zero");
		}

		callRepository.save(call);

		return new HeartbeatResponse(call.getId(), elapsedSeconds, call.getTotalCharged(), newBalance, call.getStatus(),
				"Heartbeat processed successfully");
	}

	@Transactional
	public EndCallResponse endCall(Long callId) {

		Call call = callRepository.findById(callId).orElseThrow(() -> new RuntimeException("Call not found"));

		if (!"ACTIVE".equals(call.getStatus())) {
			throw new RuntimeException("Call is not active");
		}

		Long userId = call.getCaller().getId();

		Wallet wallet = walletRepository.findByUserId(userId)
				.orElseThrow(() -> new RuntimeException("Wallet not found"));

		LocalDateTime now = LocalDateTime.now();

		long elapsedSeconds = Duration.between(call.getStartTime(), now).getSeconds();

		long requiredMinutes = (elapsedSeconds + 59) / 60;

		long minutesToCharge = requiredMinutes - call.getLastBilledMinute();

		BigDecimal additionalCharge = BigDecimal.valueOf(Math.max(0, minutesToCharge));

		BigDecimal currentBalance = wallet.getBalance();

		if (additionalCharge.compareTo(currentBalance) > 0) {
			additionalCharge = currentBalance;
		}

		BigDecimal newBalance = currentBalance.subtract(additionalCharge);

		wallet.setBalance(newBalance);
		walletRepository.save(wallet);

		call.setTotalCharged(call.getTotalCharged().add(additionalCharge));

		call.setLastBilledMinute(call.getLastBilledMinute() + additionalCharge.longValue());

		call.setStatus("COMPLETED");
		call.setEndTime(now);

		callRepository.save(call);

		return new EndCallResponse(call.getId(), call.getStatus(), call.getEndTime(), elapsedSeconds,
				call.getTotalCharged(), wallet.getBalance(), "Call ended successfully");
	}
	public CallResponse getActiveCall(Long userId) {

	    Call call = callRepository
	            .findByCallerIdAndStatus(userId, "ACTIVE")
	            .orElseThrow(() -> new RuntimeException("No active call found"));

	    Wallet wallet = walletRepository.findByUserId(userId)
	            .orElseThrow(() -> new RuntimeException("Wallet not found"));

	    return new CallResponse(
	            call.getId(),
	            call.getStatus(),
	            call.getStartTime(),
	            wallet.getBalance(),
	            "Active call found"
	    );
	}
}
