package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.CourseRequest;
import com.cse.sms.dto.CourseResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.CourseService;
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

/** Course HTTP endpoints. */
@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Course management")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List courses", description = "Authenticated users. Supports search, pagination, and sorting.")
    public ApiResponse<PageResponse<CourseResponse>> search(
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
    @Operation(summary = "Get course by id", description = "Authenticated users.")
    public ApiResponse<CourseResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getById(id, principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create course", description = "Admin only.")
    public ApiResponse<CourseResponse> create(
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.create(request, principal), "Course created");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update course", description = "Admin only.")
    public ApiResponse<CourseResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.update(id, request, principal), "Course updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete course", description = "Admin only.")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.delete(id, principal);
        return ApiResponse.<Void>ok(null, "Course deleted");
    }
}
