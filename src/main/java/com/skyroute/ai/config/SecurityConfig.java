package com.skyroute.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                        )
                        .accessDeniedHandler((request, response, ex) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"message\":\"Access denied: Admin role required\"}");                        })
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/auth/**", "/api/health").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/flights")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/api/flights/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/flights/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/flights/**")
                        .hasAnyRole("ADMIN", "CUSTOMER")

                        .requestMatchers(HttpMethod.GET, "/api/bookings/all")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/bookings/**")
                        .hasAnyRole("ADMIN", "CUSTOMER")

                        .requestMatchers("/api/admin/dashboard/**").hasRole("ADMIN")

                        .requestMatchers("/api/ai/**").hasAnyRole("ADMIN", "CUSTOMER")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}