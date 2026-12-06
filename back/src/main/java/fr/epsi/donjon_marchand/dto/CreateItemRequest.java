package fr.epsi.donjon_marchand.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateItemRequest(
		@NotBlank(message = "Le nom de l'objet est obligatoire.") String name,
		String description,
		@NotNull(message = "Le prix est obligatoire.") BigDecimal price,
		@NotNull(message = "Le stock est obligatoire.") Integer stock) {
}
