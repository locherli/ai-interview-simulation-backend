package com.example.ai_interview.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** 应用配置（app.* 前缀） */
@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Interview interview = new Interview();
    private final Admin admin = new Admin();
    private final Speech speech = new Speech();

    @Data
    public static class Jwt {
        /** HS256 签名密钥，至少 32 字节 */
        private String secret = "ai-interview-dev-secret-key-change-me-in-production-0123456789";
        /** token 有效期（小时） */
        private long expirationHours = 72;
    }

    @Data
    public static class Interview {
        /** 每场面试从题库抽取的题目数 */
        private int bankQuestionCount = 3;
        /** 每场面试由 AI 生成的项目追问数 */
        private int projectQuestionCount = 2;
    }

    @Data
    public static class Admin {
        /** 默认初始化管理员邮箱 */
        private String email = "admin@ai-interview.com";
        /** 默认初始化管理员密码 */
        private String password = "admin123456";
    }

    @Data
    public static class Speech {
        /** 阿里百炼 / DashScope 实时语音转写 API Key */
        private String apiKey = "";
        /** 可选 Workspace ID */
        private String workspaceId = "";
        /** 实时语音转写模型名称 */
        private String model = "qwen-audio-3.0-asr-flash-streaming";
    }
}
