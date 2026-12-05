package fr.epsi.donjon_marchand.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime purchaseDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseStatus status = PurchaseStatus.PENDING;

    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseLine> purchaseLines = new ArrayList<>();

    public Purchase() {}

    public Long getId() {return id;}

    public LocalDateTime getPurchaseDate() {return purchaseDate;}

    public PurchaseStatus getStatus() {return status;}

    public void setStatus(PurchaseStatus status) {this.status = status;}

    public List<PurchaseLine> getPurchaseLines() {
        return Collections.unmodifiableList(purchaseLines);
    }

    public void addPurchaseLine(Item item, int quantity) {
        PurchaseLine purchaseLine = new PurchaseLine(this, item, quantity);
        this.purchaseLines.add(purchaseLine);
    }

    public BigDecimal getTotalPrice(){
        BigDecimal totalPrice = BigDecimal.ZERO;
        for(PurchaseLine purchaseLine : purchaseLines) {
            totalPrice = totalPrice.add(purchaseLine.getPriceLine());
        }
        return totalPrice;
    }
}
