package com.example.ai_interview.repository;

import com.example.ai_interview.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/** 题库 DAO */
public interface QuestionRepository extends JpaRepository<Question, Long>, JpaSpecificationExecutor<Question> {

    List<Question> findByCategory(String category);

    /** 查询所有题目分类统计：(category, count, avgDifficulty) */
    @Query("SELECT q.category, COUNT(q), AVG(q.difficulty) FROM Question q GROUP BY q.category ORDER BY q.category ASC")
    List<Object[]> findCategoryStats();
}
