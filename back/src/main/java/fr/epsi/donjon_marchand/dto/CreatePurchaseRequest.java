package fr.epsi.donjon_marchand.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record CreatePurchaseRequest(
		@NotEmpty(message = "Une commande doit contenir au moins une ligne.")
		List<@Valid PurchaseLineRequest> purchaseLines) {
}
