package ra.edu.api.service.impl;

import org.springframework.stereotype.Service;
import ra.edu.api.model.Item;
import ra.edu.api.service.ItemService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ItemServiceImpl implements ItemService {
    private final ConcurrentMap<Long, Item> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(0);

    public ItemServiceImpl() {
        // seed with a couple items
        create(new Item(null, "Apple", "Fresh red apple", 100, 0.5));
        create(new Item(null, "Banana", "Yellow banana", 200, 0.2));
    }

    @Override
    public Item create(Item item) {
        long id = idGen.incrementAndGet();
        item.setId(id);
        store.put(id, item);
        return item;
    }

    @Override
    public Optional<Item> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Item> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Optional<Item> update(Long id, Item item) {
        return Optional.ofNullable(store.computeIfPresent(id, (k, v) -> {
            v.setName(item.getName());
            v.setDescription(item.getDescription());
            v.setQuantity(item.getQuantity());
            v.setPrice(item.getPrice());
            return v;
        }));
    }

    @Override
    public boolean delete(Long id) {
        return store.remove(id) != null;
    }
}

