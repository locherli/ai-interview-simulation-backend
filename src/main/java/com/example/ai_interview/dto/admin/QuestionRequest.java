package com.example.ai_interview.dto.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 新增 / 编辑题目请求体 */
public record QuestionRequest(
        @NotBlank(message = "题目分类不能为空")
        @Size(max = 50, message = "题目分类不能超过 50 字符")
        String category,

        @NotBlank(message = "题目内容不能为空")
        @Size(max = 4000, message = "题目内容不能超过 4000 字符")
        String content,

        @Min(value = 1, message = "难度最小为 1")
        @Max(value = 5, message = "难度最大为 5")
        Integer difficulty) {
}
