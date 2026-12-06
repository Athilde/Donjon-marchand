package fr.epsi.donjon_marchand.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import fr.epsi.donjon_marchand.entity.Item;
import fr.epsi.donjon_marchand.dto.CreateItemRequest;
import fr.epsi.donjon_marchand.dto.UpdateItemAvailabilityRequest;
import fr.epsi.donjon_marchand.service.ItemService;

@RestController
@RequestMapping("/api/objets")
public class ItemController {

	private final ItemService itemService;

	public ItemController(ItemService itemService) {
		this.itemService = itemService;
	}

	@GetMapping
	public List<Item> listItems() {
		return itemService.listItems();
	}

	@PostMapping
	public ResponseEntity<Item> createItem(@Valid @RequestBody CreateItemRequest request) {
		Item item = new Item(request.name(), request.description(), request.price(), request.stock());
		return ResponseEntity.status(HttpStatus.CREATED).body(itemService.createItem(item));
	}

	@PutMapping("/{id}")
	public Item updateItem(@PathVariable Long id, @RequestBody Item item) {
		return itemService.updateItem(id, item);
	}

	@PatchMapping("/{id}/disponibilite")
	public Item updateAvailability(
			@PathVariable Long id,
			@RequestBody UpdateItemAvailabilityRequest request) {
		if (request.available() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The available field is required.");
		}
		return itemService.updateAvailability(id, request.available());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
		itemService.deleteItem(id);
		return ResponseEntity.noContent().build();
	}
}
