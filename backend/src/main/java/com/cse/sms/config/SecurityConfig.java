package com.cse.sms.config;

import com.cse.sms.security.CustomUserDetailsService;
import com.cse.sms.security.JwtAuthenticationFilter;
import com.cse.sms.security.RestAccessDeniedHandler;
import com.cse.sms.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/** Stateless JWT security chain with role-based URL rules and JSON 401/403 responses. */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/auth/login",
            "/api-docs/**",
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/error"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CorsConfigurationSource corsConfigurationSource,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler
    ) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()

                        // The handshake validates its own JWT query parameter.
                        .requestMatchers("/ws/**").permitAll()

                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Creating and listing login accounts is an Admin-only operation.
                        .requestMatchers("/api/users", "/api/users/**").hasRole("ADMIN")

                        // Fees: admins manage all invoices; students only read their own.
                        .requestMatchers(HttpMethod.GET, "/api/fees", "/api/fees/**")
                        .hasAnyRole("ADMIN", "STUDENT")
                        .requestMatchers("/api/fees", "/api/fees/**").hasRole("ADMIN")

                        // Announcements: everyone reads, only admins write.
                        .requestMatchers(HttpMethod.GET, "/api/announcements", "/api/announcements/**")
                        .authenticated()
                        .requestMatchers("/api/announcements", "/api/announcements/**").hasRole("ADMIN")

                        // CSV routes must be declared before the /{id} detail rule.
                        .requestMatchers(HttpMethod.GET, "/api/students/export")
                        .hasAnyRole("ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.POST, "/api/students/import").hasRole("ADMIN")

                        // A student may open only their own student record. Writes and the
                        // student list are Admin/Teacher only; services still check ownership.
                        .requestMatchers(HttpMethod.GET, "/api/students/{id}")
                        .hasAnyRole("ADMIN", "TEACHER", "STUDENT")
                        .requestMatchers("/api/students", "/api/students/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        // A teacher may open only their own teacher record. Everything else
                        // in this group is Admin only.
                        .requestMatchers(HttpMethod.GET, "/api/teachers/{id}")
                        .hasAnyRole("ADMIN", "TEACHER")
                        .requestMatchers("/api/teachers", "/api/teachers/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(DaoAuthenticationProvider authenticationProvider) {
        return new ProviderManager(authenticationProvider);
    }
}
