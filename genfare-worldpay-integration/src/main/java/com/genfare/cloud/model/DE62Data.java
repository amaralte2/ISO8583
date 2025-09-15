package com.genfare.cloud.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DE62Data {
    @JsonProperty("62.1_bitmap")
    private String bitmap;
    
    @JsonProperty("62.2_terminal_seq_num")
    private String terminalSeqNum;
    
    @JsonProperty("62.4_acquiring_inst_acronym")
    private String acquiringInstAcronym;
    
    @JsonProperty("62.5_issuing_inst_acronym")
    private String issuingInstAcronym;
    
    @JsonProperty("62.6_owner_settlement_agent")
    private String ownerSettlementAgent;
    
    @JsonProperty("62.7_cardholder_settlement_agent")
    private String cardholderSettlementAgent;
    
    @JsonProperty("62.10_pos_batch_ref")
    private String posBatchRef;
    
    @JsonProperty("62.18_vantiv_network_acronym")
    private String vantivNetworkAcronym;
}
