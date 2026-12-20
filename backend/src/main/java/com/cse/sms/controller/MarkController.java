package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.MarkRequest;
import com.cse.sms.dto.MarkResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.MarkService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Examination mark HTTP endpoints. */
@RestController
@RequestMapping("/api/marks")
@Tag(name = "Marks", description = "Mark entry and lookup")
public class MarkController {

    private final MarkService service;

    public MarkController(MarkService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record marks", description = "Admin or assigned Teacher. Student must be enrolled in the subject.")
    public ApiResponse<MarkResponse> record(
            @Valid @RequestBody MarkRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.record(request, principal), "Marks recorded");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update marks", description = "Admin or assigned Teacher.")
    public ApiResponse<MarkResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody MarkRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.update(id, request, principal), "Marks updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete marks", description = "Admin or assigned Teacher.")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.delete(id, principal);
        return ApiResponse.<Void>ok(null, "Marks deleted");
    }

    @GetMapping("/student/{id}")
    @Operation(summary = "Get marks by student", description = "Admin, assigned Teacher, or owning Student.")
    public ApiResponse<List<MarkResponse>> getByStudent(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getByStudent(id, principal));
    }

    @GetMapping("/subject/{id}")
    @Operation(summary = "Get marks by subject", description = "Admin or assigned Teacher.")
    public ApiResponse<List<MarkResponse>> getBySubject(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getBySubject(id, principal));
    }
}
