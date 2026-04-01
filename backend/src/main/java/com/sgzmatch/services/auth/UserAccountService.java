package com.sgzmatch.services.auth;

import com.sgzmatch.models.entity.UserAccount;
import com.sgzmatch.models.repo.UserAccountRepository;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserAccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public UserAccount register(String username, String email, String password) {
        userAccountRepository.findByUsername(username).ifPresent(u -> {
            throw new IllegalArgumentException("Username already exists");
        });
        UserAccount user = new UserAccount();
        user.setUsername(username.toLowerCase());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        return userAccountRepository.save(user);
    }

    public UserAccount login(String username, String password) {
        Optional<UserAccount> optional = userAccountRepository.findByUsername(username.toLowerCase());
        UserAccount user = optional.orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        return user;
    }

    public Long getCurrentUserId(String username) {
        return userAccountRepository.findByUsername(username.toLowerCase())
            .map(UserAccount::getId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
