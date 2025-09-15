package com.genfare.cloud.message.builder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.genfare.cloud.entity.Transaction;
import com.genfare.cloud.exception.IsoMessageException;
import com.genfare.cloud.util.MessageDecoder;
import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.IsoType;
import com.solab.iso8583.IsoValue;
import com.solab.iso8583.MessageFactory;

@Component
public class ReversalMessageBuilder {

	private static final Logger logger = LoggerFactory.getLogger(ReversalMessageBuilder.class);

	@Autowired
	private MessageFactory<IsoMessage> messageFactory;

	@Autowired
	private MessageDecoder messageDecoder;

	public IsoMessage buildReversalMessage(Transaction originalTransaction, String reasonCode) {
		try {
			IsoMessage originalMessage = messageDecoder.decodeIsoMessage(originalTransaction.getRawMessage());
			IsoMessage reversalMessage = messageFactory.newMessage(0x0420);

			copyOriginalFields(originalMessage, reversalMessage);

			String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
			reversalMessage.setValue(7, Long.parseLong(timestamp), IsoType.NUMERIC, 10);

			String newStan = String.format("%06d", new Random().nextInt(999999));
			reversalMessage.setValue(11, Long.parseLong(newStan), IsoType.NUMERIC, 6);
			
			// Set Response Code to "00" Timeout Reversal 
			reversalMessage.setValue(39, "00", IsoType.ALPHA, 2);

			reversalMessage.setValue(63, reasonCode, IsoType.ALPHA, 2);

			buildDE90(originalMessage, reversalMessage, originalTransaction);

			logger.info("Reversal message built for correlation ID: {}, Reversal Message : {}", originalTransaction.getCorrelationId(),reversalMessage.debugString());
			logAllDataElements(reversalMessage);
			return reversalMessage;
		} catch (Exception e) {
			throw new IsoMessageException("Failed to create reversal message", e);
		}
	}

	private void copyOriginalFields(IsoMessage original, IsoMessage reversal) {
		for (int i = 2; i <= 128; i++) {
			if (original.hasField(i)) {
				IsoValue<?> field = original.getField(i);
				reversal.setValue(i, field.getValue(), field.getType(), field.getLength());
			}
		}
	}

	private void buildDE90(IsoMessage originalMessage, IsoMessage reversalMessage, Transaction originalTransaction) {
		// DE90: Original Data Elements (42 bytes)
		// 90.1: Original MTI (4 bytes)
		// 90.2: Original STAN (6 bytes)
		// 90.3: Original transmission date/time (10 bytes)
		// 90.4: Original acquiring institution ID (11 bytes)
		// 90.5: Original forwarding institution ID (11 bytes - zeros)

		String originalMti = originalTransaction.getMti();
		String originalStan = String.format("%06d", Long.parseLong(originalTransaction.getStan()));
		String originalDateTime = originalMessage.getField(7).toString();
		
		//Trim lenght part from Original Acquirer
		String dbAcquire = originalMessage.getField(32).toString().substring(2);
		String originalAcquirer = String.format("%11s", dbAcquire).replace(' ', '0');
		
		String forwardingInst = "00000000000";

		String de90Value = originalMti + originalStan + originalDateTime + originalAcquirer + forwardingInst;
		reversalMessage.setValue(90, de90Value, IsoType.NUMERIC, 42);
	}
	
	public void logAllDataElements(IsoMessage isoMessage) {
		logger.info("=== ISO 8583 Message Data Elements ===");
		logger.info("MTI: {}", String.format("%04X", isoMessage.getType()));

		for (int i = 2; i <= 128; i++) {
			if (isoMessage.hasField(i)) {
				Object fieldValue = isoMessage.getField(i);
				logger.info("DE {}: {}", String.format("%03d", i), fieldValue != null ? fieldValue.toString() : "null");
			}
		}
		logger.info("=== End of Data Elements ===");
	}
}