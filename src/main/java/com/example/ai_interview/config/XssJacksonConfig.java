package com.example.ai_interview.config;

import com.example.ai_interview.security.XssSanitizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.std.StdScalarDeserializer;
import tools.jackson.databind.module.SimpleModule;

import java.util.Set;

/**
 * Jackson 全局 XSS 反序列化防护：
 * 对所有 JSON 请求体中的字符串字段自动执行 XSS 清理（跳过密码类字段）。
 */
@Configuration
public class XssJacksonConfig {

    private static final Set<String> SKIP_FIELDS = Set.of("password", "passwordHash", "oldPassword", "newPassword");

    @Bean
    public JacksonModule xssSanitizingModule() {
        SimpleModule module = new SimpleModule("XssSanitizingModule");
        module.addDeserializer(String.class, new XssStringDeserializer(false));
        return module;
    }

    static class XssStringDeserializer extends StdScalarDeserializer<String> {

        private final boolean skipSanitize;

        XssStringDeserializer(boolean skipSanitize) {
            super(String.class);
            this.skipSanitize = skipSanitize;
        }

        @Override
        public ValueDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) {
            if (property != null && SKIP_FIELDS.contains(property.getName())) {
                return new XssStringDeserializer(true);
            }
            return this;
        }

        @Override
        public String deserialize(JsonParser p, DeserializationContext ctxt) {
            String raw = p.getValueAsString();
            if (raw == null || skipSanitize) {
                return raw;
            }
            return XssSanitizer.sanitize(raw);
        }
    }
}
