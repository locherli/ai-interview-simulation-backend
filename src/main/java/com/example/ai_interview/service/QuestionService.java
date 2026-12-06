package com.example.ai_interview.service;

import com.example.ai_interview.dto.CategoryDto;
import com.example.ai_interview.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 公共题库查询服务（动态返回题库分类列表） */
@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    /** 从数据库动态查询所有题目分类及题目数量、平均难度 */
    @Transactional(readOnly = true)
    public List<CategoryDto> listCategories() {
        return questionRepository.findCategoryStats().stream()
                .map(row -> {
                    String name = (String) row[0];
                    long count = ((Number) row[1]).longValue();
                    double avg = row[2] == null ? 3.0 : Math.round(((Number) row[2]).doubleValue() * 10.0) / 10.0;
                    return new CategoryDto(name, count, avg);
                })
                .toList();
    }
}
