package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.MarkResponse;
import com.cse.sms.dto.ReportCardResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.ReportCardPdfService;
import com.cse.sms.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Student result and report-card HTTP endpoints. */
@RestController
@RequestMapping("/api/results")
@Tag(name = "Results", description = "Student results and report cards")
public class ResultController {

    private final ResultService service;
    private final ReportCardPdfService pdfService;

    public ResultController(ResultService service, ReportCardPdfService pdfService) {
        this.service = service;
        this.pdfService = pdfService;
    }

    @GetMapping("/student/{id}")
    @Operation(summary = "Get student results", description = "Returns mark records for a student. Admin, assigned Teacher, or owning Student.")
    public ApiResponse<List<MarkResponse>> getMarks(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getMarks(id, principal));
    }

    @GetMapping("/report-card/{studentId}")
    @Operation(summary = "Get report card", description = "Admin or owning Student only. academicYear and semester are optional.")
    public ApiResponse<ReportCardResponse> getReportCard(
            @PathVariable Long studentId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer semester,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getReportCard(studentId, academicYear, semester, principal));
    }

    @GetMapping(value = "/report-card/{studentId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(
            summary = "Download report card PDF",
            description = "Admin or owning Student only. Uses the same report card rules as the JSON endpoint."
    )
    public ResponseEntity<byte[]> downloadPdf(
            @PathVariable Long studentId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer semester,
            @AuthenticationPrincipal CustomUserDetails principal
    ) throws java.io.IOException {
        ReportCardResponse report = service.getReportCard(studentId, academicYear, semester, principal);
        byte[] pdf = pdfService.generate(report);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"report-card-" + studentId + ".pdf\""
                )
                .body(pdf);
    }
}
