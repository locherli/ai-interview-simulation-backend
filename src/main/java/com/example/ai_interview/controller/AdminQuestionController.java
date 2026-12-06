package com.example.ai_interview.controller;

import com.example.ai_interview.dto.PageResponse;
import com.example.ai_interview.dto.admin.CsvImportResult;
import com.example.ai_interview.dto.admin.QuestionDto;
import com.example.ai_interview.dto.admin.QuestionRequest;
import com.example.ai_interview.service.AdminQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** 管理后台题库管理接口（CRUD + CSV 批量导入） */
@Tag(name = "7. 管理后台 - 题库管理", description = "题目增删改查与 CSV 批量导入（仅管理员）")
@RestController
@RequestMapping("/api/admin/questions")
public class AdminQuestionController {

    private final AdminQuestionService adminQuestionService;

    public AdminQuestionController(AdminQuestionService adminQuestionService) {
        this.adminQuestionService = adminQuestionService;
    }

    @Operation(summary = "分页查询题库", description = "支持按分类、难度、关键词筛选")
    @GetMapping
    public PageResponse<QuestionDto> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminQuestionService.list(category, difficulty, keyword, page, size);
    }

    @Operation(summary = "新增题目")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionDto create(@Valid @RequestBody QuestionRequest request) {
        return adminQuestionService.create(request);
    }

    @Operation(summary = "更新题目")
    @PutMapping("/{id}")
    public QuestionDto update(@PathVariable Long id, @Valid @RequestBody QuestionRequest request) {
        return adminQuestionService.update(id, request);
    }

    @Operation(summary = "删除题目")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        adminQuestionService.delete(id);
    }

    @Operation(summary = "CSV 批量导入题库", description = "上传 UTF-8 编码 CSV 文件，列格式为 category,content,difficulty")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CsvImportResult importCsv(@RequestParam("file") MultipartFile file) {
        return adminQuestionService.importCsv(file);
    }
}
