package com.example.ai_interview.dto.admin;

import java.time.OffsetDateTime;

/** 管理后台面试记录项（含用户邮箱） */
public record AdminInterviewDto(
        Long id,
        Long userId,
        String userEmail,
        String jobTitle,
        String category,
        Integer difficulty,
        String status,
        Integer score,
        String summary,
        OffsetDateTime createdAt,
        OffsetDateTime finishedAt) {
}
