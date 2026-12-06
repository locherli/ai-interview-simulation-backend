package com.example.ai_interview.security;

import com.example.ai_interview.entity.UserRole;

/** 已认证用户主体 */
public record LoginUser(Long id, String email, UserRole role) {
}
