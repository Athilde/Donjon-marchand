package fr.epsi.donjon_marchand.entity;

public enum PurchaseStatus {
    PENDING,     // en attente, état initial
    READY,       // prête, préparée par le marchand
    DELIVERED,   // livrée
    CANCELLED    // annulée
}
