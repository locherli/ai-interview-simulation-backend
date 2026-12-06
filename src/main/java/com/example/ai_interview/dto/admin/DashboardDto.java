package com.example.ai_interview.dto.admin;

import java.util.List;

/** 管理后台 Dashboard 概览数据 */
public record DashboardDto(
        long totalUsers,
        long adminUsers,
        long totalQuestions,
        long categoryCount,
        long totalInterviews,
        long ongoingInterviews,
        long finishedInterviews,
        long abortedInterviews,
        Double averageScore,
        List<CategoryCount> questionsByCategory,
        List<DailyCount> recentInterviewTrend,
        List<AdminInterviewDto> recentInterviews) {

    public record CategoryCount(String category, long count) {
    }

    public record DailyCount(String date, long count) {
    }
}
