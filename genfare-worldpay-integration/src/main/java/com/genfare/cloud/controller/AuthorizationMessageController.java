package com.genfare.cloud.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.genfare.cloud.message.builder.IsoMessageBuilder;
import com.genfare.cloud.model.AuthTransactionRequest;
import com.genfare.cloud.model.Iso8583Response;
import com.genfare.cloud.service.Iso8583MessageService;
import com.solab.iso8583.IsoMessage;

import jakarta.validation.Valid;

/**
 * REST controller for handling payment authorization requests via ISO 8583
 * messaging.
 * 
 * <p>
 * This controller provides RESTful endpoints for processing payment
 * requests by converting them to ISO 8583 messages and
 * transmitting them to Worldpay's payment processor. It serves as the primary
 * entry point for payment transactions in the Genfare-Worldpay integration.
 * </p>
 * 
 * <p>
 * The controller handles the complete payment authorization flow:
 * </p>
 * <ol>
 * <li>Receives and validates REST API requests</li>
 * <li>Converts requests to ISO 8583 message format</li>
 * <li>Transmits messages to Worldpay</li>
 * <li>Returns authorization responses</li>
 * </ol>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@RestController
@RequestMapping("/api/iso")
public class AuthorizationMessageController {

	private static final Logger logger = LoggerFactory.getLogger(AuthorizationMessageController.class);
	/** Message Type Indicator for authorization requests (0x0100) */
	private static final int AUTHORIZATION_REQUEST_MTI  = 0x0100;

	/** Message Type Indicator for Financial Transaction Request (0x0200) */
	private static final int FINANCIAL_REQUEST_MTI  = 0x0200;

	@Autowired
	private Iso8583MessageService iso8583MessageService;

	@Autowired
	private IsoMessageBuilder isoMessageBuilder;

	/**
	 * Processes payment authorization requests by creating and transmitting ISO
	 * 8583 messages.
	 * 
	 * <p>
	 * This endpoint accepts payment authorization requests in JSON format,
	 * validates the request data, converts it to an ISO 8583 message, and transmits
	 * it to Worldpay for processing. The method returns the authorization response
	 * from Worldpay.
	 * </p>
	 * 
	 * <p>
	 * <strong>Request Processing Flow:</strong>
	 * </p>
	 * <ol>
	 * <li>Validates incoming request using Bean Validation</li>
	 * <li>Builds ISO 8583 authorization message from request data</li>
	 * <li>Logs message details for debugging and audit purposes</li>
	 * <li>Transmits message to Worldpay via ISO 8583 service</li>
	 * <li>Returns Worldpay's authorization response</li>
	 * </ol>
	 * 
	 * <p>
	 * <strong>Example Request:</strong>
	 * </p>
	 * 
	 * <pre>
	 * POST /api/iso/send-authorization
	 * Content-Type: application/json
	 * 
	 * {
	 *   "amount": "1000",
	 *   "pan": "4111111111111111",
	 *   "processingCode": "000000",
	 *   "merchantId": "123456789",
	 *   "terminalId": "12345678"
	 *   "currencyCode": "840"
	 * }
	 * </pre>
	 * 
	 * @param request the payment authorization request containing transaction
	 *                details
	 * @return ResponseEntity containing Worldpay's authorization response
	 * @throws Exception if message creation or transmission fails
	 * @see AuthTransactionRequest
	 * @see IsoMessage
	 */
	@PostMapping(value = "/send-authorization-transaction", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Iso8583Response> sendAuthorizationTransaction(
			@Valid @RequestBody AuthTransactionRequest request) throws Exception {
		logger.info("Creating ISO 8583 Authorization message...");
		IsoMessage isoAuthorizationMessage = isoMessageBuilder.buildIso8583Message(request, AUTHORIZATION_REQUEST_MTI);

		return ResponseEntity.ok(iso8583MessageService.transmitMessage(isoAuthorizationMessage));
	}

	@PostMapping(value = "/send-financial-transaction", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Iso8583Response> sendFinancialTransaction(@Valid @RequestBody AuthTransactionRequest request)
			throws Exception {
		logger.info("Creating ISO 8583 Financial message...");
		IsoMessage isoFinancialMessage = isoMessageBuilder.buildIso8583Message(request, FINANCIAL_REQUEST_MTI);

		return ResponseEntity.ok(iso8583MessageService.transmitMessage(isoFinancialMessage));
	}
}
