package com.cse.sms.mapper;

import com.cse.sms.dto.FeeRequest;
import com.cse.sms.dto.FeeResponse;
import com.cse.sms.entity.Fee;
import com.cse.sms.entity.Student;
import org.springframework.stereotype.Component;

/** Manual mapping between Fee entities and API DTOs. */
@Component
public class FeeMapper {

    public Fee toEntity(FeeRequest request, Student student) {
        if (request == null) {
            return null;
        }

        Fee fee = new Fee();
        updateEntity(fee, request, student);
        return fee;
    }

    public void updateEntity(Fee fee, FeeRequest request, Student student) {
        fee.setStudent(student);
        fee.setFeeType(request.getFeeType());
        fee.setAmount(request.getAmount());
        fee.setDueDate(request.getDueDate());
        fee.setPaidDate(request.getPaidDate());
        fee.setStatus(request.getStatus());
        fee.setInvoiceNumber(request.getInvoiceNumber());
        fee.setTransactionReference(request.getTransactionReference());
        fee.setRemarks(request.getRemarks());
    }

    public FeeResponse toResponse(Fee fee) {
        if (fee == null) {
            return null;
        }

        return FeeResponse.builder()
                .id(fee.getId())
                .studentId(fee.getStudent() == null ? null : fee.getStudent().getId())
                .studentName(fee.getStudent() == null ? null : fee.getStudent().getFullName())
                .feeType(fee.getFeeType())
                .amount(fee.getAmount())
                .dueDate(fee.getDueDate())
                .paidDate(fee.getPaidDate())
                .status(fee.getStatus())
                .invoiceNumber(fee.getInvoiceNumber())
                .transactionReference(fee.getTransactionReference())
                .remarks(fee.getRemarks())
                .createdAt(fee.getCreatedAt())
                .updatedAt(fee.getUpdatedAt())
                .build();
    }
}
