package ra.edu.api.service;

import ra.edu.api.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemService {
	Item create(Item item);
	Optional<Item> findById(Long id);
	List<Item> findAll();
	Optional<Item> update(Long id, Item item);
	boolean delete(Long id);
}


