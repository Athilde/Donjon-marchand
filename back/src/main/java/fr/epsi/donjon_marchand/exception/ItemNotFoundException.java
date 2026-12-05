package fr.epsi.donjon_marchand.exception;

public class ItemNotFoundException extends RuntimeException {

    public ItemNotFoundException(Long itemId) {
        super("L'objet " + itemId + " est introuvable.");
    }
}
