package fr.epsi.donjon_marchand.entity;

import jakarta.persistence.*;
import org.jspecify.annotations.NonNull;

import java.math.BigDecimal;

@Entity
public class PurchaseLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "purchase_id", nullable = false)
    private Purchase purchase;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    private int quantity;

    protected PurchaseLine() {}

    protected PurchaseLine(Purchase purchase, @NonNull Item item, int quantity) {
        this.purchase = purchase;
        this.item = item;
        this.unitPrice = item.getPrice();
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public Item getItem() {
        return item;
    }

    public Purchase getPurchase() {
        return purchase;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPriceLine() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
