package com.example.ai_interview.service;

import com.example.ai_interview.common.ApiException;
import com.example.ai_interview.dto.PageResponse;
import com.example.ai_interview.dto.admin.CsvImportResult;
import com.example.ai_interview.dto.admin.QuestionDto;
import com.example.ai_interview.dto.admin.QuestionRequest;
import com.example.ai_interview.entity.Question;
import com.example.ai_interview.repository.QuestionRepository;
import com.example.ai_interview.security.XssSanitizer;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** 管理后台题库管理服务（CRUD + CSV 批量导入） */
@Service
public class AdminQuestionService {

    private final QuestionRepository questionRepository;

    public AdminQuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<QuestionDto> list(String category, Integer difficulty, String keyword, int page, int size) {
        int p = Math.max(page, 0);
        int s = Math.clamp(size, 1, 100);

        Specification<Question> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(root.get("category"), category.trim()));
            }
            if (difficulty != null) {
                predicates.add(cb.equal(root.get("difficulty"), difficulty));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("content")), pattern),
                        cb.like(cb.lower(root.get("category")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return PageResponse.of(questionRepository
                .findAll(spec, PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "id")))
                .map(this::toDto));
    }

    @Transactional
    public QuestionDto create(QuestionRequest request) {
        String category = cleanAndRequire(request.category(), "题目分类不能为空");
        String content = cleanAndRequire(request.content(), "题目内容不能为空");
        int difficulty = request.difficulty() == null ? 3 : Math.clamp(request.difficulty(), 1, 5);

        Question question = new Question(category, content, difficulty);
        return toDto(questionRepository.save(question));
    }

    @Transactional
    public QuestionDto update(Long id, QuestionRequest request) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("题目不存在"));
        question.setCategory(cleanAndRequire(request.category(), "题目分类不能为空"));
        question.setContent(cleanAndRequire(request.content(), "题目内容不能为空"));
        if (request.difficulty() != null) {
            question.setDifficulty(Math.clamp(request.difficulty(), 1, 5));
        }
        return toDto(questionRepository.save(question));
    }

    @Transactional
    public void delete(Long id) {
        if (!questionRepository.existsById(id)) {
            throw ApiException.notFound("题目不存在");
        }
        questionRepository.deleteById(id);
    }

    /**
     * CSV 批量导入题库。
     * 支持列格式：category,content,difficulty（支持中英文表头，支持带引号和逗号的 RFC 4180 CSV）。
     */
    @Transactional
    public CsvImportResult importCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("请上传非空的 CSV 文件");
        }
        String originalName = file.getOriginalFilename();
        if (originalName != null && !originalName.toLowerCase().endsWith(".csv")) {
            throw ApiException.badRequest("仅支持 .csv 格式文件");
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder current = new StringBuilder();
            String line;
            boolean inQuotes = false;
            while ((line = reader.readLine()) != null) {
                if (lines.isEmpty() && current.isEmpty() && !line.isEmpty() && line.charAt(0) == '\uFEFF') {
                    line = line.substring(1);
                }
                if (!current.isEmpty()) {
                    current.append('\n');
                }
                current.append(line);
                for (int i = 0; i < line.length(); i++) {
                    if (line.charAt(i) == '"') {
                        inQuotes = !inQuotes;
                    }
                }
                if (!inQuotes) {
                    String record = current.toString();
                    if (!record.isBlank()) {
                        lines.add(record);
                    }
                    current.setLength(0);
                }
            }
            if (!current.isEmpty() && !current.toString().isBlank()) {
                lines.add(current.toString());
            }
        } catch (IOException e) {
            throw ApiException.badRequest("读取 CSV 文件失败: " + e.getMessage());
        }

        if (lines.isEmpty()) {
            throw ApiException.badRequest("CSV 文件内容为空");
        }

        return importCsvRecords(lines);
    }

    /** 便于单元测试直接调用的 CSV 记录导入逻辑 */
    public CsvImportResult importCsvRecords(List<String> records) {
        int startIndex = 0;
        if (!records.isEmpty() && isHeaderRow(parseCsvLine(records.get(0)))) {
            startIndex = 1;
        }

        int totalRows = 0;
        int failedCount = 0;
        List<String> errors = new ArrayList<>();
        List<Question> validQuestions = new ArrayList<>();

        for (int i = startIndex; i < records.size(); i++) {
            int rowNum = i + 1;
            totalRows++;
            List<String> cols = parseCsvLine(records.get(i));
            if (cols.size() < 2) {
                failedCount++;
                errors.add("第 " + rowNum + " 行列数不足，至少需要分类与题目内容两列");
                continue;
            }
            String category = XssSanitizer.sanitize(cols.get(0)).trim();
            String content = XssSanitizer.sanitize(cols.get(1)).trim();
            if (category.isEmpty() || category.length() > 50) {
                failedCount++;
                errors.add("第 " + rowNum + " 行分类为空或超过 50 字符");
                continue;
            }
            if (content.isEmpty()) {
                failedCount++;
                errors.add("第 " + rowNum + " 行题目内容为空");
                continue;
            }
            int difficulty = 3;
            if (cols.size() >= 3 && !cols.get(2).isBlank()) {
                try {
                    difficulty = Integer.parseInt(cols.get(2).trim());
                    if (difficulty < 1 || difficulty > 5) {
                        failedCount++;
                        errors.add("第 " + rowNum + " 行难度必须在 1~5 之间");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    failedCount++;
                    errors.add("第 " + rowNum + " 行难度格式错误: " + cols.get(2).trim());
                    continue;
                }
            }
            validQuestions.add(new Question(category, content, difficulty));
        }

        if (!validQuestions.isEmpty()) {
            questionRepository.saveAll(validQuestions);
        }
        return new CsvImportResult(totalRows, validQuestions.size(), failedCount, errors);
    }

    static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    result.add(field.toString());
                    field.setLength(0);
                } else {
                    field.append(ch);
                }
            }
        }
        result.add(field.toString());
        return result;
    }

    private boolean isHeaderRow(List<String> cols) {
        if (cols.size() < 2) {
            return false;
        }
        String first = cols.get(0).trim().toLowerCase();
        String second = cols.get(1).trim().toLowerCase();
        return first.equals("category") || first.equals("分类") || first.equals("题目分类")
                || second.equals("content") || second.equals("题目") || second.equals("题目内容");
    }

    private String cleanAndRequire(String value, String errorMessage) {
        String cleaned = value == null ? "" : XssSanitizer.sanitize(value).trim();
        if (cleaned.isEmpty()) {
            throw ApiException.badRequest(errorMessage);
        }
        return cleaned;
    }

    private QuestionDto toDto(Question q) {
        return new QuestionDto(q.getId(), q.getCategory(), q.getContent(), q.getDifficulty(), q.getCreatedAt());
    }
}
