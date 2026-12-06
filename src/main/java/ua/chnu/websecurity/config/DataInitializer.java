package ua.chnu.websecurity.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ua.chnu.websecurity.item.Item;
import ua.chnu.websecurity.item.ItemRepository;

import java.math.BigDecimal;

/** Demo data: three items with ids 1, 2, 3. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ItemRepository repository;

    public DataInitializer(ItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(new Item("Laptop", "15-inch laptop for development", new BigDecimal("28999.00"), 5));
        repository.save(new Item("Keyboard", "Mechanical keyboard", new BigDecimal("2499.00"), 12));
        repository.save(new Item("Monitor", "27-inch IPS monitor", new BigDecimal("8999.00"), 7));
    }
}
