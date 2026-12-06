package com.example.ai_interview.controller;

import com.example.ai_interview.dto.AuthResponse;
import com.example.ai_interview.dto.LoginRequest;
import com.example.ai_interview.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 管理后台认证接口（仅管理员可登录） */
@Tag(name = "5. 管理后台 - 认证", description = "管理后台登录接口，仅限 ADMIN 角色")
@SecurityRequirements
@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final AuthService authService;

    public AdminAuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "管理员登录", description = "仅 ADMIN 角色可登录，普通用户返回 403")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.adminLogin(request);
    }
}
