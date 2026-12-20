package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.ProfileUpdateRequest;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Limited self-service profile endpoint for the signed-in user. */
@RestController
@RequestMapping("/api/profile")
@Tag(name = "Profile", description = "Self-service profile fields")
public class ProfileController {

    private final ProfileService service;

    public ProfileController(ProfileService service) {
        this.service = service;
    }

    @PutMapping("/me")
    @Operation(
            summary = "Update own profile",
            description = "Students may change phone/address; teachers may change phone/department."
    )
    public ApiResponse<UserResponse> update(
            @Valid @RequestBody ProfileUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.update(request, principal), "Profile updated");
    }
}
