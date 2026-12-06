package fr.epsi.donjon_marchand.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import fr.epsi.donjon_marchand.entity.Item;
import fr.epsi.donjon_marchand.exception.ItemHasPurchaseHistoryException;
import fr.epsi.donjon_marchand.repository.ItemRepository;
import fr.epsi.donjon_marchand.repository.PurchaseLineRepository;

@Service
public class ItemService {

	private final ItemRepository itemRepository;
	private final PurchaseLineRepository purchaseLineRepository;

	public ItemService(ItemRepository itemRepository, PurchaseLineRepository purchaseLineRepository) {
		this.itemRepository = itemRepository;
		this.purchaseLineRepository = purchaseLineRepository;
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
		return itemRepository.save(item);
	}

	public Item updateAvailability(Long id, boolean available) {
		Item item = findItemById(id);
		item.setAvailable(available);
		return itemRepository.save(item);
	}

	public void deleteItem(Long id) {
		Item item = findItemById(id);
		if (purchaseLineRepository.existsByItem_Id(id)) { // Item isn't deletable if it has purchase history
			throw new ItemHasPurchaseHistoryException();
		}
		itemRepository.delete(item);
	}

	private Item findItemById(Long id) {
		return itemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
	}
}
