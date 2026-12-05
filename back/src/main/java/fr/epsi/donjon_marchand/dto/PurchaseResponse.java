package fr.epsi.donjon_marchand.dto;

import fr.epsi.donjon_marchand.entity.PurchaseStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseResponse(
        Long idPurchase,
        LocalDateTime purchaseDate,
        PurchaseStatus status,
        List<PurchaseLineResponse> purchaseLines,
        BigDecimal totalPrice
) {

}
