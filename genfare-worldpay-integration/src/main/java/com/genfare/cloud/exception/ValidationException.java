package com.genfare.cloud.exception;

import java.util.List;

import com.genfare.cloud.model.ValidationError;

/**
 * Exception thrown when request validation fails during payment processing.
 * 
 * <p>This exception is thrown by validation services when one or more validation
 * rules fail during request processing. It carries detailed information about
 * all validation failures to provide comprehensive error feedback to clients.</p>
 * 
 * <p>The exception is typically caught by the global exception handler and
 * converted to an HTTP 400 Bad Request response with structured error details.</p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 * @see ValidationError
 * @see com.genfare.cloud.exception.GlobalExceptionHandler
 */
public class ValidationException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	
	/** List of detailed validation errors */
	private final List<ValidationError> errors;

	/**
	 * Constructs a new validation exception with the specified validation errors.
	 * 
	 * @param errors list of validation errors that occurred during processing
	 */
	public ValidationException(List<ValidationError> errors) {
		super("Validation failed with " + errors.size() + " errors");
		this.errors = errors;
	}

	/**
	 * Returns the list of validation errors associated with this exception.
	 * 
	 * @return list of validation errors
	 */
	public List<ValidationError> getErrors() {
		return errors;
	}
}