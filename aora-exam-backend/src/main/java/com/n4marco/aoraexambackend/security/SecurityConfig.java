package com.n4marco.aoraexambackend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, Environment environment) throws Exception {
        return http.authorizeHttpRequests(registry -> {
            registry.requestMatchers("/actuator/health").permitAll();
            registry.requestMatchers(HttpMethod.GET, "/api/v1/schools/{schoolSlug}/profile").permitAll();
            if (environment.matchesProfiles("local")) {
                registry.requestMatchers("/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**")
                        .permitAll();
            }
            registry.anyRequest().denyAll();
        }).build();
    }
}
