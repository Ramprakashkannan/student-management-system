package com.cse.sms.controller;

import com.cse.sms.dto.AnnouncementRequest;
import com.cse.sms.dto.AnnouncementResponse;
import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.AnnouncementService;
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

/** Announcement endpoints. The service filters non-admin reads by role and course. */
@RestController
@RequestMapping("/api/announcements")
@Tag(name = "Announcements", description = "Role-targeted notices for the academy")
public class AnnouncementController {

    private final AnnouncementService service;

    public AnnouncementController(AnnouncementService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
            summary = "List announcements",
            description = "Admin sees all; other roles see published, in-date, targeted posts."
    )
    public ApiResponse<PageResponse<AnnouncementResponse>> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) Long courseId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.search(search, page, size, sortBy, direction, courseId, principal));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get announcement by id", description = "Hidden posts return 403 for non-admins.")
    public ApiResponse<AnnouncementResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getById(id, principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create announcement", description = "Admin only.")
    public ApiResponse<AnnouncementResponse> create(
            @Valid @RequestBody AnnouncementRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.create(request, principal), "Announcement created");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update announcement", description = "Admin only.")
    public ApiResponse<AnnouncementResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AnnouncementRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.update(id, request, principal), "Announcement updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete announcement", description = "Admin only.")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.delete(id, principal);
        return ApiResponse.<Void>ok(null, "Announcement deleted");
    }
}
