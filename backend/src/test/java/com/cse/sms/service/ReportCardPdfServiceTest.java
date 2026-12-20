package com.cse.sms.service;

import com.cse.sms.dto.ReportCardResponse;
import com.cse.sms.dto.ReportCardSubjectResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks that report-card generation produces a real, downloadable PDF file. */
class ReportCardPdfServiceTest {

    private final ReportCardPdfService service = new ReportCardPdfService();

    @Test
    void generatesPdfWithHeader() throws Exception {
        ReportCardSubjectResponse subject = ReportCardSubjectResponse.builder()
                .subjectCode("CSE-101")
                .subjectName("Programming")
                .credits(3)
                .marksObtained(new BigDecimal("85"))
                .maximumMarks(new BigDecimal("100"))
                .percentage(new BigDecimal("85.00"))
                .grade("A")
                .build();

        ReportCardResponse report = ReportCardResponse.builder()
                .studentId(1L)
                .studentName("Test Student")
                .rollNumber("CSE-001")
                .courseName("Computer Science")
                .academicYear("2026-2027")
                .semester(1)
                .subjects(List.of(subject))
                .gpa(new BigDecimal("3.40"))
                .totalMarksObtained(new BigDecimal("85"))
                .totalMaximumMarks(new BigDecimal("100"))
                .overallPercentage(new BigDecimal("85.00"))
                .overallGrade("A")
                .build();

        byte[] pdf = service.generate(report);

        assertTrue(pdf.length > 100);
        assertTrue(new String(pdf, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF"));
    }
}
