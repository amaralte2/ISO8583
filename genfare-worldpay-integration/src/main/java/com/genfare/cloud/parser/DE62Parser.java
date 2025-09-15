package com.genfare.cloud.parser;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.commons.codec.binary.Hex;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.solab.iso8583.util.Bcd;

/**
 * Utility component for parsing ISO 8583 Data Element 62 composite field.
 * 
 * <p>DE62 contains Worldpay-specific transaction data with multiple subfields
 * including terminal sequence numbers, institution acronyms, settlement agents,
 * and batch reference numbers. This utility handles the bitmap-based parsing
 * of all DE62 subfields according to Worldpay specifications.</p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@Component
public class DE62Parser {

    private static final Logger logger = LoggerFactory.getLogger(DE62Parser.class);

    /**
     * Parses DE62 composite field containing Worldpay-specific transaction data.
     * 
     * <p>DE62 structure:</p>
     * <ul>
     *   <li>2-byte BCD length prefix</li>
     *   <li>62.1: Binary bitmap (8 bytes)</li>
     *   <li>62.2: Terminal Sequence Number (BCD packed, 6 digits)</li>
     *   <li>62.4: Acquiring Institution Acronym (4 bytes)</li>
     *   <li>62.5: Issuing Institution Acronym (4 bytes)</li>
     *   <li>62.6: Owner Settlement Agent (4 bytes)</li>
     *   <li>62.7: Cardholder Settlement Agent (4 bytes)</li>
     *   <li>62.10: POS Batch Reference Number (2 bytes binary)</li>
     *   <li>62.18: Vantiv Network Acronym (4 bytes)</li>
     * </ul>
     * 
     * @param de62Data the raw DE62 binary data including BCD length prefix
     * @return map of parsed subfields with descriptive keys
     */
    public Map<String, Object> parseDE62(byte[] de62Data) {
        Map<String, Object> subfields = new LinkedHashMap<>();
        
        try {
            // Skip 2-byte BCD length prefix
            byte[] actualData = Arrays.copyOfRange(de62Data, 2, de62Data.length);
            
            if (actualData.length < 8) {
                logger.warn("DE62 actual data too short for bitmap: {} bytes", actualData.length);
                subfields.put("raw_hex", Hex.encodeHexString(actualData).toUpperCase());
                return subfields;
            }
            
            // Extract 8-byte bitmap (62.1)
            byte[] bitmap = Arrays.copyOfRange(actualData, 0, 8);
            subfields.put("62.1_bitmap", Hex.encodeHexString(bitmap).toUpperCase());
            
            int offset = 8;
            
            // Parse subfields sequentially
            offset = parseTerminalSequenceNumber(actualData, offset, subfields);
            offset = parseAcquiringInstitutionAcronym(actualData, offset, subfields);
            offset = parseIssuingInstitutionAcronym(actualData, offset, subfields);
            offset = parseOwnerSettlementAgent(actualData, offset, subfields);
            offset = parseCardholderSettlementAgent(actualData, offset, subfields);
            offset = parsePosBatchReference(actualData, offset, subfields);
            parseVantivNetworkAcronym(actualData, offset, subfields);
            
        } catch (Exception e) {
            logger.error("Error parsing DE62: {}", e.getMessage(), e);
            subfields.put("parse_error", e.getMessage());
            subfields.put("raw_hex", Hex.encodeHexString(de62Data).toUpperCase());
        }
        
        return subfields;
    }

    private int parseTerminalSequenceNumber(byte[] data, int offset, Map<String, Object> subfields) {
        if (offset + 3 <= data.length) {
            String seqNum = String.format("%06d", Bcd.decodeToBigInteger(data, offset, 6).longValue());
            subfields.put("62.2_terminal_seq_num", seqNum);
            return offset + 3;
        }
        return offset;
    }

    private int parseAcquiringInstitutionAcronym(byte[] data, int offset, Map<String, Object> subfields) {
        if (offset + 4 <= data.length) {
            String acronym = new String(Arrays.copyOfRange(data, offset, offset + 4), StandardCharsets.US_ASCII).trim();
            subfields.put("62.4_acquiring_inst_acronym", acronym);
            return offset + 4;
        }
        return offset;
    }

    private int parseIssuingInstitutionAcronym(byte[] data, int offset, Map<String, Object> subfields) {
        if (offset + 4 <= data.length) {
            String acronym = new String(Arrays.copyOfRange(data, offset, offset + 4), StandardCharsets.US_ASCII).trim();
            subfields.put("62.5_issuing_inst_acronym", acronym);
            return offset + 4;
        }
        return offset;
    }

    private int parseOwnerSettlementAgent(byte[] data, int offset, Map<String, Object> subfields) {
        if (offset + 4 <= data.length) {
            String agent = new String(Arrays.copyOfRange(data, offset, offset + 4), StandardCharsets.US_ASCII).trim();
            subfields.put("62.6_owner_settlement_agent", agent);
            return offset + 4;
        }
        return offset;
    }

    private int parseCardholderSettlementAgent(byte[] data, int offset, Map<String, Object> subfields) {
        if (offset + 4 <= data.length) {
            String agent = new String(Arrays.copyOfRange(data, offset, offset + 4), StandardCharsets.US_ASCII).trim();
            subfields.put("62.7_cardholder_settlement_agent", agent);
            return offset + 4;
        }
        return offset;
    }

    private int parsePosBatchReference(byte[] data, int offset, Map<String, Object> subfields) {
        if (offset + 2 <= data.length) {
            byte[] batchRef = Arrays.copyOfRange(data, offset, offset + 2);
            subfields.put("62.10_pos_batch_ref", Hex.encodeHexString(batchRef).toUpperCase());
            return offset + 2;
        }
        return offset;
    }

    private void parseVantivNetworkAcronym(byte[] data, int offset, Map<String, Object> subfields) {
        if (offset + 4 <= data.length) {
            String acronym = new String(Arrays.copyOfRange(data, offset, offset + 4), StandardCharsets.US_ASCII).trim();
            subfields.put("62.18_vantiv_network_acronym", acronym);
        }
    }
}
