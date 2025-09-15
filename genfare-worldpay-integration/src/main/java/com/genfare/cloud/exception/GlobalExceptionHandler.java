package com.genfare.cloud.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler for the Genfare Worldpay Integration application.
 * 
 * <p>This class provides centralized exception handling for all REST controllers
 * in the application. It intercepts exceptions thrown by controller methods and
 * converts them into appropriate HTTP responses with structured error information.</p>
 * 
 * <p>The handler ensures consistent error response format across all API endpoints
 * and provides meaningful error messages to clients for debugging and error handling.</p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Handles validation exceptions thrown during request processing.
	 * 
	 * <p>This method intercepts {@link ValidationException} instances thrown by
	 * validation services and converts them into HTTP 400 Bad Request responses
	 * with detailed validation error information.</p>
	 * 
	 * <p><strong>Response Format:</strong></p>
	 * <pre>
	 * {
	 *   "error": "Validation failed",
	 *   "errors": [
	 *     {
	 *       "field": "pan",
	 *       "message": "PAN is required",
	 *       "type": "STRUCTURE"
	 *     }
	 *   ]
	 * }
	 * </pre>
	 * 
	 * @param ex the validation exception containing detailed error information
	 * @return ResponseEntity with HTTP 400 status and structured error response
	 */
	@ExceptionHandler(ValidationException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(ValidationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", "Validation failed");
        response.put("errors", ex.getErrors());
        return ResponseEntity.badRequest().body(response);
    }

	/**
	 * Handles transaction exceptions thrown during payment processing.
	 * 
	 * <p>This method intercepts {@link TransactionException} instances thrown when
	 * payment transaction processing fails and converts them into HTTP 502 Bad Gateway
	 * responses indicating issues with the external payment processor.</p>
	 * 
	 * <p><strong>Response Format:</strong></p>
	 * <pre>
	 * {
	 *   "error": "Transaction failed",
	 *   "message": "Payment processing failed"
	 * }
	 * </pre>
	 * 
	 * @param ex the transaction exception containing error details
	 * @return ResponseEntity with HTTP 502 status and error response
	 */
	@ExceptionHandler(TransactionException.class)
	public ResponseEntity<Map<String, Object>> handleTransactionException(TransactionException ex) {
		Map<String, Object> response = new HashMap<>();
		response.put("error", "Transaction failed");
		response.put("message", ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
	}
	
	/**
	 * Handles ISO message construction exceptions.
	 * 
	 * @param ex the ISO message exception containing error details
	 * @return ResponseEntity with HTTP 500 status and error response
	 */
	@ExceptionHandler(IsoMessageException.class)
	public ResponseEntity<Map<String, Object>> handleIsoMessageException(IsoMessageException ex) {
	    Map<String, Object> response = new HashMap<>();
	    response.put("error", "ISO message construction failed");
	    response.put("message", ex.getMessage());
	    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	}
}
