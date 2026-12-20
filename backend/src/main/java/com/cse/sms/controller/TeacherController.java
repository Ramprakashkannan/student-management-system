package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.dto.TeacherRequest;
import com.cse.sms.dto.TeacherResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.TeacherService;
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

/** Teacher profile HTTP endpoints. */
@RestController
@RequestMapping("/api/teachers")
@Tag(name = "Teachers", description = "Teacher profile management")
public class TeacherController {

    private final TeacherService service;

    public TeacherController(TeacherService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List teachers", description = "Admin only. Supports search, pagination, and sorting.")
    public ApiResponse<PageResponse<TeacherResponse>> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.search(search, page, size, sortBy, direction, principal));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get teacher by id", description = "Admin or the owning Teacher.")
    public ApiResponse<TeacherResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getById(id, principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create teacher", description = "Admin only.")
    public ApiResponse<TeacherResponse> create(
            @Valid @RequestBody TeacherRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.create(request, principal), "Teacher created");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update teacher", description = "Admin only.")
    public ApiResponse<TeacherResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TeacherRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.update(id, request, principal), "Teacher updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete teacher", description = "Admin only.")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.delete(id, principal);
        return ApiResponse.<Void>ok(null, "Teacher deleted");
    }
}
