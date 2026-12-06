package com.example.ai_interview.controller;

import com.example.ai_interview.dto.PageResponse;
import com.example.ai_interview.dto.admin.AdminInterviewDetailDto;
import com.example.ai_interview.dto.admin.AdminInterviewDto;
import com.example.ai_interview.service.AdminInterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

/** 管理后台面试记录查询接口 */
@Tag(name = "9. 管理后台 - 面试记录", description = "查看所有用户面试记录与详情，支持多维筛选（仅管理员）")
@RestController
@RequestMapping("/api/admin/interviews")
public class AdminInterviewController {

    private final AdminInterviewService adminInterviewService;

    public AdminInterviewController(AdminInterviewService adminInterviewService) {
        this.adminInterviewService = adminInterviewService;
    }

    @Operation(summary = "分页筛选所有用户面试记录", description = "支持按用户邮箱、分类、状态、时间范围筛选")
    @GetMapping
    public PageResponse<AdminInterviewDto> list(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminInterviewService.list(email, category, status, startTime, endTime, page, size);
    }

    @Operation(summary = "查看面试详情", description = "查看任意用户的单场面试完整问答与评分")
    @GetMapping("/{id}")
    public AdminInterviewDetailDto detail(@PathVariable Long id) {
        return adminInterviewService.detail(id);
    }
}
