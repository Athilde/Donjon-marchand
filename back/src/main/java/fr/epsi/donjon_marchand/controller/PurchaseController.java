package fr.epsi.donjon_marchand.controller;

import fr.epsi.donjon_marchand.dto.CreatePurchaseRequest;
import fr.epsi.donjon_marchand.dto.PurchaseLineResponse;
import fr.epsi.donjon_marchand.dto.PurchaseResponse;
import fr.epsi.donjon_marchand.entity.Purchase;
import fr.epsi.donjon_marchand.entity.PurchaseLine;
import fr.epsi.donjon_marchand.service.PurchaseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    public ResponseEntity<PurchaseResponse> createPurchase(@Valid @RequestBody CreatePurchaseRequest request){
        Purchase purchase = purchaseService.createPurchase(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(purchase));
    }

    @GetMapping
    public List<PurchaseResponse> listPurchases() {
        return purchaseService.listPurchases().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public PurchaseResponse getPurchase(@PathVariable Long id) {
        return toResponse(purchaseService.getPurchase(id));
    }

    private PurchaseLineResponse toLineResponse(PurchaseLine purchaseLine) {
        return new PurchaseLineResponse(
                purchaseLine.getItem().getId(),
                purchaseLine.getItem().getName(),
                purchaseLine.getQuantity(),
                purchaseLine.getUnitPrice(),
                purchaseLine.getPriceLine()
        );
    }

    private PurchaseResponse toResponse(Purchase purchase) {
        List<PurchaseLineResponse> lines = purchase.getPurchaseLines().stream()
                .map(this::toLineResponse)
                .toList();

        return new PurchaseResponse(
                purchase.getId(),
                purchase.getPurchaseDate(),
                purchase.getStatus(),
                lines,
                purchase.getTotalPrice()
        );
    }

}
