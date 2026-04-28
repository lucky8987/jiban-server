package com.jiban.server.controller;

import com.jiban.server.dto.LoginRequest;
import com.jiban.server.dto.LoginResponse;
import com.jiban.server.dto.RegisterRequest;
import com.jiban.server.dto.Result;
import com.jiban.server.entity.User;
import com.jiban.server.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request);
        return Result.ok(Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "apiKey", user.getApiKey(),
                "apiKeyExpireAt", user.getApiKeyExpireAt()
        ));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }
}
