package com.example.ai_interview.dto.admin;

import java.time.OffsetDateTime;

/** 管理后台用户列表项 */
public record AdminUserDto(
        Long id,
        String email,
        String role,
        long interviewCount,
        OffsetDateTime createdAt) {
}
