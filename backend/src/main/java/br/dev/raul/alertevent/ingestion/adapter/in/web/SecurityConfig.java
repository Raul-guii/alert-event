package br.dev.raul.alertevent.ingestion.adapter.in.web;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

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
                        .requestMatchers(HttpMethod.GET, "/api/v1/alerts").hasRole("OPERATOR")
                        .anyRequest().denyAll())
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(new ApiKeyFilter(properties.apiKeys()),
                        UsernamePasswordAuthenticationFilter.class)
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(@Value("${alertevent.operator-password:}") String password,
                             PasswordEncoder encoder) {
        var manager = new InMemoryUserDetailsManager();
        if (!password.isBlank()) { // no password, no user
            manager.createUser(User.withUsername("operator")
                    .password(encoder.encode(password))
                    .roles("OPERATOR")
                    .build());
        }
        return manager;
    }
}
