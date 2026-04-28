package com.jiban.server.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.client.OpenAIClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.jiban.server.dto.AiChatRequest;
import com.jiban.server.entity.User;
import com.jiban.server.event.AiUsageEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final OpenAIClient openAIClient;
    private final ApiKeyService apiKeyService;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @Value("${ai.default-model:qwen-plus}")
    private String defaultModel;

    public ChatCompletion chat(User user, AiChatRequest request) {
        String model = request.getModel() != null ? request.getModel() : defaultModel;
        int maxTokens = request.getMaxTokens() != null ? request.getMaxTokens() : user.getMaxOutputTokens();

        int estimatedInputTokens = (int) (request.getMessage().length() / 1.5);
        apiKeyService.validateTokenLimits(user, estimatedInputTokens, maxTokens);

        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model(model)
                .maxCompletionTokens(maxTokens)
                .addUserMessage(request.getMessage())
                .build();

        ChatCompletion completion = openAIClient.chat().completions().create(params);

        publishUsageEvent(user, model, request.getMessage(), completion);

        return completion;
    }

    private void publishUsageEvent(User user, String model, String inputMessage, ChatCompletion completion) {
        try {
            String outputContent = completion.choices().stream()
                    .findFirst()
                    .flatMap(choice -> choice.message().content())
                    .orElse("");

            int inputTokens = completion.usage()
                    .map(u -> Math.toIntExact(u.promptTokens()))
                    .orElse(0);
            int outputTokens = completion.usage()
                    .map(u -> Math.toIntExact(u.completionTokens()))
                    .orElse(0);

            eventPublisher.publishEvent(new AiUsageEvent(
                    user, model, inputTokens, outputTokens, inputMessage, outputContent));
        } catch (Exception e) {
            log.warn("Failed to publish AI usage event", e);
        }
    }
}
