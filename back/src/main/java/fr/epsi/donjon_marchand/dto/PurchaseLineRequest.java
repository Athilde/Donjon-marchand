package fr.epsi.donjon_marchand.dto;

import jakarta.validation.constraints.NotNull;

public record PurchaseLineRequest(
		@NotNull(message = "L'identifiant de l'objet est obligatoire.") Long itemId,
		@NotNull(message = "La quantité est obligatoire.") Integer quantity) {
}
