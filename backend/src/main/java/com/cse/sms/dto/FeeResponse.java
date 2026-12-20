package com.cse.sms.dto;

import com.cse.sms.entity.FeeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Fee API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeResponse {

    private Long id;
    private Long studentId;
    private String studentName;
    private String feeType;
    private BigDecimal amount;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private FeeStatus status;
    private String invoiceNumber;
    private String transactionReference;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
