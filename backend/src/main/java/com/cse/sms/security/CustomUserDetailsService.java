package com.cse.sms.security;

import com.cse.sms.entity.User;
import com.cse.sms.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Loads authentication identities from the users table using the email as username. */
@Service
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String trimmedEmail = email == null ? "" : email.trim();
        User user = userRepository.findByEmail(trimmedEmail)
                .or(() -> userRepository.findByEmail(trimmedEmail.toLowerCase(Locale.ROOT)))
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));
        return new CustomUserDetails(user);
    }
}
