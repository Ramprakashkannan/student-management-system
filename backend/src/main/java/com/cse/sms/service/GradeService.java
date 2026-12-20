package com.cse.sms.service;

import com.cse.sms.dto.GradeResult;
import com.cse.sms.dto.ReportCardSubjectResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Central grade scale and GPA calculation. */
@Service
public class GradeService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal NINETY = BigDecimal.valueOf(90);
    private static final BigDecimal EIGHTY = BigDecimal.valueOf(80);
    private static final BigDecimal SEVENTY = BigDecimal.valueOf(70);
    private static final BigDecimal SIXTY = BigDecimal.valueOf(60);
    private static final BigDecimal FIFTY = BigDecimal.valueOf(50);
    private static final BigDecimal FORTY = BigDecimal.valueOf(40);
    private static final BigDecimal THIRTY_THREE = BigDecimal.valueOf(33);

    public GradeResult calculate(BigDecimal obtained, BigDecimal maximum) {
        BigDecimal percentage = BigDecimal.ZERO;
        if (obtained != null && maximum != null && maximum.compareTo(BigDecimal.ZERO) > 0) {
            percentage = obtained.multiply(HUNDRED).divide(maximum, 2, RoundingMode.HALF_UP);
        }

        String grade;
        BigDecimal points;

        if (percentage.compareTo(NINETY) >= 0) {
            grade = "A+";
            points = BigDecimal.valueOf(4.0);
        } else if (percentage.compareTo(EIGHTY) >= 0) {
            grade = "A";
            points = BigDecimal.valueOf(4.0);
        } else if (percentage.compareTo(SEVENTY) >= 0) {
            grade = "B+";
            points = BigDecimal.valueOf(3.5);
        } else if (percentage.compareTo(SIXTY) >= 0) {
            grade = "B";
            points = BigDecimal.valueOf(3.0);
        } else if (percentage.compareTo(FIFTY) >= 0) {
            grade = "C+";
            points = BigDecimal.valueOf(2.5);
        } else if (percentage.compareTo(FORTY) >= 0) {
            grade = "C";
            points = BigDecimal.valueOf(2.0);
        } else if (percentage.compareTo(THIRTY_THREE) >= 0) {
            grade = "D";
            points = BigDecimal.valueOf(1.0);
        } else {
            grade = "F";
            points = BigDecimal.ZERO;
        }

        return GradeResult.builder()
                .grade(grade)
                .gradePoints(points)
                .percentage(percentage)
                .build();
    }

    /** Credit-weighted GPA across report-card rows. Missing credits count as one. */
    public BigDecimal calculateGpa(List<ReportCardSubjectResponse> rows) {
        if (rows == null || rows.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal weightedSum = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (ReportCardSubjectResponse row : rows) {
            if (row.getGradePoints() == null) {
                continue;
            }
            int credits = row.getCredits() == null || row.getCredits() <= 0
                    ? 1
                    : row.getCredits();
            BigDecimal creditValue = BigDecimal.valueOf(credits);
            weightedSum = weightedSum.add(row.getGradePoints().multiply(creditValue));
            totalCredits = totalCredits.add(creditValue);
        }

        if (totalCredits.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return weightedSum.divide(totalCredits, 2, RoundingMode.HALF_UP);
    }
}
