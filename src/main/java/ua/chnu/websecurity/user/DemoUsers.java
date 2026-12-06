package ua.chnu.websecurity.user;

import java.util.List;

/**
 * Task 5: three users with different roles.
 * <pre>
 *  admin   / admin   — ROLE_ADMIN   : everything
 *  manager / manager — ROLE_MANAGER : read, create, update items
 *  user    / user    — ROLE_USER    : read items only
 * </pre>
 * Plain-text passwords are for the lab only; they are stored BCrypt-encoded.
 */
public final class DemoUsers {

    public record DemoUser(String username, String password, String role) {
    }

    public static final List<DemoUser> ALL = List.of(
            new DemoUser("admin", "admin", "ADMIN"),
            new DemoUser("manager", "manager", "MANAGER"),
            new DemoUser("user", "user", "USER"));

    private DemoUsers() {
    }
}
