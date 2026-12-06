package com.example.ai_interview.controller;

import com.example.ai_interview.common.ApiException;
import com.example.ai_interview.config.AppProperties;
import com.example.ai_interview.dto.SpeechConfigDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 语音识别配置下发接口（需登录鉴权） */
@Tag(name = "4. 题库与语音配置", description = "下发语音识别配置信息（需登录后调用）")
@RestController
@RequestMapping("/api/speech")
public class SpeechConfigController {

    private final AppProperties props;

    public SpeechConfigController(AppProperties props) {
        this.props = props;
    }

    @Operation(summary = "获取语音识别配置", description = "已登录用户通过 GET 请求从后端获取语音识别 API Key 及模型配置")
    @GetMapping("/config")
    public SpeechConfigDto getSpeechConfig() {
        AppProperties.Speech speech = props.getSpeech();
        if (speech.getApiKey() == null || speech.getApiKey().isBlank()) {
            throw ApiException.badRequest("服务端尚未配置语音识别 API Key");
        }
        return new SpeechConfigDto(
                speech.getApiKey().trim(),
                speech.getWorkspaceId() == null ? "" : speech.getWorkspaceId().trim(),
                speech.getModel() == null || speech.getModel().isBlank()
                        ? "qwen-audio-3.0-asr-flash-streaming"
                        : speech.getModel().trim()
        );
    }
}
