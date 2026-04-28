package com.jiban.server.event;

import com.jiban.server.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AiUsageEvent {

    private final User user;
    private final String model;
    private final int inputTokens;
    private final int outputTokens;
    private final String inputContent;
    private final String outputContent;
}
