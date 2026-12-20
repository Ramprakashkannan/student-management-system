package com.cse.sms.dto;

import com.cse.sms.entity.FeeStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Validated payload for creating or updating a fee record. */
@Getter
@Setter
public class FeeRequest {

    @NotNull(message = "Student is required")
    private Long studentId;

    @NotBlank(message = "Fee type is required")
    @Size(max = 100, message = "Fee type must not exceed 100 characters")
    private String feeType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    private LocalDate paidDate;

    @NotNull(message = "Status is required")
    private FeeStatus status;

    @NotBlank(message = "Invoice number is required")
    @Size(max = 50, message = "Invoice number must not exceed 50 characters")
    private String invoiceNumber;

    @Size(max = 100, message = "Transaction reference must not exceed 100 characters")
    private String transactionReference;

    @Size(max = 500, message = "Remarks must not exceed 500 characters")
    private String remarks;
}
