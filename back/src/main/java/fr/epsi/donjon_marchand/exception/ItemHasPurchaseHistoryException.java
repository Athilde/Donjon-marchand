package fr.epsi.donjon_marchand.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ItemHasPurchaseHistoryException extends RuntimeException {
    public ItemHasPurchaseHistoryException() {
        super("Item has purchase history; set it unavailable instead of deleting it.");
    }
}
