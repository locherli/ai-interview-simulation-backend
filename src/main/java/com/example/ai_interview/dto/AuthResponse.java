package com.example.ai_interview.dto;

import com.example.ai_interview.entity.UserRole;

/** 认证响应：JWT + 用户基本信息（含角色） */
public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String email,
        String role) {

    public static AuthResponse of(String token, Long userId, String email, UserRole role) {
        return new AuthResponse(token, "Bearer", userId, email,
                (role == null ? UserRole.USER : role).getValue());
    }

    public static AuthResponse of(String token, Long userId, String email) {
        return of(token, userId, email, UserRole.USER);
    }
}
