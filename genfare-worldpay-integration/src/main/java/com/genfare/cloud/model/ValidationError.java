package com.genfare.cloud.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Data transfer object representing a validation error for API responses.
 * 
 * <p>This class encapsulates detailed information about validation failures
 * that occur during request processing. It provides structured error information
 * to clients for proper error handling and user feedback.</p>
 * 
 * <p><strong>Error Types:</strong></p>
 * <ul>
 *   <li>STRUCTURE - Missing or null required fields</li>
 *   <li>CONTENT - Invalid field format or content</li>
 *   <li>SEMANTIC - Business rule violations</li>
 *   <li>CURRENCY - Invalid currency codes</li>
 * </ul>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@Data
@AllArgsConstructor
public class ValidationError {
	
	/** The field name that failed validation */
	private String field;
	
	/** Human-readable error message describing the validation failure */
	private String message;
	
	/** Category of validation error (STRUCTURE, CONTENT, SEMANTIC, CURRENCY) */
	private String type;

}
