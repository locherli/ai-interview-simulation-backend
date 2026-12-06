package com.example.ai_interview.service;

import com.example.ai_interview.common.ApiException;
import com.example.ai_interview.dto.MessageDto;
import com.example.ai_interview.dto.PageResponse;
import com.example.ai_interview.dto.admin.AdminInterviewDetailDto;
import com.example.ai_interview.dto.admin.AdminInterviewDto;
import com.example.ai_interview.entity.Interview;
import com.example.ai_interview.entity.InterviewStatus;
import com.example.ai_interview.entity.Message;
import com.example.ai_interview.entity.User;
import com.example.ai_interview.repository.InterviewRepository;
import com.example.ai_interview.repository.MessageRepository;
import com.example.ai_interview.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** 管理后台面试记录查询服务（支持按用户邮箱、分类、状态、时间范围筛选） */
@Service
public class AdminInterviewService {

    private final InterviewRepository interviewRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    public AdminInterviewService(InterviewRepository interviewRepository,
                                 UserRepository userRepository,
                                 MessageRepository messageRepository) {
        this.interviewRepository = interviewRepository;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminInterviewDto> list(String email,
                                                String category,
                                                String status,
                                                OffsetDateTime startTime,
                                                OffsetDateTime endTime,
                                                int page,
                                                int size) {
        int p = Math.max(page, 0);
        int s = Math.clamp(size, 1, 50);
        PageRequest pageable = PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        List<Long> matchedUserIds = null;
        if (email != null && !email.isBlank()) {
            matchedUserIds = userRepository.findByEmailContainingIgnoreCase(email.trim()).stream()
                    .map(User::getId)
                    .toList();
            if (matchedUserIds.isEmpty()) {
                return PageResponse.of(new PageImpl<>(Collections.emptyList(), pageable, 0));
            }
        }

        InterviewStatus statusEnum = null;
        if (status != null && !status.isBlank()) {
            try {
                statusEnum = InterviewStatus.from(status.trim().toLowerCase());
            } catch (IllegalArgumentException e) {
                throw ApiException.badRequest("无效的面试状态: " + status);
            }
        }

        final List<Long> finalUserIds = matchedUserIds;
        final InterviewStatus finalStatus = statusEnum;

        Specification<Interview> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (finalUserIds != null) {
                predicates.add(root.get("userId").in(finalUserIds));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(root.get("category"), category.trim()));
            }
            if (finalStatus != null) {
                predicates.add(cb.equal(root.get("status"), finalStatus));
            }
            if (startTime != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startTime));
            }
            if (endTime != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endTime));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Interview> interviewPage = interviewRepository.findAll(spec, pageable);
        Set<Long> userIds = interviewPage.getContent().stream()
                .map(Interview::getUserId)
                .collect(Collectors.toSet());
        Map<Long, String> emailMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : userRepository.findAllById(userIds).stream()
                        .collect(Collectors.toMap(User::getId, User::getEmail));

        return PageResponse.of(interviewPage.map(i -> toDto(i, emailMap.getOrDefault(i.getUserId(), ""))));
    }

    @Transactional(readOnly = true)
    public AdminInterviewDetailDto detail(Long interviewId) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> ApiException.notFound("面试记录不存在"));
        String userEmail = userRepository.findById(interview.getUserId())
                .map(User::getEmail)
                .orElse("");
        List<Message> messages = messageRepository.findByInterviewIdOrderByIdAsc(interviewId);
        List<MessageDto> messageDtos = messages.stream()
                .map(m -> new MessageDto(m.getId(), m.getRole().getValue(), m.getContent(),
                        m.getScore(), m.getQuestionId(), m.getCreatedAt()))
                .toList();
        return new AdminInterviewDetailDto(toDto(interview, userEmail), messageDtos);
    }

    private AdminInterviewDto toDto(Interview i, String userEmail) {
        return new AdminInterviewDto(
                i.getId(),
                i.getUserId(),
                userEmail,
                i.getJobTitle(),
                i.getCategory(),
                i.getDifficulty(),
                i.getStatus().getValue(),
                i.getScore(),
                i.getSummary(),
                i.getCreatedAt(),
                i.getFinishedAt());
    }
}
