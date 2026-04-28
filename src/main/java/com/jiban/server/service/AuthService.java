package com.jiban.server.service;

import com.jiban.server.dto.LoginRequest;
import com.jiban.server.dto.LoginResponse;
import com.jiban.server.dto.RegisterRequest;
import com.jiban.server.entity.User;
import com.jiban.server.repository.UserRepository;
import com.jiban.server.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int API_KEY_LENGTH = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public User register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("该手机号已注册");
        }

        String apiKey = generateApiKey();
        LocalDateTime now = LocalDateTime.now();

        User user = User.builder()
                .username(request.getUsername())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .apiKey(apiKey)
                .apiKeyExpireAt(now.plusDays(3))
                .invitationCode(request.getInvitationCode())
                .createdAt(now)
                .updatedAt(now)
                .build();

        return userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new IllegalArgumentException("手机号或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("手机号或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getApiKey());

        return LoginResponse.builder()
                .token(token)
                .username(user.getUsername())
                .apiKey(user.getApiKey())
                .apiKeyExpireAt(user.getApiKeyExpireAt())
                .build();
    }

    private String generateApiKey() {
        StringBuilder sb = new StringBuilder("sk-");
        for (int i = 0; i < API_KEY_LENGTH; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
