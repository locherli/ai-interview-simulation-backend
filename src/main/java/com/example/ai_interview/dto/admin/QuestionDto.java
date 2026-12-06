package com.example.ai_interview.dto.admin;

import java.time.OffsetDateTime;

/** 题库题目 DTO */
public record QuestionDto(
        Long id,
        String category,
        String content,
        Integer difficulty,
        OffsetDateTime createdAt) {
}
