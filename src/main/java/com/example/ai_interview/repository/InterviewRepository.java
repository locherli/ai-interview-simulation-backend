package com.example.ai_interview.repository;

import com.example.ai_interview.entity.Interview;
import com.example.ai_interview.entity.InterviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

/** 面试会话 DAO */
public interface InterviewRepository extends JpaRepository<Interview, Long>, JpaSpecificationExecutor<Interview> {

    /** 个人面试历史，按创建时间倒序（利用 idx_interviews_user 索引） */
    Page<Interview> findByUserIdOrderByIdDesc(Long userId, Pageable pageable);

    long countByStatus(InterviewStatus status);

    @Query("SELECT AVG(i.score) FROM Interview i WHERE i.score IS NOT NULL")
    Double findAverageScore();

    List<Interview> findTop5ByOrderByCreatedAtDesc();

    List<Interview> findByCreatedAtGreaterThanEqualOrderByCreatedAtAsc(OffsetDateTime start);

    @Query("SELECT i.userId, COUNT(i) FROM Interview i WHERE i.userId IN :userIds GROUP BY i.userId")
    List<Object[]> countByUserIdIn(@Param("userIds") Collection<Long> userIds);
}
