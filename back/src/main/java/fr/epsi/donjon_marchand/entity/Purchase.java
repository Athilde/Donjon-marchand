package fr.epsi.donjon_marchand.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime purchaseDate;

    @Enumerated(EnumType.STRING)
    private PurchaseStatus status = PurchaseStatus.PENDING;

    public Purchase() {}

    public Long getId() {return id;}

    public LocalDateTime getPurchaseDate() {return purchaseDate;}

    public PurchaseStatus getStatus() {return status;}

    public void setStatus(PurchaseStatus status) {this.status = status;}

}
