package ua.chnu.websecurity.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/** Task 6: enables @PreAuthorize / @PostAuthorize, @Secured and @RolesAllowed on controller methods. */
@Configuration
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
public class MethodSecurityConfig {
}
