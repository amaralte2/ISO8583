package com.genfare.cloud.util;

import java.text.ParseException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;

import org.apache.commons.codec.binary.Hex;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genfare.cloud.exception.IsoMessageException;
import com.genfare.cloud.model.DE60Data;
import com.genfare.cloud.model.DE62Data;
import com.genfare.cloud.model.Iso8583Response;
import com.genfare.cloud.parser.DE60Parser;
import com.genfare.cloud.parser.DE62Parser;
import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.IsoValue;
import com.solab.iso8583.MessageFactory;

/**
 * Utility component for decoding ISO 8583 response messages from Worldpay
 * payment processor.
 * 
 * <p>
 * This decoder processes Base64-encoded responses from Worldpay by stripping
 * protocol headers, parsing the ISO 8583 message structure, and extracting
 * transaction response data. It handles the complete response processing flow
 * for payment authorization results.
 * </p>
 * 
 * <p>
 * <strong>Decoding Process:</strong>
 * </p>
 * <ol>
 * <li>Decodes Base64 response from Worldpay</li>
 * <li>Strips protocol prefix (MA. or ME.)</li>
 * <li>Parses ISO 8583 message structure</li>
 * <li>Extracts and logs response data elements</li>
 * </ol>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 * @see IsoMessage
 * @see MessageFactory
 */
@Component
public class MessageDecoder {

	private static final Logger logger = LoggerFactory.getLogger(MessageDecoder.class);

	private static final byte[] MA = new byte[] { 0x4D, 0x41, 0x2E }; // "MA."

	@Autowired
	private MessageFactory<IsoMessage> messageFactory;

	@Autowired
	private DE60Parser de60Parser;

	@Autowired
	private DE62Parser de62Parser;

	/**
	 * Parses a Base64-encoded ISO 8583 response message from Worldpay.
	 * 
	 * <p>
	 * This method decodes the Base64 response, strips the protocol prefix, and
	 * delegates to the ISO message parser for detailed field extraction. The method
	 * logs the processing steps for debugging and audit purposes.
	 * </p>
	 * 
	 * @param base64String the Base64-encoded response from Worldpay
	 * @throws Exception if decoding or parsing fails
	 */
	public Iso8583Response parseResponse(String base64String) throws Exception {
		logger.info("Decoding Base64 ISO 8583 message: {}", base64String);
		byte[] decodedBytes = Base64.getDecoder().decode(base64String);

		// Stripping protocol prefix and binary headers from message stream
		byte[] isoPayload = Arrays.copyOfRange(decodedBytes, MA.length, decodedBytes.length);
		logger.info("Extracted ISO 8583 message (Hex): {}", Hex.encodeHexString(isoPayload).toUpperCase());

		return readIsoMessage(isoPayload);
	}

	public IsoMessage decodeIsoMessage(String rawMessage) throws Exception {
		byte[] decodedBytes = Base64.getDecoder().decode(rawMessage);
		byte[] isoPayload = Arrays.copyOfRange(decodedBytes, MA.length, decodedBytes.length);
		return messageFactory.parseMessage(isoPayload, 0);
	}
	
	/**
	 * Reads and parses an ISO 8583 message from binary data stream.
	 * 
	 * <p>
	 * This method uses the configured MessageFactory to parse the binary ISO
	 * message and extract all data elements. It logs the complete message structure
	 * including MTI and all present data elements for debugging.
	 * </p>
	 * 
	 * @param messageStream the binary ISO 8583 message data
	 * @return JSON string representation of parsed ISO message
	 * @throws Exception           if message parsing fails
	 * @throws ParseException      if message format is invalid
	 * @throws IsoMessageException if ISO message structure is corrupted
	 */
	public Iso8583Response readIsoMessage(byte[] messageStream) throws Exception {
		try {
			IsoMessage receivedIsoMessage = messageFactory.parseMessage(messageStream, 0);
			Iso8583Response response = new Iso8583Response();
			response.setMti(String.format("%04X", receivedIsoMessage.getType()));

			for (int i = 2; i <= 128; i++) {
				IsoValue<?> field = receivedIsoMessage.getField(i);
				if (field != null) {
					mapFieldToResponse(response, i, field);
				}
			}
			ObjectMapper mapper = new ObjectMapper();
			logger.info("Parsed ISO 8583 response message: {}", mapper.writeValueAsString(response));
			return response;

		} catch (ParseException | IsoMessageException e) {
			logger.error("Failed to parse ISO8583 message. Raw hex: {}",
					Hex.encodeHexString(messageStream).toUpperCase(), e);
			throw e;
		}
	}

	private void mapFieldToResponse(Iso8583Response response, int fieldNum, IsoValue<?> field) {
		Object value = field.getValue();

		switch (fieldNum) {
		case 2 -> {
	        String rawValue = field.toString();
	        // Remove length prefix (first 2 characters represent the length byte)
	        if (rawValue.length() > 2) {
	            response.setDe002(rawValue.substring(2));
	        } else {
	            response.setDe002(rawValue);
	        }
	    }
		case 3 -> response.setDe003(field.toString());
		case 4 -> response.setDe004(field.toString());
		case 7 -> response.setDe007(field.toString());
		case 11 -> response.setDe011(field.toString());
		case 12 -> response.setDe012(field.toString());
		case 13 -> response.setDe013(field.toString());
		case 14 -> response.setDe014(field.toString());
		case 15 -> response.setDe015(field.toString());
		case 18 -> response.setDe018(field.toString());
		case 19 -> response.setDe019(field.toString());
		case 22 -> response.setDe022(field.toString());
		case 32 -> {
	        String rawValue = field.toString();
	        // Remove length prefix (first 2 characters represent the length byte)
	        if (rawValue.length() > 2) {
	            response.setDe032(rawValue.substring(2));
	        } else {
	            response.setDe032(rawValue);
	        }
	    }
		case 37 -> response.setDe037(field.toString());
		case 38 -> response.setDe038(field.toString());
		case 39 -> response.setDe039(field.toString());
		case 41 -> response.setDe041(field.toString());
		case 42 -> response.setDe042(field.toString());
		case 43 -> response.setDe043(field.toString());
		case 44 -> response.setDe044(field.toString());
		case 49 -> response.setDe049(field.toString());
		case 59 -> response.setDe059(field.toString());
		case 60 -> {
			if (value instanceof String) {
				Map<String, Object> de60Map = de60Parser.parseDE60((String) value);
				ObjectMapper mapper = new ObjectMapper();
				DE60Data de60Data = mapper.convertValue(de60Map, DE60Data.class);
				response.setDe060(de60Data);
			}
		}
		case 61 -> response.setDe061(field.toString());
		case 62 -> {
			if (value instanceof byte[]) {
				Map<String, Object> de62Map = de62Parser.parseDE62((byte[]) value);
				ObjectMapper mapper = new ObjectMapper();
				DE62Data de62Data = mapper.convertValue(de62Map, DE62Data.class);
				response.setDe062(de62Data);
			}
		}
		case 123 -> response.setDe123(field.toString());
		}
	}

}
