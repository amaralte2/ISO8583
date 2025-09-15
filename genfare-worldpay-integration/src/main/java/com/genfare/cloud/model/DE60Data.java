package com.genfare.cloud.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DE60Data {
    @JsonProperty("60.1_terminal_type")
    private String terminalType;
    
    @JsonProperty("60.2_physical_terminal_location")
    private String physicalTerminalLocation;
    
    @JsonProperty("60.3_terminal_entry_capability")
    private String terminalEntryCapability;
    
    @JsonProperty("60.4_merchant_type_indicator")
    private String merchantTypeIndicator;
    
    @JsonProperty("60.5_pos_card_retention_indicator")
    private String posCardRetentionIndicator;
    
    @JsonProperty("60.6_pos_transaction_status_indicator")
    private String posTransactionStatusIndicator;
    
    @JsonProperty("60.7_pos_transaction_routing_indicator")
    private String posTransactionRoutingIndicator;
}
