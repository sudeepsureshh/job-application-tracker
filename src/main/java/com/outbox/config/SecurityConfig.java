package com.outbox.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        // Static assets only. Note that /api/documents/** is
                        // NOT here — those are the files with your address on.
                        .requestMatchers("/css/**", "/js/**", "/favicon.ico").permitAll()
                        .requestMatchers("/login","/error").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout(Customizer.withDefaults())
                // CSRF stays ON. Thymeleaf's th:action injects the token into
                // every form automatically, so this costs you nothing.
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        // Cost factor 12: slow enough to make brute force expensive, fast
        // enough that login still feels instant.
        return new BCryptPasswordEncoder(12);
    }
}
