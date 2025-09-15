package com.genfare.cloud.service;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.genfare.cloud.exception.TransactionException;
import com.genfare.cloud.model.Iso8583Response;
import com.genfare.cloud.util.MessageDecoder;
import com.genfare.cloud.util.MessageEncoder;
import com.solab.iso8583.IsoMessage;

/**
 * Service responsible for transmitting ISO 8583 messages to Worldpay payment
 * processor.
 * 
 * <p>
 * This service handles the encoding, transmission, and response processing of
 * ISO 8583 authorization messages. It supports both ASCII and EBCDIC message
 * prefixes and includes retry logic for failed transmission attempts.
 * </p>
 * 
 * <p>
 * The service encodes ISO messages with protocol-specific prefixes (MA. for
 * ASCII or ME. for EBCDIC) and transmits them as Base64-encoded HTTP requests
 * to Worldpay's certification environment.
 * </p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@Service
public class Iso8583MessageService {
	private static final Logger logger = LoggerFactory.getLogger(Iso8583MessageService.class);

	@Value("${worldpay.transaction.url}")
	private String transactionUrl;

	@Value("${worldpay.host}")
	private String worldpayHost;

	@Value("${worldpay.auth.auth-id}")
	private String authId;

	@Value("${worldpay.transaction.isUseASCIIPrefix}")
	private boolean isUseASCIIPrefix;

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private MessageEncoder messageEncoder;

	@Autowired
	private MessageDecoder messageDecoder;
	
	@Autowired
	private TransactionStorageService storageService;
	
	@Autowired
	private ReversalService reversalService;

	/**
	 * Sends an ISO 8583 authorization request to Worldpay payment processor.
	 * 
	 * <p>
	 * This method encodes the ISO message with appropriate protocol prefix, sets
	 * required HTTP headers, and transmits the request to Worldpay. The method
	 * includes automatic retry logic for failed attempts.
	 * </p>
	 * 
	 * @param message the ISO 8583 message to be transmitted
	 * @return the response body from Worldpay as a String
	 * @throws Exception if message encoding fails or transmission errors occur
	 * @throws TransactionException if Worldpay returns a non-successful HTTP status
	 */
	public Iso8583Response transmitMessage(IsoMessage message) throws Exception {
		String encodedMessage = messageEncoder.encodeIsoMessageForTransmission(message, isUseASCIIPrefix);
		String correlationId = storageService.saveRequest(message, encodedMessage);
		boolean isReversalMessage = message.getType() == 0x0420;
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.set("Authorization", authId);
		headers.set("Host", worldpayHost);
		headers.setContentLength(encodedMessage.length());

		logger.info("Sending request to Worldpay at {} : {}", LocalDateTime.now(ZoneId.of("America/New_York")), encodedMessage);

		try {
			HttpEntity<String> request = new HttpEntity<>(encodedMessage, headers);
			ResponseEntity<String> response = restTemplate.exchange(transactionUrl, HttpMethod.POST, request, String.class);
			
			if (response.getStatusCode().is2xxSuccessful()) {
				logger.info("Received successful response from Worldpay at {} :  {}", LocalDateTime.now(ZoneId.of("America/New_York")), response.getBody());
				
				Iso8583Response parsedResponse = messageDecoder.parseResponse(response.getBody());
				storageService.saveResponse(correlationId, parsedResponse, response.getBody());
				
				return parsedResponse;
			} else {
				if (!isReversalMessage) {
					logger.info("Initiating reversal for the failed transaction with correlationId : {}", correlationId);
					reversalService.processReversal(correlationId);
				}
				throw new TransactionException("Failed to get response from Worldpay: " + response.getStatusCode());
			}
		} catch (Exception e) {
			logger.error("Error occurred while sending request to Worldpay : {}", e.getMessage());
			if (!isReversalMessage) {
				logger.info("Initiating reversal for the failed transaction with correlationId : {}", correlationId);
				reversalService.processReversal(correlationId);
			}
			throw e;
		}
	}
	


}
