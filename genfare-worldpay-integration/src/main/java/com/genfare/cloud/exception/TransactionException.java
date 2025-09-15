package com.genfare.cloud.exception;

/**
 * Exception thrown when payment transaction processing fails.
 * 
 * <p>This exception is thrown when errors occur during payment transaction
 * processing, typically when communicating with external payment processors
 * like Worldpay. It indicates issues with transaction transmission, response
 * processing, or payment gateway communication failures.</p>
 * 
 * <p>Common scenarios that trigger this exception:</p>
 * <ul>
 *   <li>HTTP communication failures with payment processor</li>
 *   <li>Non-successful response codes from Worldpay</li>
 *   <li>Network timeouts during transaction processing</li>
 *   <li>Authentication failures with payment gateway</li>
 * </ul>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
public class TransactionException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new transaction exception with the specified detail message.
     * 
     * @param message the detail message explaining the transaction failure
     */
	public TransactionException(String message) {
        super(message);
    }

    /**
     * Constructs a new transaction exception with the specified detail message and cause.
     * 
     * @param message the detail message explaining the transaction failure
     * @param cause the underlying cause of this exception
     */
    public TransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}