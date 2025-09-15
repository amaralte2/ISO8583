package com.genfare.cloud.parser;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Utility component for parsing ISO 8583 Data Element 60 composite field.
 * 
 * <p>DE60 contains POS terminal capabilities and merchant information
 * with multiple subfields that describe terminal characteristics and
 * transaction routing information.</p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@Component
public class DE60Parser {

    private static final Logger logger = LoggerFactory.getLogger(DE60Parser.class);

    /**
     * Parses DE60 composite field containing POS terminal information.
     * 
     * <p>DE60 structure (7 single-character subfields):</p>
     * <ul>
     *   <li>60.1: Terminal Type (1 char)</li>
     *   <li>60.2: Physical Terminal Location (1 char)</li>
     *   <li>60.3: Terminal Entry Capability (1 char)</li>
     *   <li>60.4: Merchant Type Indicator (1 char)</li>
     *   <li>60.5: POS Card Retention Indicator (1 char)</li>
     *   <li>60.6: POS Transaction Status Indicator (1 char)</li>
     *   <li>60.7: POS Transaction Routing Indicator (1 char)</li>
     * </ul>
     * 
     * @param de60Data the raw DE60 string data
     * @return map of parsed subfields with descriptive keys
     */
    public Map<String, Object> parseDE60(String de60Data) {
        Map<String, Object> subfields = new LinkedHashMap<>();
        
        try {
            if (de60Data == null || de60Data.length() < 7) {
                logger.warn("DE60 data too short: {} chars", de60Data != null ? de60Data.length() : 0);
                subfields.put("raw_data", de60Data);
                return subfields;
            }
            
            // Parse each single-character subfield
            subfields.put("60.1_terminal_type", String.valueOf(de60Data.charAt(0)));
            subfields.put("60.2_physical_terminal_location", String.valueOf(de60Data.charAt(1)));
            subfields.put("60.3_terminal_entry_capability", String.valueOf(de60Data.charAt(2)));
            subfields.put("60.4_merchant_type_indicator", String.valueOf(de60Data.charAt(3)));
            subfields.put("60.5_pos_card_retention_indicator", String.valueOf(de60Data.charAt(4)));
            subfields.put("60.6_pos_transaction_status_indicator", String.valueOf(de60Data.charAt(5)));
            subfields.put("60.7_pos_transaction_routing_indicator", String.valueOf(de60Data.charAt(6)));
            
        } catch (Exception e) {
            logger.error("Error parsing DE60: {}", e.getMessage(), e);
            subfields.put("parse_error", e.getMessage());
            subfields.put("raw_data", de60Data);
        }
        
        return subfields;
    }
}
