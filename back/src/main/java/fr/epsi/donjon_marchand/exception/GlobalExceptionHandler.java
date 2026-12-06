package fr.epsi.donjon_marchand.exception;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import fr.epsi.donjon_marchand.dto.ApiErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiErrorResponse> handle(Exception exception) {
		HttpStatusCode status = HttpStatus.INTERNAL_SERVER_ERROR;
		String message = "Une erreur interne est survenue.";

		if (exception instanceof MethodArgumentNotValidException validation) {
			status = HttpStatus.BAD_REQUEST;
			message = validation.getBindingResult().getFieldErrors().stream()
					.map(error -> error.getField() + " : " + error.getDefaultMessage())
					.collect(Collectors.joining("; "));
		} else if (exception instanceof HttpMessageNotReadableException) {
			status = HttpStatus.BAD_REQUEST;
			message = "Le corps de la requête JSON est invalide.";
		} else if (exception instanceof ResponseStatusException responseStatus) {
			status = responseStatus.getStatusCode();
			message = responseStatus.getReason() == null ? message : responseStatus.getReason();
		} else if (exception instanceof ItemNotFoundException
				|| exception instanceof PurchaseNotFoundException) {
			status = HttpStatus.NOT_FOUND;
			message = exception.getMessage();
		} else if (exception instanceof InsufficientQuantityPurchasedException) {
			status = HttpStatus.BAD_REQUEST;
			message = exception.getMessage();
		} else if (exception instanceof ItemHasPurchaseHistoryException
				|| exception instanceof ItemNotAvalaibleException
				|| exception instanceof InsufficientStockException) {
			status = HttpStatus.CONFLICT;
			message = exception.getMessage();
		} else {
			logger.error("Unexpected API error", exception);
		}

		return ResponseEntity.status(status).body(new ApiErrorResponse(message));
	}
}
