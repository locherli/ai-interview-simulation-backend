package com.example.ai_interview.dto.admin;

import jakarta.validation.constraints.NotBlank;

/** 分配/修改用户角色请求体 */
public record UpdateUserRoleRequest(
        @NotBlank(message = "角色不能为空")
        String role) {
}
