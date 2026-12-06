package com.example.ai_interview;

import com.example.ai_interview.config.AppProperties;
import com.example.ai_interview.dto.admin.CsvImportResult;
import com.example.ai_interview.entity.Question;
import com.example.ai_interview.entity.UserRole;
import com.example.ai_interview.repository.QuestionRepository;
import com.example.ai_interview.security.JwtService;
import com.example.ai_interview.security.LoginUser;
import com.example.ai_interview.security.XssSanitizer;
import com.example.ai_interview.service.AdminQuestionService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 纯单元测试：验证 XSS 防护、JWT 角色解析、CSV 批量导入解析 */
class XssAndCsvUnitTests {

    @Test
    void xssSanitizerNeutralizesCommonPayloads() {
        assertThat(XssSanitizer.sanitize("<script>alert('xss')</script>你好"))
                .isEqualTo("你好");
        assertThat(XssSanitizer.sanitize("<scr<script></script>ipt>alert(1)</script>正常文本"))
                .isEqualTo("正常文本");
        assertThat(XssSanitizer.sanitize("<scr<script>ipt>alert(1)</script>正常文本"))
                .doesNotContainIgnoringCase("script")
                .doesNotContain("alert(1)");
        assertThat(XssSanitizer.sanitize("<img src=x onerror=alert(1)>面试题"))
                .isEqualTo("面试题");
        assertThat(XssSanitizer.sanitize("<svg onload=alert(1)></svg>内容"))
                .isEqualTo("内容");
        assertThat(XssSanitizer.sanitize("javascript:alert(1)"))
                .doesNotContainIgnoringCase("javascript:");
        assertThat(XssSanitizer.sanitize("<iframe src=\"http://evil.com\"></iframe>OK"))
                .isEqualTo("OK");
        // 普通编程文本不受破坏
        assertThat(XssSanitizer.sanitize("Java 中 == 与 equals() 的区别是什么？"))
                .isEqualTo("Java 中 == 与 equals() 的区别是什么？");
    }

    @Test
    void jwtPreservesUserRole() {
        AppProperties props = new AppProperties();
        JwtService jwtService = new JwtService(props);

        String adminToken = jwtService.issue(1L, "admin@example.com", UserRole.ADMIN);
        LoginUser parsedAdmin = jwtService.parse(adminToken);
        assertThat(parsedAdmin.id()).isEqualTo(1L);
        assertThat(parsedAdmin.email()).isEqualTo("admin@example.com");
        assertThat(parsedAdmin.role()).isEqualTo(UserRole.ADMIN);

        String userToken = jwtService.issue(2L, "user@example.com", UserRole.USER);
        LoginUser parsedUser = jwtService.parse(userToken);
        assertThat(parsedUser.role()).isEqualTo(UserRole.USER);
    }

    @Test
    void csvImportParsesQuotedFieldsSanitizesXssAndReportsErrors() {
        QuestionRepository repo = mock(QuestionRepository.class);
        List<Question> saved = new ArrayList<>();
        when(repo.saveAll(anyList())).thenAnswer(invocation -> {
            List<Question> list = invocation.getArgument(0);
            saved.addAll(list);
            return list;
        });

        AdminQuestionService service = new AdminQuestionService(repo);
        List<String> rows = List.of(
                "category,content,difficulty",
                "Java后端,\"请解释 HashMap, ConcurrentHashMap 的区别\",4",
                "前端,<script>alert(1)</script>什么是闭包？,3",
                "测试,难度越界题目,9",
                "运维,默认难度题目"
        );

        CsvImportResult result = service.importCsvRecords(rows);
        assertThat(result.totalRows()).isEqualTo(4);
        assertThat(result.successCount()).isEqualTo(3);
        assertThat(result.failedCount()).isEqualTo(1);
        assertThat(result.errors()).hasSize(1);

        assertThat(saved).hasSize(3);
        assertThat(saved.get(0).getContent()).isEqualTo("请解释 HashMap, ConcurrentHashMap 的区别");
        assertThat(saved.get(0).getDifficulty()).isEqualTo(4);
        assertThat(saved.get(1).getContent()).isEqualTo("什么是闭包？");
        assertThat(saved.get(2).getDifficulty()).isEqualTo(3);
    }
}
