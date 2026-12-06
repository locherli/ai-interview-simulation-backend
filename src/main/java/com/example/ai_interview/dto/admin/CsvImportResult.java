package com.example.ai_interview.dto.admin;

import java.util.List;

/** CSV 批量导入题库结果 */
public record CsvImportResult(
        int totalRows,
        int successCount,
        int failedCount,
        List<String> errors) {
}
