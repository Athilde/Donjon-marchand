package fr.epsi.donjon_marchand.exception;

public class InsufficientStockException extends RuntimeException{
    public InsufficientStockException(String itemName, int requested, int available) {
        super("Le stock pour l'objet <<" + itemName + ">> est insuffisant : " + requested
                + " demandé(s), " + available + " disponible(s).");
    }
}
