package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.ChangePasswordRequest;
import com.cse.sms.dto.LoginRequest;
import com.cse.sms.dto.LoginResponse;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public login endpoint and authenticated identity endpoints. */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Login and current-user endpoints")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Validates email/password and returns a JWT access token.")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request), "Login successful");
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Returns the authenticated user's safe profile.")
    public ApiResponse<UserResponse> me(@AuthenticationPrincipal CustomUserDetails principal) {
        return ApiResponse.ok(authService.getCurrentUser(principal));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Stateless logout acknowledgement. The client should discard the token.")
    public ApiResponse<Void> logout() {
        // JWT is stateless; the client discards its token.
        return ApiResponse.<Void>ok(null, "Logout successful");
    }

    @PostMapping("/change-password")
    @Operation(
            summary = "Change own password",
            description = "Requires the current password. The new password is stored as a BCrypt hash."
    )
    public ApiResponse<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        authService.changePassword(request, principal);
        return ApiResponse.<Void>ok(null, "Password changed");
    }
}
