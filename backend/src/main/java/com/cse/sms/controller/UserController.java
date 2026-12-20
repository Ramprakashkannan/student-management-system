package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.dto.ResetPasswordRequest;
import com.cse.sms.dto.UserRequest;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Administrative login-account endpoints. Passwords are never returned. */
@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Administrative login account management")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List accounts", description = "Admin only. Supports search, pagination, and sorting.")
    public ApiResponse<PageResponse<UserResponse>> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.search(search, page, size, sortBy, direction, principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create account",
            description = "Admin only. Password is stored as a BCrypt hash and never returned."
    )
    public ApiResponse<UserResponse> create(
            @Valid @RequestBody UserRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.create(request, principal), "Account created");
    }

    @PutMapping("/{id}/password")
    @Operation(
            summary = "Reset an account password",
            description = "Admin only. Sets a temporary BCrypt-hashed password for another user."
    )
    public ApiResponse<UserResponse> resetPassword(
            @PathVariable Long id,
            @Valid @RequestBody ResetPasswordRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.resetPassword(id, request, principal), "Password reset");
    }
}
