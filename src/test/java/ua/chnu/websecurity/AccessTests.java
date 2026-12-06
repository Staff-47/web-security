package ua.chnu.websecurity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ua.chnu.websecurity.item.Item;
import ua.chnu.websecurity.item.ItemRepository;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Task 7. Access testing — 10 JUnit tests of authentication and authorization rules. */
@SpringBootTest
@AutoConfigureMockMvc
class AccessTests {

    private static final String ITEMS = "/api/v1/items";
    private static final String NEW_ITEM = """
            {"name": "Test item", "description": "JUnit", "price": 10.00, "quantity": 1}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ItemRepository repository;

    private Long newItemId() {
        return repository.save(new Item("To delete", "", BigDecimal.ONE, 1)).getId();
    }

    @Test
    @DisplayName("1. Anonymous request is rejected with 401")
    void anonymousIsUnauthorized() throws Exception {
        mvc.perform(get(ITEMS)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("2. Wrong password is rejected with 401")
    void wrongPasswordIsUnauthorized() throws Exception {
        mvc.perform(get(ITEMS).with(httpBasic("user", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("3. USER can read items (200)")
    void userCanReadItems() throws Exception {
        mvc.perform(get(ITEMS).with(httpBasic("user", "user"))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("4. USER cannot create items (403)")
    void userCannotCreate() throws Exception {
        mvc.perform(post(ITEMS).with(httpBasic("user", "user")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_ITEM))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("5. MANAGER can create items (201), audit createdBy = manager")
    void managerCanCreate() throws Exception {
        mvc.perform(post(ITEMS).with(httpBasic("manager", "manager")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_ITEM))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdBy").value("manager"));
    }

    @Test
    @DisplayName("6. MANAGER cannot delete items (403)")
    void managerCannotDelete() throws Exception {
        mvc.perform(delete(ITEMS + "/" + newItemId()).with(httpBasic("manager", "manager")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("7. ADMIN can delete items (204)")
    void adminCanDelete() throws Exception {
        mvc.perform(delete(ITEMS + "/" + newItemId()).with(httpBasic("admin", "admin")).with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("8. POST without CSRF token is rejected with 403 even for ADMIN")
    void postWithoutCsrfIsForbidden() throws Exception {
        mvc.perform(post(ITEMS).with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_ITEM))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("9. @PreAuthorize: USER cannot list users (403)")
    void userCannotListUsers() throws Exception {
        mvc.perform(get("/api/v1/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    @DisplayName("10. @Secured: MANAGER can read the stock report (200)")
    void managerCanReadStockReport() throws Exception {
        mvc.perform(get("/api/v1/reports/stock")).andExpect(status().isOk());
    }
}
