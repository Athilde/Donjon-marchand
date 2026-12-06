package fr.epsi.donjon_marchand.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

import fr.epsi.donjon_marchand.dto.CreatePurchaseRequest;
import fr.epsi.donjon_marchand.dto.PurchaseLineRequest;
import fr.epsi.donjon_marchand.entity.Item;
import fr.epsi.donjon_marchand.entity.Purchase;
import fr.epsi.donjon_marchand.exception.ItemNotFoundException;
import fr.epsi.donjon_marchand.repository.ItemRepository;
import fr.epsi.donjon_marchand.repository.PurchaseRepository;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {

	@Mock
	private ItemRepository itemRepository;

	@Mock
	private PurchaseRepository purchaseRepository;

	@InjectMocks
	private PurchaseService purchaseService;

	@Test
	void createsPurchaseAndDecreasesStock() {
		Item item = new Item("Potion", "Healing potion", BigDecimal.TEN, 5);
		when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
		when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Purchase purchase = purchaseService.createPurchase(
				new CreatePurchaseRequest(List.of(new PurchaseLineRequest(1L, 2))));

		assertEquals(3, item.getStock());
		assertEquals(1, purchase.getPurchaseLines().size());
		assertEquals(new BigDecimal("20"), purchase.getTotalPrice());
		verify(purchaseRepository).save(purchase);
	}

	@Test
	void allowsPurchaseOfTheEntireStock() {
		Item item = new Item("Potion", "Healing potion", BigDecimal.TEN, 2);
		when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
		when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Purchase purchase = purchaseService.createPurchase(
				new CreatePurchaseRequest(List.of(new PurchaseLineRequest(1L, 2))));

		assertEquals(0, item.getStock());
		assertFalse(item.isAvailable());
		assertEquals(1, purchase.getPurchaseLines().size());
	}

	@Test
	void missingItemPreventsPurchase() {
		when(itemRepository.findById(42L)).thenReturn(Optional.empty());

		assertThrows(ItemNotFoundException.class, () -> purchaseService.createPurchase(
				new CreatePurchaseRequest(List.of(new PurchaseLineRequest(42L, 1)))));

		verify(purchaseRepository, never()).save(any(Purchase.class));
	}
}
