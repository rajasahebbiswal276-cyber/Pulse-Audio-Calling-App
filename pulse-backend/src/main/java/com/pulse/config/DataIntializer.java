
package com.pulse.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.pulse.entity.Listener;
import com.pulse.entity.User;
import com.pulse.entity.Wallet;
import com.pulse.repository.ListenerRepository;
import com.pulse.repository.UserRepository;
import com.pulse.repository.WalletRepository;

@Configuration
public class DataIntializer {

    @Bean
    CommandLineRunner intializeData(
            UserRepository userRepository,
            WalletRepository walletRepository,
            ListenerRepository listenerRepository) {

        return args -> {

            User user = userRepository.findByPhone("+910000000001")
                    .orElseGet(() -> userRepository.save(
                            new User("+910000000001", "Caller")));

            if (walletRepository.findByUserId(user.getId()).isEmpty()) {
                Wallet wallet = new Wallet(user);
                wallet.setBalance(BigDecimal.ZERO);
                walletRepository.save(wallet);
            }

            Listener listener = listenerRepository.findByName("Asha")
                    .orElseGet(() -> listenerRepository.save(
                            new Listener("Asha", true)));

            System.out.println("================================");
            System.out.println("PULSE INITIAL DATA CREATED");
            System.out.println("Caller: +910000000001");
            System.out.println("Caller ID: " + user.getId());
            System.out.println("Initial Wallet: Rs. 0");
            System.out.println("Listener: " + listener.getName());
            System.out.println("Listener ID: " + listener.getId());
            System.out.println("================================");
        };
    }
}
