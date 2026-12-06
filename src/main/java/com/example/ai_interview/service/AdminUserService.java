package com.example.ai_interview.service;

import com.example.ai_interview.common.ApiException;
import com.example.ai_interview.dto.PageResponse;
import com.example.ai_interview.dto.admin.AdminUserDto;
import com.example.ai_interview.entity.User;
import com.example.ai_interview.entity.UserRole;
import com.example.ai_interview.repository.InterviewRepository;
import com.example.ai_interview.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 管理后台用户管理与权限分配服务 */
@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final InterviewRepository interviewRepository;

    public AdminUserService(UserRepository userRepository, InterviewRepository interviewRepository) {
        this.userRepository = userRepository;
        this.interviewRepository = interviewRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserDto> list(String email, String role, int page, int size) {
        int p = Math.max(page, 0);
        int s = Math.clamp(size, 1, 100);

        UserRole roleFilter = null;
        if (role != null && !role.isBlank()) {
            try {
                roleFilter = UserRole.from(role);
            } catch (IllegalArgumentException e) {
                throw ApiException.badRequest("无效的角色筛选值: " + role);
            }
        }
        final UserRole finalRole = roleFilter;

        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (email != null && !email.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + email.trim().toLowerCase() + "%"));
            }
            if (finalRole != null) {
                predicates.add(cb.equal(root.get("role"), finalRole));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<User> userPage = userRepository.findAll(spec, PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "id")));
        List<Long> ids = userPage.getContent().stream().map(User::getId).toList();
        Map<Long, Long> interviewCounts = ids.isEmpty() ? Collections.emptyMap() : fetchInterviewCounts(ids);

        return PageResponse.of(userPage.map(u -> new AdminUserDto(
                u.getId(),
                u.getEmail(),
                u.getRole().getValue(),
                interviewCounts.getOrDefault(u.getId(), 0L),
                u.getCreatedAt())));
    }

    /** 分配/修改用户角色（管理员可以将管理员权限分配给其他用户或收回） */
    @Transactional
    public AdminUserDto updateRole(Long operatorId, Long targetUserId, String roleValue) {
        UserRole newRole;
        try {
            newRole = UserRole.from(roleValue);
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("无效的角色: " + roleValue + "，仅支持 USER 或 ADMIN");
        }

        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> ApiException.notFound("用户不存在"));

        if (target.getId().equals(operatorId) && newRole != UserRole.ADMIN) {
            throw ApiException.badRequest("不能取消当前登录账号自己的管理员权限");
        }
        if (target.getRole() == UserRole.ADMIN && newRole != UserRole.ADMIN
                && userRepository.countByRole(UserRole.ADMIN) <= 1) {
            throw ApiException.badRequest("系统至少需要保留一名管理员");
        }

        target.setRole(newRole);
        userRepository.save(target);

        long interviewCount = fetchInterviewCounts(List.of(target.getId()))
                .getOrDefault(target.getId(), 0L);
        return new AdminUserDto(target.getId(), target.getEmail(), target.getRole().getValue(),
                interviewCount, target.getCreatedAt());
    }

    private Map<Long, Long> fetchInterviewCounts(List<Long> userIds) {
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : interviewRepository.countByUserIdIn(userIds)) {
            map.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }
        return map;
    }
}
