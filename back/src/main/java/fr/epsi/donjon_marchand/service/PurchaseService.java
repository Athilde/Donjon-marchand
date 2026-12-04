package fr.epsi.donjon_marchand.service;

import fr.epsi.donjon_marchand.dto.CreatePurchaseRequest;
import fr.epsi.donjon_marchand.dto.PurchaseLineRequest;
import fr.epsi.donjon_marchand.entity.Item;
import fr.epsi.donjon_marchand.entity.Purchase;
import fr.epsi.donjon_marchand.exception.InsufficientStockException;
import fr.epsi.donjon_marchand.exception.ItemNotAvalaibleException;
import fr.epsi.donjon_marchand.exception.ItemNotFoundException;
import fr.epsi.donjon_marchand.exception.PurchaseNotFoundException;
import fr.epsi.donjon_marchand.repository.ItemRepository;
import fr.epsi.donjon_marchand.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final ItemRepository itemRepository;

    public PurchaseService(PurchaseRepository purchaseRepository, ItemRepository itemRepository) {
        this.purchaseRepository = purchaseRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public Purchase createPurchase(CreatePurchaseRequest request) {
        Purchase purchase = new Purchase();

        for(PurchaseLineRequest purchaseLine : request.purchaseLines()) {
            Item item = itemRepository.findById(purchaseLine.itemId())
                    .orElseThrow(() -> new ItemNotFoundException(purchaseLine.itemId()));

            if(!item.isAvailable()) {
                throw new ItemNotAvalaibleException(item.getName());
            }

            if(item.getStock() < purchaseLine.quantity()) {
                throw new InsufficientStockException(item.getName(), purchaseLine.quantity(), item.getStock());
            }

            item.setStock(item.getStock() - purchaseLine.quantity());
            purchase.addPurchaseLine(item, purchaseLine.quantity());
        }

        return purchaseRepository.save(purchase);
    }

    @Transactional(readOnly = true)
    public List<Purchase> listPurchases() {
        return purchaseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Purchase getPurchase(Long id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new PurchaseNotFoundException(id));
    }
}
