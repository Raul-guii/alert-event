package br.dev.raul.alertevent.ingestion.adapter.in.web;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableConfigurationProperties(SecurityConfig.ApiKeys.class)
public class SecurityConfig {

    @ConfigurationProperties("alertevent")
    record ApiKeys(Map<String, String> apiKeys) {}

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, ApiKeys properties) throws Exception {
        return http
                .csrf(csrf -> csrf.disable()) // no cookies, auth is by header
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/error", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/events").hasRole("INGEST")
                        .anyRequest().denyAll())
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(new ApiKeyFilter(properties.apiKeys()),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
