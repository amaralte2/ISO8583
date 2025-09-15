package com.genfare.cloud.util;

import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.solab.iso8583.IsoMessage;

/**
 * Utility component for encoding ISO 8583 messages with protocol-specific prefixes for Worldpay transmission.
 * 
 * <p>This encoder prepares ISO 8583 messages for transmission to Worldpay by adding the required
 * protocol headers and encoding the complete message as Base64. The encoder supports both ASCII
 * and EBCDIC message prefixes as required by Worldpay's certification environment.</p>
 * 
 * <p><strong>Encoding Process:</strong></p>
 * <ol>
 *   <li>Serializes ISO 8583 message to binary format</li>
 *   <li>Prepends protocol-specific header (MA. for ASCII)</li>
 *   <li>Encodes complete message as Base64 for HTTP transmission</li>
 * </ol>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 * @see IsoMessage
 */
@Component
public class MessageEncoder {

	private static final Logger logger = LoggerFactory.getLogger(MessageEncoder.class);
	
	private static final byte[] PREFIX_MA_BYTES = new byte[] { 0x4D, 0x41, 0x2E };

	/**
	 * Encodes an ISO 8583 message for transmission to Worldpay with protocol headers.
	 * 
	 * <p>This method serializes the ISO message to binary format, prepends the appropriate
	 * protocol header, and encodes the complete message as Base64 for HTTP transmission.
	 * The method logs the hex representation for debugging purposes.</p>
	 * 
	 * <p><strong>Protocol Headers:</strong></p>
	 * <ul>
	 *   <li>ASCII: "MA." (0x4D, 0x41, 0x2E)</li>
	 *   <li>EBCDIC: "ME." (implementation pending)</li>
	 * </ul>
	 * 
	 * @param msg the ISO 8583 message to encode
	 * @param isUseASCIIPrefix flag to determine protocol prefix (currently only ASCII supported)
	 * @return Base64-encoded message ready for HTTP transmission
	 * @throws Exception if message serialization fails
	 */
	public String encodeIsoMessageForTransmission(IsoMessage msg, boolean isUseASCIIPrefix) throws Exception {
		byte[] isoMessageBytes = msg.writeData();
        byte[] header = PREFIX_MA_BYTES;
        byte[] fullMessage = new byte[header.length + isoMessageBytes.length];
        System.arraycopy(header, 0, fullMessage, 0, header.length);
        System.arraycopy(isoMessageBytes, 0, fullMessage, header.length, isoMessageBytes.length);
        logger.info("ISO Message Hex: {}", byteArrayToHex(fullMessage));
        String encodedMessage = Base64.getEncoder().encodeToString(fullMessage);
        logger.info("Encoded Message: " + encodedMessage);
        return encodedMessage;
	}

	/**
	 * Converts byte array to hexadecimal string representation for logging.
	 * 
	 * @param bytes the byte array to convert
	 * @return hexadecimal string representation
	 */
	private String byteArrayToHex(byte[] bytes) {
		StringBuilder sb = new StringBuilder();
		for (byte b : bytes) {
			sb.append(String.format("%02X", b));
		}
		return sb.toString();
	}

}
