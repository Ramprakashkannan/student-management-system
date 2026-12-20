package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.AttendanceRequest;
import com.cse.sms.dto.AttendanceResponse;
import com.cse.sms.dto.AttendanceSummaryResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Attendance recording, lookup, and percentage HTTP endpoints. */
@RestController
@RequestMapping("/api/attendance")
@Tag(name = "Attendance", description = "Attendance recording and summaries")
public class AttendanceController {

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record attendance", description = "Admin or assigned Teacher. Duplicate student+subject+date is rejected.")
    public ApiResponse<AttendanceResponse> record(
            @Valid @RequestBody AttendanceRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.record(request, principal), "Attendance recorded");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update attendance", description = "Admin or assigned Teacher.")
    public ApiResponse<AttendanceResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.update(id, request, principal), "Attendance updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete attendance", description = "Admin or assigned Teacher.")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.delete(id, principal);
        return ApiResponse.<Void>ok(null, "Attendance deleted");
    }

    @GetMapping("/student/{id}")
    @Operation(summary = "Get attendance by student", description = "Admin, assigned Teacher, or owning Student.")
    public ApiResponse<List<AttendanceResponse>> getByStudent(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getByStudent(id, principal));
    }

    @GetMapping("/subject/{id}")
    @Operation(summary = "Get attendance by subject", description = "Admin or assigned Teacher. Optional date filter.")
    public ApiResponse<List<AttendanceResponse>> getBySubject(
            @PathVariable Long id,
            @RequestParam(required = false) LocalDate date,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getBySubject(id, date, principal));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get attendance summary", description = "Returns attendance percentage for a student. subjectId/from/to are optional.")
    public ApiResponse<AttendanceSummaryResponse> getPercentage(
            @RequestParam Long studentId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getPercentage(studentId, subjectId, from, to, principal));
    }
}
