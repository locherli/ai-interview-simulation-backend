package com.example.ai_interview.controller;

import com.example.ai_interview.dto.CategoryDto;
import com.example.ai_interview.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 题库公共接口：动态获取题目分类 */
@Tag(name = "4. 题库", description = "动态获取题目分类信息")
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Operation(summary = "获取题目分类列表", description = "从后端数据库动态返回所有存在的题目分类、题目数量与平均难度")
    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return questionService.listCategories();
    }
}
