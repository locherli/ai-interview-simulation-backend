package com.example.ai_interview.dto;

/** 题目分类信息（供安卓端与管理后台动态获取题库种类） */
public record CategoryDto(
        String name,
        long questionCount,
        double avgDifficulty) {
}
