package fr.epsi.donjon_marchand.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import fr.epsi.donjon_marchand.entity.Item;
import fr.epsi.donjon_marchand.repository.ItemRepository;

@Service
public class ItemService {

	private final ItemRepository itemRepository;

	public ItemService(ItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}

	public List<Item> listItems() {
		return itemRepository.findAll();
	}

	public Item createItem(Item item) {
		return itemRepository.save(item);
	}

	public Item updateItem(Long id, Item updatedItem) {
		Item item = findItemById(id);
		item.setName(updatedItem.getName());
		item.setDescription(updatedItem.getDescription());
		item.setPrice(updatedItem.getPrice());
		item.setStock(updatedItem.getStock());
		item.setAvailable(updatedItem.isAvailable());
		return itemRepository.save(item);
	}

	public void deleteItem(Long id) {
		Item item = findItemById(id);
		item.setAvailable(false);
		itemRepository.save(item);
	}

	private Item findItemById(Long id) {
		return itemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
	}
}
