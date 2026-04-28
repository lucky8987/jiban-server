package com.jiban.server.service;

import com.jiban.server.entity.User;
import com.jiban.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final UserRepository userRepository;

    public User validateApiKey(String apiKey) {
        User user = userRepository.findByApiKey(apiKey)
                .orElseThrow(() -> new IllegalArgumentException("无效的API Key"));
        if (user.getApiKeyExpireAt() != null && LocalDateTime.now().isAfter(user.getApiKeyExpireAt())) {
            throw new IllegalArgumentException("API Key已过期");
        }
        return user;
    }

    public void validateTokenLimits(User user, int inputTokens, int requestedOutputTokens) {
        if (inputTokens > user.getMaxInputTokens()) {
            throw new IllegalArgumentException(
                    "输入token超限，最大允许" + user.getMaxInputTokens() + "，实际" + inputTokens);
        }
        if (requestedOutputTokens > user.getMaxOutputTokens()) {
            throw new IllegalArgumentException(
                    "输出token超限，最大允许" + user.getMaxOutputTokens() + "，请求" + requestedOutputTokens);
        }
    }
}
