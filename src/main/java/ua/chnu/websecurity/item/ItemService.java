package ua.chnu.websecurity.item;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository repository;

    public ItemService(ItemRepository repository) {
        this.repository = repository;
    }

    public List<Item> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    public Item findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ItemNotFoundException(id));
    }

    public Item create(Item item) {
        return repository.saveAndFlush(item);
    }

    public Item update(Long id, Item changes) {
        Item item = findById(id);
        item.setName(changes.getName());
        item.setDescription(changes.getDescription());
        item.setPrice(changes.getPrice());
        item.setQuantity(changes.getQuantity());
        return repository.saveAndFlush(item);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
