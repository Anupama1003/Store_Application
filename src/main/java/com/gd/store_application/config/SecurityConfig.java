package com.gd.store_application.config; // Check your package name

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()))
                .authorizeHttpRequests(
                        auth ->
                                auth
                                        // Public endpoints
                                        .requestMatchers(
                                                "/api/user/register",
                                                "/api/user/login",
                                                "/api/products/**",
                                                "/h2-console/**")
                                        .permitAll()

                                        // Protected endpoints for authenticated users
                                        .requestMatchers("/api/cart/**", "/api/orders/**")
                                        .authenticated()

                                        // Keep the fallback rule
                                        .anyRequest()
                                        .authenticated());

        return http.build();
    }
}
