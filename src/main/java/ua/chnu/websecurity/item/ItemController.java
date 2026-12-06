package ua.chnu.websecurity.item;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final ItemService service;

    public ItemController(ItemService service) {
        this.service = service;
    }

    /** Show all items, optional filter: ?search=lap */
    @GetMapping
    public List<Item> getAll(@RequestParam(required = false) String search) {
        return service.findAll(search);
    }

    /** Read one item. */
    @GetMapping("/{id}")
    public Item getOne(@PathVariable Long id) {
        return service.findById(id);
    }

    /** Create one item. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Item create(@Valid @RequestBody ItemRequest request) {
        return service.create(request.toItem());
    }

    /** Full update. */
    @PutMapping("/{id}")
    public Item update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return service.update(id, request.toItem());
    }

    /** Partial update. */
    @PatchMapping("/{id}")
    public Item patch(@PathVariable Long id, @Valid @RequestBody ItemPatchRequest request) {
        return service.patch(id, request);
    }

    /** Delete one item. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
