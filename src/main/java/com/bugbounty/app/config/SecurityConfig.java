package com.bugbounty.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF globally for the sake of demonstrating CSRF vulnerability easily
                // on specific forms
                // In a real app, you would enable it. Here we might want it enabled generally
                // but disabled for the specific vulnerable endpoint?
                // To properly demonstrate CSRF attack, we need it disabled or we need to show
                // how to bypass it (which is hard if enabled correctly).
                // Let's Dsiable it for the /vuln/csrf endpoint specifically if possible, or
                // just globally for this learning app.
                // For now, I'll disable it GLOBALLY to make the "Vulnerable" parts work as
                // expected for the user to exploit.
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.disable())) // For H2 Console
                .authorizeHttpRequests((requests) -> requests
                        .requestMatchers("/h2-console/**", "/css/**", "/js/**", "/images/**", "/register", "/login")
                        .permitAll()
                        .requestMatchers("/vuln/admin/**").permitAll() // Intentionally exposing admin for Broken Access
                                                                       // Control demo
                        .anyRequest().authenticated())
                .formLogin((form) -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout((logout) -> logout.permitAll());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Check if we need to explicitly expose AuthenticationManager or if Spring Boot
    // auto-configuration handles it.
    // For simple formLogin with UserDetailsService bean present, it should work
    // automatically.

}
