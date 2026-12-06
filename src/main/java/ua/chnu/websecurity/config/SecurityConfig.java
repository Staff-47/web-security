package ua.chnu.websecurity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import ua.chnu.websecurity.audit.AuditFilter;
import ua.chnu.websecurity.audit.AuditNoteRepository;
import ua.chnu.websecurity.user.DemoUsers;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] ITEMS = {"/api/v1/items", "/api/v1/items/**"};

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationConverter jwtAuthenticationConverter,
                                                   AuditNoteRepository auditNoteRepository) throws Exception {
        http
                // Task 5: access rules by role
                .authorizeHttpRequests(auth -> auth
                        // Task 8: login endpoint that issues JWT is open
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, ITEMS).hasAnyRole("USER", "MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, ITEMS).hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, ITEMS).hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, ITEMS).hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, ITEMS).hasRole("ADMIN")
                        .anyRequest().authenticated())
                // Task 3: HTTP Basic
                .httpBasic(Customizer.withDefaults())
                // Task 8: Authorization: Bearer <JWT>
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Task 4: CSRF — token in the XSRF-TOKEN cookie, sent back in the X-XSRF-TOKEN header
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        // JWT is sent in a header, not in a cookie, so CSRF does not apply to it
                        .ignoringRequestMatchers("/api/v1/auth/login")
                        .ignoringRequestMatchers(request -> {
                            String header = request.getHeader("Authorization");
                            return header != null && header.startsWith("Bearer ");
                        }))
                .addFilterAfter(new CsrfTokenResponseHeaderFilter(), CsrfFilter.class)
                // Task 10: audit notes of every API request
                .addFilterBefore(new AuditFilter(auditNoteRepository), ExceptionTranslationFilter.class);
        return http.build();
    }

    /** Task 5: admin / manager / user (see {@link DemoUsers}). */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        List<UserDetails> users = DemoUsers.ALL.stream()
                .map(u -> User.withUsername(u.username())
                        .password(encoder.encode(u.password()))
                        .roles(u.role())
                        .build())
                .toList();
        return new InMemoryUserDetailsManager(users);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
