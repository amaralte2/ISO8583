package com.genfare.cloud.message.builder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.genfare.cloud.enums.CardNetwork;
import com.genfare.cloud.exception.IsoMessageException;
import com.genfare.cloud.exception.ValidationException;
import com.genfare.cloud.model.AuthTransactionRequest;
import com.genfare.cloud.model.ValidationError;
import com.genfare.cloud.service.AccumulatedFareService;
import com.genfare.cloud.util.Iso8583ValidationUtil;
import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.IsoType;
import com.solab.iso8583.MessageFactory;
import com.solab.iso8583.util.Bcd;

/**
 * Builder component for constructing ISO 8583 messages for Worldpay payment
 * processing.
 * 
 * <p>
 * This component converts payment requests into properly formatted ISO 8583
 * messages that comply with Worldpay's certification environment requirements.
 * It handles the mapping of business data to ISO 8583 data elements and ensures
 * message integrity through validation.
 * </p>
 * 
 * <p>
 * The builder supports standard ISO 8583 data elements including transaction
 * amounts, card data, merchant information, and point-of-service details for
 * payment authorization processing.
 * </p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@Component
public class IsoMessageBuilder {

	private static final String NORMAL_AUTH_POS_CODE = "02";

	private static final String ZERO_DOLLAR_AVS_AUTH_POS_CODE = "51";

	private static final Logger logger = LoggerFactory.getLogger(IsoMessageBuilder.class);

	@Autowired
	private MessageFactory<IsoMessage> messageFactory;

	@Autowired
	private DE62DataBuilder de62Builder;

	@Autowired
	private AccumulatedFareService accumulatedFareService;

	/**
	 * Builds a complete ISO 8583 message from a payment request.
	 * 
	 * <p>
	 * This method validates the request, creates an ISO 8583 message with MTI
	 * 0x0100, and populates all required data elements for Worldpay authorization
	 * processing.
	 * </p>
	 * 
	 * @param request the payment authorization request containing transaction
	 *                details
	 * @param mtiType
	 * @return fully constructed ISO 8583 authorization message
	 * @throws ValidationException if request validation fails
	 * @throws IsoMessageException if message construction fails
	 */
	public IsoMessage buildIso8583Message(AuthTransactionRequest request, int mtiType) {
		List<ValidationError> errors = Iso8583ValidationUtil.validateRequest(request);
		if (!errors.isEmpty()) {
			throw new ValidationException(errors);
		}

		try {
			CardNetwork network = CardNetwork.detectNetwork(request.getPan());
			logger.info("Detected network: {} for PAN: {}", network, request.getPan());

			IsoMessage isoMessage = messageFactory.newMessage(mtiType);

			// Primary Account Number (DE2)
			buildDE2(request, isoMessage);

			// Processing Code (DE3)
			isoMessage.setValue(3, Long.parseLong(request.getProcessingCode()), IsoType.NUMERIC, 6);

			// Amount (DE4)
			long amountMinorUnits = buildDE4(request, mtiType);
			isoMessage.setValue(4, amountMinorUnits, IsoType.NUMERIC, 12);

			// Transmission Date & Time (DE7)
			String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
			isoMessage.setValue(7, Long.parseLong(timestamp), IsoType.NUMERIC, 10);

			// STAN - System Trace Audit Number (DE11)
			String stan = String.format("%06d", new Random().nextInt(999999));
			isoMessage.setValue(11, Long.parseLong(stan), IsoType.NUMERIC, 6);

			// Local Transaction Time (DE12) & Date (DE13)
			String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
			isoMessage.setValue(12, Long.parseLong(time), IsoType.NUMERIC, 6);

			String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMdd"));
			isoMessage.setValue(13, Long.parseLong(date), IsoType.NUMERIC, 4);

			// Expiry Date (DE14)
			isoMessage.setValue(14, request.getExpiryDate(), IsoType.NUMERIC, 4);

			// Merchant Type (DE18)
			isoMessage.setValue(18, request.getMerchantType(), IsoType.NUMERIC, 4);

			// POS Entry Mode (DE22)
			isoMessage.setValue(22, request.getPosEntryMode(), IsoType.NUMERIC, 4);

			// POS Condition Code (DE25)
			if (amountMinorUnits == 0L) {
				isoMessage.setValue(25, ZERO_DOLLAR_AVS_AUTH_POS_CODE, IsoType.NUMERIC, 2);
			} else {
				isoMessage.setValue(25, NORMAL_AUTH_POS_CODE, IsoType.NUMERIC, 2);
			}

			// Acquiring Institution Identification Code (DE32)
			buildDE32(isoMessage, request);

			// Retrieval Reference Number (DE37)
			String retrievalRef = getRetrievalReferenceNumber(stan);
			isoMessage.setValue(37, padRight(retrievalRef, 12), IsoType.ALPHA, 12);

			// Terminal ID (DE41)
			isoMessage.setValue(41, padRight(request.getTerminalId(), 15), IsoType.ALPHA, 15);

			// Card Acceptor ID (DE42)
			isoMessage.setValue(42, padRight(request.getCardAcceptorId(), 15), IsoType.ALPHA, 15);

			// Card Acceptor Name/Location (DE43)
			String cardAcceptorNameLocation = buildDE43(request);
			isoMessage.setValue(43, cardAcceptorNameLocation, IsoType.ALPHA, 40);

			// Currency Code (DE49)
			isoMessage.setValue(49, request.getCurrencyCode(), IsoType.NUMERIC, 3);

			// Additional Amounts (DE54)
			buildDE54(isoMessage);

			// Additional Data - (DE60)
			buildDE60(isoMessage);

			// Network Specific Information (DE61)
			buildDE61(isoMessage);

			// Vantiv Transaction Data (DE62)
			String terminalSeqNum = LocalDateTime.now().format(DateTimeFormatter.ofPattern("hhmmss"));
			de62Builder.buildDE62(isoMessage, terminalSeqNum, network);

			// Additional Request Data (DE120)
			buildDE120(isoMessage);

			logAllDataElements(isoMessage);
			logger.info("ISO 8583 message built for {}: {}", network, isoMessage.debugString());
			return isoMessage;

		} catch (Exception e) {
			logger.error("Error creating ISO 8583 message: {}", e.getMessage());
			throw new IsoMessageException("Failed to create ISO 8583 message", e);
		}
	}

	/**
	 * Builds Data Element 2 (Primary Account Number) with BCD encoding and length
	 * prefix.
	 * 
	 * <p>
	 * Encodes the PAN in BCD format with a length byte prefix as required by
	 * Worldpay.
	 * </p>
	 * 
	 * @param request    the transaction request containing the PAN
	 * @param isoMessage the ISO message to populate
	 */
	private void buildDE2(AuthTransactionRequest request, IsoMessage isoMessage) {
		String pan = request.getPan();
		byte[] packedPan = new byte[(pan.length() + 1) / 2];
		Bcd.encode(pan, packedPan);
		byte[] panField = new byte[1 + packedPan.length];
		panField[0] = (byte) (pan.length() & 0xFF);
		System.arraycopy(packedPan, 0, panField, 1, packedPan.length);
		isoMessage.setValue(2, panField, IsoType.BINARY, panField.length);
	}

	private long buildDE4(AuthTransactionRequest request, int mtiType) {
		if (mtiType == 0x0100) {
			return minorUnitConversion(request);
		} else if (mtiType == 0x0200 && request.getAmount().longValue() != 0L) {
			return minorUnitConversion(request);
		} else {
			// For zero-dollar AVS auth or reversal messages, calculate total accumulated fare
			return accumulatedFareService.getTodaysTotalAmount(request.getPan());
		}
	}

	/**
	 * Builds Data Element 32 (Acquiring Institution ID) with BCD encoding and
	 * length prefix.
	 * 
	 * <p>
	 * Encodes the acquirer ID in BCD format with a length byte prefix.
	 * </p>
	 * 
	 * @param isoMessage the ISO message to populate
	 */
	private void buildDE32(IsoMessage isoMessage, AuthTransactionRequest request) {
		String acquirerId = request.getAcquiringInstitutionId() != null ? request.getAcquiringInstitutionId()
				: "1042000314";
		byte[] packedAcquirerId = new byte[(acquirerId.length() + 1) / 2];
		Bcd.encode(acquirerId, packedAcquirerId);
		byte[] acquirerIdField = new byte[1 + packedAcquirerId.length];
		acquirerIdField[0] = (byte) (acquirerId.length() & 0xFF);
		System.arraycopy(packedAcquirerId, 0, acquirerIdField, 1, packedAcquirerId.length);
		isoMessage.setValue(32, acquirerIdField, IsoType.BINARY, acquirerIdField.length);
	}

	/**
	 * Generates a unique Retrieval Reference Number for transaction tracking.
	 * 
	 * <p>
	 * Creates RRN using format: YDDD + STAN + SS where Y=year digit, DDD=day of
	 * year, STAN=system trace audit number, SS=seconds.
	 * </p>
	 * 
	 * @param stan the 6-digit system trace audit number
	 * @return 12-character retrieval reference number
	 */
	private String getRetrievalReferenceNumber(String stan) {
		String yddd = String.format("%d%03d", LocalDateTime.now().getYear() % 10, LocalDateTime.now().getDayOfYear());
		String twoDigitSecond = String.format("%02d", LocalDateTime.now().getSecond());
		String rrn = yddd + stan + twoDigitSecond;
		return rrn;
	}

	private String buildDE43(AuthTransactionRequest request) {
		String input = request.getCardAcceptorNameLocation();
		if (input == null || input.trim().isEmpty()) {
			return padRight("", 23) + padRight("", 14) + padRight("", 3);
		}

		String name = input.length() > 23 ? input.substring(0, 23) : input;
		String city = input.length() > 23 ? (input.length() > 37 ? input.substring(23, 37) : input.substring(23)) : "";
		String country = input.length() > 37 ? input.substring(37, Math.min(40, input.length())) : "";

		return padRight(name, 23) + padRight(city, 14) + padRight(country, 3);
	}

	private void buildDE54(IsoMessage isoMessage) {
		String prefixDefaultAccount = "00";
		String prefixTransitAmount = "4T";
		String currency = isoMessage.getField(49).toString();
		String middle = "C";
		String amount = String.format("%012d", Long.parseLong(isoMessage.getField(4).toString()));

		String transitAmount = prefixDefaultAccount + prefixTransitAmount + currency + middle + amount;
		byte[] transitAmountData = encodeWithPrefixLength(transitAmount).array();
		isoMessage.setValue(54, transitAmountData, IsoType.BINARY, transitAmountData.length);
	}

	/**
	 * Constructs Data Element 60 (Additional POS Information) with custom binary
	 * encoding.
	 * 
	 * <p>
	 * Creates DE60 with 12 subfields containing POS terminal capabilities and
	 * merchant information, encoded with 2-byte binary length prefix as required by
	 * Worldpay.
	 * </p>
	 * 
	 * @return binary-encoded DE60 data with length prefix
	 */
	private void buildDE60(IsoMessage isoMessage) {
		String de60Subfield1 = "3"; // Terminal Type 60.1
		String de60Subfield2 = "1"; // Physical Terminal Location 60.2
		String de60Subfield3 = "8"; // Terminal Entry Capability 60.3
		String de60Subfield4 = " "; // Merchant Type Indicator 60.4
		String de60Subfield5 = "1"; // POS Card Retention Indicator 60.5
		String de60Subfield6 = "0"; // POS Transaction Status Indicator 60.6
		String de60Subfield7 = "3"; // POS Transaction Routing Indicator 60.7
		String de60Subfield8 = "03846S"; // Chain Code 60.8
		String de60Subfield9 = "000"; // Division Number 60.9
		String de60Subfield10 = "00000381"; // Store Number 60.10
		String de60Subfield11 = "082"; // Register/Lane Number 60.11
		String de60Subfield12 = "000000000"; // Reserved 60.12

		// Combine all subfields into one string
		String de60String = de60Subfield1 + de60Subfield2 + de60Subfield3 + de60Subfield4 + de60Subfield5
				+ de60Subfield6 + de60Subfield7 + de60Subfield8 + de60Subfield9 + de60Subfield10 + de60Subfield11
				+ de60Subfield12;

		// Custom DE60 encoding: Worldpay requires 2-byte binary length prefix instead
		ByteBuffer buf = encodeWithPrefixLength(de60String);
		byte[] de60 = buf.array();
		isoMessage.setValue(60, de60, IsoType.BINARY, de60.length);
	}

	private void buildDE61(IsoMessage isoMessage) {
		String de61Value = "0300 T"; // 03 - Field Use Indicator 00 - Additional identifier T - Transit indicator
		ByteBuffer buf = encodeWithPrefixLength(de61Value);
		byte[] de61 = buf.array();
		isoMessage.setValue(61, de61, IsoType.BINARY, de61.length);
	}

	private void buildDE120(IsoMessage isoMessage) {
		// EMD Settlement AAI (ES + Y) 
		// Settlement Data Request Indicator (SV + Y) 
		// Pay Account Reference Number(PA + Y)
		// Raw Network Data (RN + Y)
		String de120Value = "ESYSVYPAYRNY";
		ByteBuffer buf = encodeWithPrefixLength(de120Value);
		isoMessage.setValue(120, buf.array(), IsoType.BINARY, buf.array().length);
	}

	private ByteBuffer encodeWithPrefixLength(String field) {
		byte[] data = field.getBytes(StandardCharsets.US_ASCII);
		int len = data.length;

		// Build [2-byte hex length][ASCII data]
		ByteBuffer buf = ByteBuffer.allocate(2 + len);
		buf.put((byte) ((len >> 8) & 0xFF)); // High byte
		buf.put((byte) (len & 0xFF)); // Low byte
		buf.put(data);
		return buf;
	}

	/**
	 * Logs all data elements present in the ISO 8583 message for debugging.
	 * 
	 * <p>
	 * Iterates through all possible data elements (2-128) and logs their values
	 * along with the Message Type Indicator.
	 * </p>
	 * 
	 * @param isoMessage the ISO message to log
	 */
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

	/**
	 * Right-pads string values with spaces to specified length.
	 * 
	 * @param value  the string to pad (null values converted to empty string)
	 * @param length the target length for padding
	 * @return right-padded string of specified length
	 */
	private String padRight(String value, int length) {
		if (value == null)
			value = "";
		return String.format("%-" + length + "s", value);
	}

	/**
	 * Converts transaction amount from major currency units to minor units.
	 * 
	 * <p>
	 * Converts dollars to cents by multiplying by 100 and rounding to nearest cent.
	 * </p>
	 * 
	 * @param request the transaction request containing the amount
	 * @return amount in minor currency units (cents)
	 */
	private long minorUnitConversion(AuthTransactionRequest request) {
		BigDecimal amount = request.getAmount();
		return amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValue();

	}

}