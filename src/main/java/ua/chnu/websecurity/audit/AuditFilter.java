package ua.chnu.websecurity.audit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Task 10: writes an {@link AuditNote} for every /api/ request.
 * Placed in the security chain after authentication (Basic / Bearer) and before ExceptionTranslationFilter,
 * so it knows the user and also sees 401 / 403 answers of the authorization rules.
 */
public class AuditFilter extends OncePerRequestFilter {

    private final AuditNoteRepository repository;

    public AuditFilter(AuditNoteRepository repository) {
        this.repository = repository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        try {
            chain.doFilter(request, response);
        } finally {
            String username = null;
            String authType = "ANONYMOUS";
            String tokenId = null;
            if (auth instanceof JwtAuthenticationToken jwt) {
                username = jwt.getName();
                authType = "JWT";
                tokenId = jwt.getToken().getId();
            } else if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
                username = auth.getName();
                authType = "BASIC";
            }
            String path = request.getRequestURI() + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
            repository.save(new AuditNote(username, authType, tokenId, request.getMethod(),
                    path.length() > 500 ? path.substring(0, 500) : path, response.getStatus(), request.getRemoteAddr()));
        }
    }
}
