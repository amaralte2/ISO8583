package com.genfare.cloud.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import com.genfare.cloud.model.AuthTransactionRequest;
import com.genfare.cloud.model.ValidationError;

/**
 * Utility class for validating ISO 8583 authorization transaction requests.
 * 
 * <p>This utility performs comprehensive validation of payment authorization requests
 * before they are converted to ISO 8583 messages. It validates data structure, content
 * format, semantic rules, and currency codes to ensure compliance with ISO 8583
 * standards and Worldpay requirements.</p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
public class Iso8583ValidationUtil {
    
    /** Set of valid ISO 4217 currency codes supported by the system */
	private static final Set<Long> VALID_CURRENCIES = Set.of(
		    840L, 978L, 826L, 392L, 124L, 036L, 756L, 554L, 208L, 702L, 356L
		);

    
    /** Set of valid ISO 8583 processing codes for different transaction types */
    private static final Set<String> VALID_PROCESSING_CODES = Set.of(
        "000000", "010000", "200000", "300000", "310000", "400000", "003000"
    );
    
    /** Pattern for validating Primary Account Number (PAN) format */
    private static final Pattern PAN_PATTERN = Pattern.compile("^[0-9]{13,19}$");
    
    /** Pattern for validating terminal ID format */
    private static final Pattern TERMINAL_ID_PATTERN = Pattern.compile("^[A-Z0-9]{1,15}$");
    
    /** Pattern for validating merchant ID format */
    private static final Pattern MERCHANT_ID_PATTERN = Pattern.compile("^[A-Z0-9]{1,15}$");

    private Iso8583ValidationUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Validates an authorization transaction request against ISO 8583 standards.
     * 
     * @param request the authorization transaction request to validate
     * @return list of validation errors, empty if validation passes
     */
    public static List<ValidationError> validateRequest(AuthTransactionRequest request) {
        List<ValidationError> errors = new ArrayList<>();
        
        validateStructure(request, errors);
        validateContent(request, errors);
        validateSemantic(request, errors);
        validateCurrency(request, errors);
        
        return errors;
    }

    private static void validateStructure(AuthTransactionRequest request, List<ValidationError> errors) {
        if (request.getPan() == null || request.getPan().trim().isEmpty()) {
            errors.add(new ValidationError("pan", "PAN is required", "STRUCTURE"));
        }
        
        if (request.getProcessingCode() == null || request.getProcessingCode().trim().isEmpty()) {
            errors.add(new ValidationError("processingCode", "Processing code is required", "STRUCTURE"));
        }
        
        if (request.getAmount() == null) {
            errors.add(new ValidationError("amount", "Amount is required", "STRUCTURE"));
        }
        
        if (request.getTerminalId() == null || request.getTerminalId().trim().isEmpty()) {
            errors.add(new ValidationError("terminalId", "Terminal ID is required", "STRUCTURE"));
        }
        
    }

    private static void validateContent(AuthTransactionRequest request, List<ValidationError> errors) {
        if (request.getPan() != null && !PAN_PATTERN.matcher(request.getPan()).matches()) {
            errors.add(new ValidationError("pan", "PAN must be 13-19 digits", "CONTENT"));
        }
        
        if (request.getProcessingCode() != null && request.getProcessingCode().length() != 6) {
            errors.add(new ValidationError("processingCode", "Processing code must be 6 digits", "CONTENT"));
        }
        
        if (request.getAmount() != null) {
            try {
                long amount = request.getAmount().longValue();
                if (amount < 0 || amount > 999999999999L) {
                    errors.add(new ValidationError("amount", "Amount must be between 0 and 999999999999", "CONTENT"));
                }
            } catch (NumberFormatException e) {
                errors.add(new ValidationError("amount", "Amount must be a valid number", "CONTENT"));
            }
        }
        
        if (request.getTerminalId() != null && !TERMINAL_ID_PATTERN.matcher(request.getTerminalId()).matches()) {
            errors.add(new ValidationError("terminalId", "Terminal ID must be 1-8 alphanumeric characters", "CONTENT"));
        }
    }

    private static void validateSemantic(AuthTransactionRequest request, List<ValidationError> errors) {
        if (request.getProcessingCode() != null && !VALID_PROCESSING_CODES.contains(request.getProcessingCode())) {
            errors.add(new ValidationError("processingCode", "Invalid processing code for transaction type", "SEMANTIC"));
        }
        
        if (request.getAmount() != null && request.getProcessingCode() != null) {
        	long amount = request.getAmount().longValue();
            if (amount > 50000000) {
                errors.add(new ValidationError("amount", "Balance inquiry amount limit exceeded", "SEMANTIC"));
            }
        }
    }

    private static void validateCurrency(AuthTransactionRequest request, List<ValidationError> errors) {
        Long currencyCode = request.getCurrencyCode() != null ? request.getCurrencyCode() : 840;
        
        if (!VALID_CURRENCIES.contains(currencyCode)) {
            errors.add(new ValidationError("currencyCode", "Invalid or unsupported currency code", "CURRENCY"));
        }
    }
}