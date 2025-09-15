package com.genfare.cloud.message.builder;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import org.springframework.stereotype.Component;

import com.genfare.cloud.enums.CardNetwork;
import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.IsoType;
import com.solab.iso8583.util.Bcd;

/**
 * Builder component for constructing ISO 8583 Data Element 62 (Vantiv
 * Transaction Data).
 * 
 * <p>
 * Handles network-specific DE62 construction with proper bitmap management and
 * subfield encoding for Worldpay payment processing.
 * </p>
 */
@Component
public class DE62DataBuilder {

	private static final String MASTERCARD_TRANSIT_DATA = "0300";
	private static final String DISCOVER_TRANSIT_DATA = "0401";
	private static final String AMEX_TRANSIT_DATA = "190";
	private static final String DE62_68_POS_INDICATOR_0_DOLLAR_AUTH = "C";
	
	/**
	 * Builds DE62 with network-specific subfields and proper bitmap encoding.
	 * 
	 * @param isoMessage     the ISO message to populate
	 * @param terminalSeqNum the terminal sequence number
	 * @param network        the detected card network
	 * @throws Exception if DE62 construction fails
	 */
	public void buildDE62(IsoMessage isoMessage, String terminalSeqNum, CardNetwork network) throws Exception {
		SortedSet<Integer> primary = new TreeSet<>();
		primary.add(2); // 62.2 Terminal Sequence Number (mandatory)

		SortedSet<Integer> secondary = new TreeSet<>();
		switch (network) {
		case MASTERCARD:
		case DISCOVER:
			secondary.add(66); // 62.66 Transit Program Data
			break;
		case AMEX:
			secondary.add(81); // 62.81 Transit Access Terminal Function Code
			break;
		default:
		}
		
		//62.68 POS Environment Indicator - card on file $0 auth for all brands
		secondary.add(68);
		
		byte[] primaryBitmap = buildPrimaryBitmap(primary, !secondary.isEmpty());
		byte[] secondaryBitmap = secondary.isEmpty() ? new byte[0] : buildSecondaryBitmap(secondary);

		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		bos.write(primaryBitmap);
		if (!secondary.isEmpty()) {
			bos.write(secondaryBitmap);
		}

		// 62.2 Terminal Sequence Number (nP 6 -> 3 bytes BCD)
		String seq = String.format("%06d", Integer.parseInt(terminalSeqNum));
		byte[] seqNumBcd = new byte[3];
		Bcd.encode(seq, seqNumBcd);
		bos.write(seqNumBcd);

		// Network-specific subfields
		switch (network) {
		    case MASTERCARD, DISCOVER -> {
		        // 62.66 Transit Program Data (nP 4 -> 2 bytes BCD)
		        String transitData = network == CardNetwork.MASTERCARD ? MASTERCARD_TRANSIT_DATA : DISCOVER_TRANSIT_DATA;
		        byte[] transitBcd = new byte[2];
		        Bcd.encode(transitData, transitBcd);
		        bos.write(transitBcd);
		        writePosEnvironmentIndicator(bos);
		    }
		    case AMEX -> {
		        writePosEnvironmentIndicator(bos);
		        // 62.81 Transit Access Terminal Function Code
		        bos.write(AMEX_TRANSIT_DATA.getBytes(StandardCharsets.US_ASCII));
		    }
		    default -> writePosEnvironmentIndicator(bos);
		}
		
		byte[] de62Data = bos.toByteArray();
		// Build [2-byte hex length][ASCII data]
		ByteBuffer buf = ByteBuffer.allocate(2 + de62Data.length);
		buf.put((byte) ((de62Data.length >> 8) & 0xFF)); // High byte
		buf.put((byte) (de62Data.length & 0xFF)); // Low byte
		buf.put(de62Data);

		// Set the value in the ISO message
		isoMessage.setValue(62, buf.array(), IsoType.BINARY, buf.array().length);
	}

	private byte[] buildPrimaryBitmap(Set<Integer> present, boolean secondaryPresent) {
		byte[] bitmap = new byte[8];
		if (secondaryPresent) {
			bitmap[0] |= (byte) 0x80;
		}
		for (int field : present) {
			if (field < 1 || field > 64) {
				throw new IllegalArgumentException("Primary subfield out of range: " + field);
			}
			int bitIndex = field - 1;
			int byteIndex = bitIndex / 8;
			int bitInByte = 7 - (bitIndex % 8);
			bitmap[byteIndex] |= (1 << bitInByte);
		}
		return bitmap;
	}

	private byte[] buildSecondaryBitmap(Set<Integer> present) {
		byte[] bitmap = new byte[8];
		for (int field : present) {
			if (field < 65 || field > 128) {
				throw new IllegalArgumentException("Secondary subfield out of range: " + field);
			}
			int bitIndex = field - 65;
			int byteIndex = bitIndex / 8;
			int bitInByte = 7 - (bitIndex % 8);
			bitmap[byteIndex] |= (1 << bitInByte);
		}
		return bitmap;
	}
	
	private void writePosEnvironmentIndicator(ByteArrayOutputStream bos) throws Exception {
	    // 62.68 POS Environment Indicator - card on file $0 auth for all brands
	    bos.write(DE62_68_POS_INDICATOR_0_DOLLAR_AUTH.getBytes(StandardCharsets.US_ASCII));
	}
}
