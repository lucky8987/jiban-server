package com.jiban.server.controller;

import com.openai.models.chat.completions.ChatCompletion;
import com.jiban.server.dto.AiChatRequest;
import com.jiban.server.dto.Result;
import com.jiban.server.entity.User;
import com.jiban.server.service.ApiKeyService;
import com.jiban.server.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;
    private final ApiKeyService apiKeyService;

    @GetMapping("/chat")
    public Result<ChatCompletion> chat(Authentication authentication,
                                       @RequestParam String message,
                                       @RequestParam(required = false) String model,
                                       @RequestParam(required = false) Integer maxTokens) {
        String apiKey = (String) authentication.getCredentials();
        User user = apiKeyService.validateApiKey(apiKey);

        AiChatRequest request = new AiChatRequest();
        request.setMessage(message);
        request.setModel(model);
        request.setMaxTokens(maxTokens);

        return Result.ok(aiService.chat(user, request));
    }
}
