package fr.epsi.donjon_marchand.exception;

public class ItemNotAvalaibleException extends RuntimeException{

    public ItemNotAvalaibleException(String itemName) {
        super("L'objet <<" +  itemName + ">> n'est pas disponible.");
    }
}
