package com.example.ai_interview.service;

import com.example.ai_interview.dto.admin.AdminInterviewDto;
import com.example.ai_interview.dto.admin.DashboardDto;
import com.example.ai_interview.entity.Interview;
import com.example.ai_interview.entity.InterviewStatus;
import com.example.ai_interview.entity.User;
import com.example.ai_interview.entity.UserRole;
import com.example.ai_interview.repository.InterviewRepository;
import com.example.ai_interview.repository.QuestionRepository;
import com.example.ai_interview.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** 管理后台 Dashboard 统计服务 */
@Service
public class AdminDashboardService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final InterviewRepository interviewRepository;

    public AdminDashboardService(UserRepository userRepository,
                                 QuestionRepository questionRepository,
                                 InterviewRepository interviewRepository) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.interviewRepository = interviewRepository;
    }

    @Transactional(readOnly = true)
    public DashboardDto overview() {
        long totalUsers = userRepository.count();
        long adminUsers = userRepository.countByRole(UserRole.ADMIN);
        long totalQuestions = questionRepository.count();

        List<Object[]> categoryRows = questionRepository.findCategoryStats();
        List<DashboardDto.CategoryCount> questionsByCategory = categoryRows.stream()
                .map(row -> new DashboardDto.CategoryCount((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        long totalInterviews = interviewRepository.count();
        long ongoingInterviews = interviewRepository.countByStatus(InterviewStatus.ONGOING);
        long finishedInterviews = interviewRepository.countByStatus(InterviewStatus.FINISHED);
        long abortedInterviews = interviewRepository.countByStatus(InterviewStatus.ABORTED);

        Double rawAvg = interviewRepository.findAverageScore();
        Double avgScore = rawAvg == null ? null : Math.round(rawAvg * 10.0) / 10.0;

        // 近 7 天面试趋势
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        LocalDate startDate = today.minusDays(6);
        OffsetDateTime since = startDate.atStartOfDay(zone).toOffsetDateTime();
        List<Interview> recent7Days = interviewRepository.findByCreatedAtGreaterThanEqualOrderByCreatedAtAsc(since);

        Map<LocalDate, Long> dailyMap = new HashMap<>();
        for (Interview i : recent7Days) {
            LocalDate day = i.getCreatedAt().atZoneSameInstant(zone).toLocalDate();
            dailyMap.merge(day, 1L, Long::sum);
        }
        List<DashboardDto.DailyCount> trend = new ArrayList<>();
        for (int offset = 0; offset < 7; offset++) {
            LocalDate d = startDate.plusDays(offset);
            trend.add(new DashboardDto.DailyCount(d.format(DATE_FMT), dailyMap.getOrDefault(d, 0L)));
        }

        // 最近 5 条面试记录
        List<Interview> latest = interviewRepository.findTop5ByOrderByCreatedAtDesc();
        Set<Long> userIds = latest.stream().map(Interview::getUserId).collect(Collectors.toSet());
        Map<Long, String> emailByUserId = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getEmail));
        List<AdminInterviewDto> recentInterviews = latest.stream()
                .map(i -> new AdminInterviewDto(
                        i.getId(),
                        i.getUserId(),
                        emailByUserId.getOrDefault(i.getUserId(), ""),
                        i.getJobTitle(),
                        i.getCategory(),
                        i.getDifficulty(),
                        i.getStatus().getValue(),
                        i.getScore(),
                        i.getSummary(),
                        i.getCreatedAt(),
                        i.getFinishedAt()))
                .toList();

        return new DashboardDto(
                totalUsers,
                adminUsers,
                totalQuestions,
                questionsByCategory.size(),
                totalInterviews,
                ongoingInterviews,
                finishedInterviews,
                abortedInterviews,
                avgScore,
                questionsByCategory,
                trend,
                recentInterviews
        );
    }
}
