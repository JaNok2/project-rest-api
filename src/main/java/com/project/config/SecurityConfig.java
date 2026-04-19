package com.project.config;

import com.project.auth.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration.
 *
 * <p>The API is stateless and uses JWT tokens issued by {@link com.project.auth.AuthController}.
 * A custom {@link JwtAuthFilter} runs before the standard username/password filter and
 * populates the SecurityContext for every authenticated request.</p>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(c -> {})
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers("/static/**", "/favicon.ico", "/error").permitAll()

                        // OpenAPI / Swagger UI
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()

                        // Authenticated user — self service
                        .requestMatchers(HttpMethod.GET, "/auth/me").authenticated()
                        .requestMatchers("/users/me", "/users/me/**").authenticated()

                        // User management — admin only (with some admin+editor read access)
                        .requestMatchers(HttpMethod.POST,   "/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,    "/users/**").hasAnyRole("ADMIN", "USER_EDIT")
                        .requestMatchers(HttpMethod.PATCH,  "/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/users/**").hasRole("ADMIN")

                        // Admin-only areas
                        .requestMatchers("/admin/logs/**").hasRole("ADMIN")
                        .requestMatchers("/admin/attendance/**").hasRole("ADMIN")

                        // Calendar — any authenticated user
                        .requestMatchers("/calendar/**").authenticated()

                        // Default
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
