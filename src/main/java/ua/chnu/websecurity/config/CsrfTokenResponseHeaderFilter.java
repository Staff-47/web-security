package ua.chnu.websecurity.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Task 4 (CSRF): Spring Security 6 creates the CSRF token lazily. This filter loads it on every request,
 * so the XSRF-TOKEN cookie is always sent, and also returns the token in the X-XSRF-TOKEN response header
 * (handy for HTTP clients: IntelliJ HTTP Client, Postman).
 */
public class CsrfTokenResponseHeaderFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-XSRF-TOKEN";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (token != null) {
            response.setHeader(HEADER, token.getToken());
        }
        chain.doFilter(request, response);
    }
}
