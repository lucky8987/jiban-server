package com.jiban.server.event;

import com.jiban.server.entity.AiUsageLog;
import com.jiban.server.repository.AiUsageLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiUsageEventListener {

    private final AiUsageLogRepository aiUsageLogRepository;

    @Async
    @EventListener
    public void handleAiUsageEvent(AiUsageEvent event) {
        AiUsageLog logEntry = AiUsageLog.builder()
                .user(event.getUser())
                .model(event.getModel())
                .inputTokens(event.getInputTokens())
                .outputTokens(event.getOutputTokens())
                .inputContent(event.getInputContent())
                .outputContent(event.getOutputContent())
                .createdAt(LocalDateTime.now())
                .build();
        aiUsageLogRepository.save(logEntry);
        log.info("AI usage logged: userId={}, model={}, inputTokens={}, outputTokens={}",
                event.getUser().getId(), event.getModel(),
                event.getInputTokens(), event.getOutputTokens());
    }
}
