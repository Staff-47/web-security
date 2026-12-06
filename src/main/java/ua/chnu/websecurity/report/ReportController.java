package ua.chnu.websecurity.report;

import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.chnu.websecurity.item.Item;
import ua.chnu.websecurity.item.ItemRepository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Task 6: reports protected by @Secured and @RolesAllowed. */
@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ItemRepository repository;

    public ReportController(ItemRepository repository) {
        this.repository = repository;
    }

    /** MANAGER and ADMIN: stock summary. */
    @GetMapping("/stock")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public Map<String, Object> stock() {
        List<Item> items = repository.findAll();
        BigDecimal value = items.stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", items.size());
        result.put("totalQuantity", items.stream().mapToInt(Item::getQuantity).sum());
        result.put("totalValue", value);
        return result;
    }

    /** ADMIN only: items more expensive than ?min= (default 5000). */
    @GetMapping("/expensive")
    @RolesAllowed("ADMIN")
    public List<Item> expensive(@RequestParam(defaultValue = "5000") BigDecimal min) {
        return repository.findAll().stream()
                .filter(i -> i.getPrice().compareTo(min) > 0)
                .toList();
    }
}
