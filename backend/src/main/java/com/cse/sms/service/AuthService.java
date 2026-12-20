package com.cse.sms.service;

import com.cse.sms.dto.ChangePasswordRequest;
import com.cse.sms.dto.LoginRequest;
import com.cse.sms.dto.LoginResponse;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.entity.User;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.exception.UnauthorizedException;
import com.cse.sms.mapper.UserMapper;
import com.cse.sms.repository.UserRepository;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Authentication operations: credential verification, token issue, and current-user lookup. */
@Service
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail() == null ? "" : request.getEmail().trim(),
                            request.getPassword()
                    )
            );
        } catch (AuthenticationException ex) {
            // Deliberately generic: do not reveal whether the email exists.
            throw new UnauthorizedException("Invalid email or password");
        }

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        String accessToken = jwtService.generateToken(principal);

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + principal.getId()
                ));
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs())
                .userId(principal.getId())
                .email(principal.getEmail())
                .role(principal.getRole())
                .studentId(principal.getStudentId())
                .teacherId(principal.getTeacherId())
                .build();
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(CustomUserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required");
        }

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + principal.getId()
                ));
        return userMapper.toResponse(user);
    }

    public void changePassword(ChangePasswordRequest request, CustomUserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required");
        }

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + principal.getId()
                ));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must be different from the current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
