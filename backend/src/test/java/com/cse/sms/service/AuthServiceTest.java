package com.cse.sms.service;

import com.cse.sms.dto.ChangePasswordRequest;
import com.cse.sms.dto.LoginRequest;
import com.cse.sms.dto.LoginResponse;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.User;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.UnauthorizedException;
import com.cse.sms.mapper.UserMapper;
import com.cse.sms.repository.UserRepository;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Tests login token issuance, last-login update, and safe current-user mapping. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService service;

    private CustomUserDetails principal() {
        User user = new User();
        user.setId(7L);
        user.setEmail("admin@example.com");
        user.setPasswordHash("unused-in-this-test");
        user.setRole(Role.ADMIN);
        user.setEnabled(true);
        return new CustomUserDetails(user);
    }

    private LoginRequest loginRequest() {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@example.com");
        request.setPassword("correct-password");
        return request;
    }

    @Test
    void loginReturnsTokenAndUpdatesLastLogin() {
        CustomUserDetails principal = principal();
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities()
        );
        User user = new User();
        user.setId(7L);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(principal)).thenReturn("signed-token");
        when(jwtService.getExpirationMs()).thenReturn(60_000L);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));

        LoginResponse response = service.login(loginRequest());

        assertEquals("signed-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(60_000L, response.getExpiresIn());
        assertEquals(7L, response.getUserId());
        assertEquals(Role.ADMIN, response.getRole());
        assertNotNull(user.getLastLoginAt());

        verify(userRepository).save(user);
    }

    @Test
    void loginWithBadCredentialsThrowsUnauthorized() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("bad credentials"));

        assertThrows(UnauthorizedException.class, () -> service.login(loginRequest()));

        verifyNoInteractions(jwtService, userRepository);
    }

    @Test
    void getCurrentUserUsesSafeResponseDto() {
        User user = new User();
        user.setId(7L);
        user.setEmail("admin@example.com");
        user.setRole(Role.ADMIN);
        UserResponse responseDto = UserResponse.builder()
                .id(7L)
                .email("admin@example.com")
                .role(Role.ADMIN)
                .build();

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(responseDto);

        UserResponse result = service.getCurrentUser(principal());

        assertEquals(7L, result.getId());
        assertEquals("admin@example.com", result.getEmail());
        assertEquals(Role.ADMIN, result.getRole());
        verify(userMapper).toResponse(user);
    }

    @Test
    void getCurrentUserWithoutPrincipalThrowsUnauthorized() {
        assertThrows(UnauthorizedException.class, () -> service.getCurrentUser(null));
    }

    private ChangePasswordRequest passwordRequest() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Admin@123");
        request.setNewPassword("NewAdmin@123");
        return request;
    }

    @Test
    void changePasswordRejectsWrongCurrentPassword() {
        User user = new User();
        user.setId(7L);
        user.setPasswordHash("old-hash");

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Admin@123", "old-hash")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> service.changePassword(passwordRequest(), principal()));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePasswordStoresNewHash() {
        User user = new User();
        user.setId(7L);
        user.setPasswordHash("old-hash");

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Admin@123", "old-hash")).thenReturn(true);
        when(passwordEncoder.matches("NewAdmin@123", "old-hash")).thenReturn(false);
        when(passwordEncoder.encode("NewAdmin@123")).thenReturn("new-hash");

        service.changePassword(passwordRequest(), principal());

        assertEquals("new-hash", user.getPasswordHash());
        verify(userRepository).save(user);
    }
}
