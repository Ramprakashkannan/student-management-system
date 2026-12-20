package com.cse.sms.security;

import com.cse.sms.entity.Role;
import com.cse.sms.entity.User;
import com.cse.sms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests Spring Security identity loading from the users repository. */
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void loadsUserByTrimmedEmailWithRoleAuthority() {
        User user = new User();
        user.setId(7L);
        user.setEmail("admin@example.com");
        user.setPasswordHash("hash");
        user.setRole(Role.TEACHER);
        user.setEnabled(true);

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("  admin@example.com  ");

        assertEquals("admin@example.com", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertTrue(details.isEnabled());
        assertEquals("ROLE_TEACHER", details.getAuthorities().iterator().next().getAuthority());
        assertEquals(7L, ((CustomUserDetails) details).getId());
        verify(userRepository).findByEmail("admin@example.com");
    }

    @Test
    void missingUserThrowsUsernameNotFoundException() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername("missing@example.com")
        );
    }
}
