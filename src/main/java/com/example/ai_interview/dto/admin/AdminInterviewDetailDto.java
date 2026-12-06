package com.example.ai_interview.dto.admin;

import com.example.ai_interview.dto.MessageDto;

import java.util.List;

/** 管理后台面试详情（含用户邮箱与完整问答消息） */
public record AdminInterviewDetailDto(
        AdminInterviewDto interview,
        List<MessageDto> messages) {
}
