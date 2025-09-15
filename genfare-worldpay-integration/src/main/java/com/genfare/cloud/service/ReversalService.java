package com.genfare.cloud.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.genfare.cloud.entity.Transaction;
import com.genfare.cloud.exception.TransactionException;
import com.genfare.cloud.message.builder.ReversalMessageBuilder;
import com.genfare.cloud.model.Iso8583Response;
import com.genfare.cloud.repository.TransactionRepository;
import com.solab.iso8583.IsoMessage;

import lombok.extern.slf4j.Slf4j;

/**
 * Service responsible for processing ISO 8583 reversal transactions.
 * 
 * <p>This service handles the creation and transmission of reversal messages (MTI 0420)
 * to Worldpay when original authorization requests fail due to timeout or network
 * failures. Reversals are only sent when no response is received from Worldpay to
 * prevent lingering holds on customer accounts.</p>
 * 
 * <p><strong>Reversal Scenarios:</strong></p>
 * <ul>
 *   <li>No response from Worldpay (timeout)</li>
 *   <li>Network failure during transmission</li>
 *   <li>HTTP errors preventing response receipt</li>
 * </ul>
 * 
 * <p><strong>Non-Reversal Scenarios:</strong></p>
 * <ul>
 *   <li>Declined transactions (response received)</li>
 *   <li>Approved transactions</li>
 *   <li>Any response code received from Worldpay</li>
 * </ul>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 * @see ReversalMessageBuilder
 * @see Iso8583MessageService
 */
@Service
@Slf4j
public class ReversalService {

	/** Reversal reason code for timeout scenarios */
	private static final String TIMEOUT_REVERSAL_REASON = "02";
	
	/** Message type identifier for request transactions */
	private static final String MESSAGE_TYPE_REQUEST = "REQUEST";
	
	/** Message type identifier for response transactions */
	private static final String MESSAGE_TYPE_RESPONSE = "RESPONSE";
	
	/** MTI for reversal response messages */
	private static final String REVERSAL_RESPONSE_MTI = "0430";
	
	/** Response code indicating successful reversal */
	private static final String SUCCESS_RESPONSE_CODE = "00";

	@Autowired
	private TransactionRepository transactionRepository;

	@Autowired
	private ReversalMessageBuilder reversalMessageBuilder;

	@Autowired
	@Lazy
	private Iso8583MessageService messageService;

	@Autowired
	private TransactionStorageService storageService;

	/**
	 * Processes a reversal transaction for a failed authorization request.
	 * 
	 * <p>This method checks if a reversal is required by verifying that no response
	 * was received from Worldpay for the original transaction. If a response exists,
	 * the reversal is skipped. Otherwise, a reversal message (MTI 0420) is constructed
	 * and transmitted to Worldpay.</p>
	 * 
	 * <p><strong>Processing Steps:</strong></p>
	 * <ol>
	 *   <li>Retrieve all transactions for the correlation ID</li>
	 *   <li>Check if any response transaction exists</li>
	 *   <li>Skip reversal if response found</li>
	 *   <li>Build and transmit reversal message if no response</li>
	 *   <li>Update transaction status based on reversal result</li>
	 * </ol>
	 * 
	 * @param correlationId the unique identifier linking request and response transactions
	 * @throws TransactionException if reversal processing fails or original transaction not found
	 */
	public void processReversal(String correlationId) {
		try {
			List<Transaction> transactions = transactionRepository.findByCorrelationIdOrderByCreatedAt(correlationId);

			if (transactions.isEmpty()) {
				log.warn("No transactions found for correlation ID: {}", correlationId);
				return;
			}

			// Check if there's already a response
			boolean hasResponse = transactions.stream().anyMatch(t -> MESSAGE_TYPE_RESPONSE.equals(t.getMessageType()));

			if (hasResponse) {
				log.info("Reversal not required for correlation ID: {} - received response from Worldpay",
						correlationId);
				return;
			}

			// Get the original request transaction
			Transaction originalTxn = transactions.stream().filter(t -> MESSAGE_TYPE_REQUEST.equals(t.getMessageType()))
					.findFirst().orElseThrow(() -> new TransactionException("Original request transaction not found"));

			IsoMessage reversalMessage = reversalMessageBuilder.buildReversalMessage(originalTxn,
					TIMEOUT_REVERSAL_REASON);

			Iso8583Response response = messageService.transmitMessage(reversalMessage);

			if (REVERSAL_RESPONSE_MTI.equals(response.getMti()) && SUCCESS_RESPONSE_CODE.equals(response.getDe039())) {
				storageService.updateStatusForReversal(correlationId, originalTxn.getMti());
				log.info("Reversal successful for correlation ID: {}", correlationId);
			} else {
				throw new TransactionException("Reversal failed with response code: " + response.getDe039());
			}
		} catch (Exception e) {
			log.error("Reversal failed for correlation ID: {}", correlationId, e);
			throw new TransactionException("Reversal processing failed", e);
		}
	}
}
