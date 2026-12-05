package fr.epsi.donjon_marchand.dto;

import java.math.BigDecimal;

public record PurchaseLineResponse(
        Long itemId,
        String itemName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal priceLine
) {
}
