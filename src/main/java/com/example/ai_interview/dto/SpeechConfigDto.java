package com.example.ai_interview.dto;

/** 语音识别客户端配置（由后端下发，避免在安卓端硬编码 API Key） */
public record SpeechConfigDto(
        String apiKey,
        String workspaceId,
        String model) {
}
