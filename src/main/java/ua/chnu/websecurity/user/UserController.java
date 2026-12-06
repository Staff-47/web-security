package ua.chnu.websecurity.user;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Task 6: routes protected by annotations. */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    /** Any authenticated user: information about himself. */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Map<String, Object> me(Authentication authentication) {
        return Map.of(
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    /** ADMIN only: list of all users. */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Map<String, String>> all() {
        return DemoUsers.ALL.stream()
                .map(u -> Map.of("username", u.username(), "role", u.role()))
                .toList();
    }

    /** ADMIN — any profile; other users — only their own profile. */
    @GetMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN') or #username == authentication.name")
    public Map<String, String> one(@P("username") @PathVariable String username) {
        return DemoUsers.ALL.stream()
                .filter(u -> u.username().equals(username))
                .findFirst()
                .map(u -> Map.of("username", u.username(), "role", u.role()))
                .orElseThrow(() -> new UserNotFoundException(username));
    }
}
