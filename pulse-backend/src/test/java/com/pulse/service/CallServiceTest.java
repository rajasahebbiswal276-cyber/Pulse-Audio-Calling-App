
package com.pulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pulse.entity.Call;
import com.pulse.entity.User;
import com.pulse.entity.Wallet;
import com.pulse.repository.CallRepository;
import com.pulse.repository.UserRepository;
import com.pulse.repository.ListenerRepository;
import com.pulse.repository.WalletRepository;

@ExtendWith(MockitoExtension.class)
class CallServiceTest {

    @Mock
    private CallRepository callRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ListenerRepository listenerRepository;

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private CallService callService;

    // Test 1: Two heartbeats in the same billing minute
    // must result in only one charge.
    @Test
    void duplicateHeartbeatShouldNotChargeTwice() {

        User user = new User();
        user.setId(1L);

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("10"));

        Call call = new Call();
        call.setId(1L);
        call.setCaller(user);
        call.setStatus("ACTIVE");
        call.setStartTime(LocalDateTime.now().minusSeconds(15));
        call.setTotalCharged(BigDecimal.ZERO);
        call.setLastBilledMinute(0);

        when(callRepository.findById(1L))
                .thenReturn(Optional.of(call));

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.of(wallet));

        // First heartbeat
        callService.processHeartbeat(1L);

        // Second heartbeat in the same minute
        callService.processHeartbeat(1L);

        assertEquals(0, wallet.getBalance().compareTo(
                new BigDecimal("9")));

        assertEquals(0, call.getTotalCharged().compareTo(
                new BigDecimal("1")));

        assertEquals(1L, call.getLastBilledMinute());

        verify(walletRepository, times(2)).save(wallet);
    }

    // Test 2: Call must automatically end when balance reaches zero.
    // A subsequent heartbeat must not deduct any additional money.
    @Test
    void callShouldAutomaticallyEndWhenWalletBalanceBecomesZero() {

        User user = new User();
        user.setId(1L);

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("1"));

        Call call = new Call();
        call.setId(2L);
        call.setCaller(user);
        call.setStatus("ACTIVE");
        call.setStartTime(LocalDateTime.now().minusSeconds(15));
        call.setTotalCharged(BigDecimal.ZERO);
        call.setLastBilledMinute(0);

        when(callRepository.findById(2L))
                .thenReturn(Optional.of(call));

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.of(wallet));

        // First heartbeat: charges ₹1 and automatically ends the call.
        var response = callService.processHeartbeat(2L);

        // Verify wallet balance is zero.
        assertEquals(0, wallet.getBalance().compareTo(
                BigDecimal.ZERO));

        // Verify call is completed.
        assertEquals("COMPLETED", call.getStatus());

        // Verify total charge is exactly ₹1.
        assertEquals(0, call.getTotalCharged().compareTo(
                new BigDecimal("1")));

        // Verify response status.
        assertEquals("COMPLETED", response.getStatus());

        // Save the balance after automatic termination.
        BigDecimal balanceAfterAutoEnd = wallet.getBalance();

        // A heartbeat after completion must fail.
        assertThrows(RuntimeException.class,
                () -> callService.processHeartbeat(2L));

        // Verify no additional deduction occurred.
        assertEquals(0, wallet.getBalance().compareTo(
                balanceAfterAutoEnd));

        assertEquals(0, call.getTotalCharged().compareTo(
                new BigDecimal("1")));

        // Wallet should have been saved only once.
        verify(walletRepository, times(1)).save(wallet);
    }

    // Test 3: A 61-second call must cost ₹2.
    @Test
    void callShouldChargeTwoRupeesFor61Seconds() {

        User user = new User();
        user.setId(1L);

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("10"));

        Call call = new Call();
        call.setId(3L);
        call.setCaller(user);
        call.setStatus("ACTIVE");
        call.setStartTime(LocalDateTime.now().minusSeconds(61));
        call.setTotalCharged(BigDecimal.ZERO);
        call.setLastBilledMinute(0);

        when(callRepository.findById(3L))
                .thenReturn(Optional.of(call));

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.of(wallet));

        var response = callService.processHeartbeat(3L);

        assertEquals(0, call.getTotalCharged().compareTo(
                new BigDecimal("2")));

        assertEquals(0, wallet.getBalance().compareTo(
                new BigDecimal("8")));

        assertEquals(2L, call.getLastBilledMinute());

        assertTrue(response.getElapsedSeconds() >= 61);
    }

    // Test 4: Manual hangup must charge any remaining started minute.
    @Test
    void manualEndShouldChargeRemainingStartedMinute() {

        User user = new User();
        user.setId(1L);

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("9"));

        Call call = new Call();
        call.setId(4L);
        call.setCaller(user);
        call.setStatus("ACTIVE");
        call.setStartTime(LocalDateTime.now().minusSeconds(61));
        call.setTotalCharged(new BigDecimal("1"));
        call.setLastBilledMinute(1);

        when(callRepository.findById(4L))
                .thenReturn(Optional.of(call));

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.of(wallet));

        var response = callService.endCall(4L);

        assertEquals("COMPLETED", call.getStatus());

        assertEquals(0, call.getTotalCharged().compareTo(
                new BigDecimal("2")));

        assertEquals(0, wallet.getBalance().compareTo(
                new BigDecimal("8")));

        assertNotNull(call.getEndTime());

        assertEquals("COMPLETED", response.getStatus());

        verify(walletRepository, times(1)).save(wallet);
    }
}
