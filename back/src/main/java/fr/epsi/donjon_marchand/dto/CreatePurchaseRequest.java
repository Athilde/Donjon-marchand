package fr.epsi.donjon_marchand.dto;

import java.util.List;

public record CreatePurchaseRequest(List<PurchaseLineRequest> purchaseLines) {
}
