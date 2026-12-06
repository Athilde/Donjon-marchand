package fr.epsi.donjon_marchand.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import fr.epsi.donjon_marchand.entity.Item;
import fr.epsi.donjon_marchand.repository.ItemRepository;
import fr.epsi.donjon_marchand.repository.PurchaseLineRepository;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

	@Mock
	private ItemRepository itemRepository;

	@Mock
	private PurchaseLineRepository purchaseLineRepository;

	@InjectMocks
	private ItemService itemService;

	@Test
	void createsItem() {
		Item item = new Item("Potion", "Healing potion", BigDecimal.TEN, 4);
		when(itemRepository.save(item)).thenReturn(item);

		assertSame(item, itemService.createItem(item));
		verify(itemRepository).save(item);
	}

	@Test
	void returnsEmptyListWhenNoItemsExist() {
		when(itemRepository.findAll()).thenReturn(List.of());

		assertEquals(List.of(), itemService.listItems());
	}

	@Test
	void updatingMissingItemReturnsNotFound() {
		when(itemRepository.findById(42L)).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> itemService.updateItem(42L, new Item("Potion", "Healing potion", BigDecimal.TEN, 4)));

		assertEquals(404, exception.getStatusCode().value());
		verify(itemRepository, never()).save(any(Item.class));
	}
}
