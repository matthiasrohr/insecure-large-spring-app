package com.example.appsecverificationtarget.config;

import com.example.appsecverificationtarget.authentication.CredentialLoggingFilter;
import com.example.appsecverificationtarget.authentication.SignedJwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SignedJwtAuthenticationFilter signedJwtAuthenticationFilter, CredentialLoggingFilter credentialLoggingFilter) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/login", "/register", "/assets/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/admin/report").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/orders/search", "/api/orders/status-feed").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/documents/search", "/api/documents/safe-search", "/api/documents/public-feed").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/integration/fetch", "/api/files/read", "/api/tools/lookup").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/output/preview", "/api/output/plain-preview").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/legacy-admin/audit", "/api/legacy-session/orders").permitAll()
                        .requestMatchers("/api/legacy-sqlite/**").permitAll()
                        .requestMatchers("/legacy/admin", "/legacy/admin/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/xml/preview").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/signed-jwt/token").authenticated()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/crypto/**").permitAll()
                        .requestMatchers("/api/legacy-crypto/**").permitAll()
                        .requestMatchers("/api/secure-jwt/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .httpBasic(Customizer.withDefaults())
                .addFilterBefore(signedJwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(credentialLoggingFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public UserDetailsManager userDetailsService(PasswordEncoder passwordEncoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("alice")
                        .password(passwordEncoder.encode("password"))
                        .roles("USER")
                        .build(),
                User.withUsername("bob")
                        .password(passwordEncoder.encode("password"))
                        .roles("USER")
                        .build(),
                User.withUsername("admin")
                        .password(passwordEncoder.encode("password"))
                        .roles("ADMIN", "USER")
                        .build()
                , User.withUsername("analyst")
                        .password(passwordEncoder.encode("password"))
                        .roles("ANALYST", "USER")
                        .build()
                , User.withUsername("auditor")
                        .password(passwordEncoder.encode("password"))
                        .roles("AUDITOR", "USER")
                        .build()
                , User.withUsername("billing")
                        .password(passwordEncoder.encode("password"))
                        .roles("BILLING", "USER")
                        .build()
                , User.withUsername("catalog")
                        .password(passwordEncoder.encode("password"))
                        .roles("CATALOG_MANAGER", "USER")
                        .build()
                , User.withUsername("client-manager")
                        .password(passwordEncoder.encode("password"))
                        .roles("CLIENT_MANAGER", "USER")
                        .build()
                , User.withUsername("compliance")
                        .password(passwordEncoder.encode("password"))
                        .roles("COMPLIANCE", "USER")
                        .build()
                , User.withUsername("developer")
                        .password(passwordEncoder.encode("password"))
                        .roles("DEVELOPER", "USER")
                        .build()
                , User.withUsername("operations")
                        .password(passwordEncoder.encode("password"))
                        .roles("OPERATIONS", "USER")
                        .build()
                , User.withUsername("partner")
                        .password(passwordEncoder.encode("password"))
                        .roles("PARTNER", "USER")
                        .build()
                , User.withUsername("support")
                        .password(passwordEncoder.encode("password"))
                        .roles("SUPPORT", "USER")
                        .build()
                , User.withUsername("tenant-admin")
                        .password(passwordEncoder.encode("password"))
                        .roles("TENANT_ADMIN", "USER")
                        .build()
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
