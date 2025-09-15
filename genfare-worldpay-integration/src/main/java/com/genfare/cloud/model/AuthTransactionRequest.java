package com.genfare.cloud.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data transfer object representing a payment authorization transaction request.
 * 
 * <p>This class encapsulates all the necessary information required to process
 * a payment authorization request through the ISO 8583 messaging system. It includes
 * validation constraints to ensure data integrity before message construction.</p>
 * 
 * <p><strong>Required Fields:</strong></p>
 * <ul>
 *   <li>PAN (Primary Account Number) - Card number</li>
 *   <li>Processing Code - Transaction type identifier</li>
 *   <li>Amount - Transaction amount in major currency units</li>
 *   <li>Terminal ID - Point of sale terminal identifier</li>
 *   <li>Merchant ID - Merchant identification code</li>
 * </ul>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@Data
public class AuthTransactionRequest {

	/** Primary Account Number (PAN) - maps to ISO 8583 Data Element 2 */
	@NotBlank
	private String pan;

	/** Processing Code indicating transaction type - maps to ISO 8583 Data Element 3 */
	@NotNull
	private String processingCode;

	/** Transaction amount in major currency units - maps to ISO 8583 Data Element 4 */
	@NotNull
    @DecimalMin(value = "0.00", message = "Amount must be non-negative")
    private BigDecimal amount;
	
	/** Expiry Date - maps to ISO 8583 Data Element 14 */
	private String expiryDate;

	/** Merchant Type - maps to ISO 8583 Data Element 18 */
	private String merchantType;
	
	/** POS Entry Mode - maps to ISO 8583 Data Element 22 */
	private String posEntryMode;
	
	/** Acquiring Institution ID - maps to ISO 8583 Data Element 32 */
	private String acquiringInstitutionId;

	/** Terminal identification code - maps to ISO 8583 Data Element 41 */
	@NotBlank
	private String terminalId;

	/** Card Acceptor ID - maps to ISO 8583 Data Element 42 */
	private String cardAcceptorId;

	/** Card Acceptor Name/Location - maps to ISO 8583 Data Element 43 */
	private String cardAcceptorNameLocation;
	
	/** ISO 4217 currency code (defaults to 840 for USD) - maps to ISO 8583 Data Element 49 */
	private Long currencyCode;

}
