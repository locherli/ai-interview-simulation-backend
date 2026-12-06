package com.example.ai_interview.controller;

import com.example.ai_interview.dto.PageResponse;
import com.example.ai_interview.dto.admin.AdminUserDto;
import com.example.ai_interview.dto.admin.UpdateUserRoleRequest;
import com.example.ai_interview.security.LoginUser;
import com.example.ai_interview.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理后台用户与权限管理接口 */
@Tag(name = "8. 管理后台 - 用户管理", description = "用户列表查询与管理员权限分配（仅管理员）")
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @Operation(summary = "分页查询用户列表", description = "支持按邮箱模糊搜索、按角色筛选")
    @GetMapping
    public PageResponse<AdminUserDto> list(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminUserService.list(email, role, page, size);
    }

    @Operation(summary = "分配/修改用户角色", description = "将指定用户设为 ADMIN 或 USER")
    @PutMapping("/{id}/role")
    public AdminUserDto updateRole(
            @AuthenticationPrincipal LoginUser operator,
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequest request) {
        return adminUserService.updateRole(operator.id(), id, request.role());
    }
}
