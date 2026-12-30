package br.dev.raul.alertevent.ingestion.adapter.in.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

class ApiKeyFilter extends OncePerRequestFilter {
    private final Map<String, String> keys; // source -> key

    ApiKeyFilter(Map<String, String> keys) {
        this.keys = keys;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        var sent = request.getHeader("X-API-Key");
        if (sent != null) {
            keys.forEach((source, key) -> {
                if (!key.isBlank() && matches(key, sent)) {
                    var context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(new UsernamePasswordAuthenticationToken(
                            source, null, AuthorityUtils.createAuthorityList("ROLE_INGEST")));
                    SecurityContextHolder.setContext(context);
                }
            });
        }
        chain.doFilter(request, response);
    }

    // constant-time comparison
    private boolean matches(String expected, String sent) {
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                sent.getBytes(StandardCharsets.UTF_8));
    }
}
