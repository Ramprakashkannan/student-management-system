package com.cse.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Letter grade and grade points derived from marks. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeResult {

    private String grade;
    private BigDecimal gradePoints;
    private BigDecimal percentage;
}
