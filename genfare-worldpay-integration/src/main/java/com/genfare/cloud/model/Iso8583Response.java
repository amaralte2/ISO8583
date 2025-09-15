// Iso8583Response.java
package com.genfare.cloud.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class Iso8583Response {
    private String mti;
    
    @JsonProperty("DE_002")
    private String de002;
    
    @JsonProperty("DE_003")
    private String de003;
    
    @JsonProperty("DE_004")
    private String de004;
    
    @JsonProperty("DE_007")
    private String de007;
    
    @JsonProperty("DE_011")
    private String de011;
    
    @JsonProperty("DE_012")
    private String de012;
    
    @JsonProperty("DE_013")
    private String de013;
    
    @JsonProperty("DE_014")
    private String de014;
    
    @JsonProperty("DE_015")
    private String de015;
    
    @JsonProperty("DE_018")
    private String de018;
    
    @JsonProperty("DE_019")
    private String de019;
    
    @JsonProperty("DE_022")
    private String de022;
    
    @JsonProperty("DE_032")
    private String de032;
    
    @JsonProperty("DE_037")
    private String de037;
    
    @JsonProperty("DE_038")
    private String de038;
    
    @JsonProperty("DE_039")
    private String de039;
    
    @JsonProperty("DE_041")
    private String de041;
    
    @JsonProperty("DE_042")
    private String de042;
    
    @JsonProperty("DE_043")
    private String de043;
    
    @JsonProperty("DE_044")
    private String de044;
    
    @JsonProperty("DE_049")
    private String de049;
    
    @JsonProperty("DE_059")
    private String de059;
    
    @JsonProperty("DE_060")
    private DE60Data de060;
    
    @JsonProperty("DE_061")
    private String de061;
    
    @JsonProperty("DE_062")
    private DE62Data de062;
    
    @JsonProperty("DE_123")
    private String de123;
}
