package com.cse.sms.service;

import com.cse.sms.dto.ReportCardSubjectResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies the documented grade scale and credit-weighted GPA rules. */
class GradeServiceTest {

    private final GradeService service = new GradeService();

    @Test
    void calculateUsesGradeScaleBoundaries() {
        assertEquals("A+", service.calculate(new BigDecimal("90"), new BigDecimal("100")).getGrade());
        assertEquals("A", service.calculate(new BigDecimal("80"), new BigDecimal("100")).getGrade());
        assertEquals("B+", service.calculate(new BigDecimal("70"), new BigDecimal("100")).getGrade());
        assertEquals("B", service.calculate(new BigDecimal("60"), new BigDecimal("100")).getGrade());
        assertEquals("C+", service.calculate(new BigDecimal("50"), new BigDecimal("100")).getGrade());
        assertEquals("C", service.calculate(new BigDecimal("40"), new BigDecimal("100")).getGrade());
        assertEquals("D", service.calculate(new BigDecimal("33"), new BigDecimal("100")).getGrade());
        assertEquals("F", service.calculate(new BigDecimal("32.99"), new BigDecimal("100")).getGrade());
    }

    @Test
    void calculateReturnsGradePointsAndPercentage() {
        var result = service.calculate(new BigDecimal("87.5"), new BigDecimal("100"));

        assertEquals("A", result.getGrade());
        assertEquals(new BigDecimal("4.0"), result.getGradePoints());
        assertEquals(new BigDecimal("87.50"), result.getPercentage());
    }

    @Test
    void calculateGpaUsesCreditsAsWeights() {
        List<ReportCardSubjectResponse> rows = List.of(
                ReportCardSubjectResponse.builder()
                        .credits(4)
                        .gradePoints(new BigDecimal("4.0"))
                        .build(),
                ReportCardSubjectResponse.builder()
                        .credits(2)
                        .gradePoints(new BigDecimal("3.5"))
                        .build()
        );

        assertEquals(new BigDecimal("3.83"), service.calculateGpa(rows));
    }

    @Test
    void calculateGpaReturnsZeroForEmptyRows() {
        assertEquals(new BigDecimal("0.00"), service.calculateGpa(List.of()));
        assertEquals(new BigDecimal("0.00"), service.calculateGpa(null));
    }
}
