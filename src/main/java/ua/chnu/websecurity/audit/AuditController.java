package ua.chnu.websecurity.audit;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Task 10: reading audit notes. */
@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {

    private final AuditNoteRepository repository;

    public AuditController(AuditNoteRepository repository) {
        this.repository = repository;
    }

    /** ADMIN: last notes, optionally of one user: ?username=user&limit=20 */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AuditNote> all(@RequestParam(required = false) String username,
                               @RequestParam(defaultValue = "50") int limit) {
        PageRequest page = PageRequest.of(0, Math.max(1, Math.min(limit, 500)));
        if (username != null && !username.isBlank()) {
            return repository.findByUsernameOrderByIdDesc(username, page);
        }
        return repository.findAllByOrderByIdDesc(page);
    }

    /** ADMIN: one note. */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AuditNote one(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Audit note " + id + " not found"));
    }

    /** Any user: his own notes. */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public List<AuditNote> mine(Authentication authentication, @RequestParam(defaultValue = "50") int limit) {
        return repository.findByUsernameOrderByIdDesc(authentication.getName(),
                PageRequest.of(0, Math.max(1, Math.min(limit, 500))));
    }
}
