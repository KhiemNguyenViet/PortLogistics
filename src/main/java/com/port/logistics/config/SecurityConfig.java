package com.port.logistics.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/css/**", "/js/**", "/login", "/error", "/error/**").permitAll()
                .requestMatchers("/users/**", "/roles/**").hasRole("ADMIN")
                .requestMatchers("/gate/**").hasAnyRole("ADMIN", "MANAGER", "STAFF", "GATE")
                .requestMatchers(HttpMethod.POST, "/yard/**").hasAnyRole("ADMIN", "MANAGER", "STAFF")
                .requestMatchers("/invoices/**", "/tariffs/**").hasAnyRole("ADMIN", "MANAGER", "ACCOUNTANT")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
