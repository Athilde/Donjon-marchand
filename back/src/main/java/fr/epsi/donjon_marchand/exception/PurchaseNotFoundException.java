package fr.epsi.donjon_marchand.exception;

public class PurchaseNotFoundException extends RuntimeException{

    public PurchaseNotFoundException(Long purchaseId) {
        super("La commande " + purchaseId + " n'existe pas.");
    }
}
