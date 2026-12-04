package fr.epsi.donjon_marchand.exception;

public class InsufficientQuantityPurchasedException extends RuntimeException {
    public InsufficientQuantityPurchasedException(String message) {
        super(message);
    }
}
