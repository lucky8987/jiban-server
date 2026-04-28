package com.jiban.server.dto;

import lombok.Data;

@Data
public class AiChatRequest {

    private String model;
    private String message;
    private Integer maxTokens;
}
