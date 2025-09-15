package com.genfare.cloud.entity;

import java.time.LocalDateTime;

import com.genfare.cloud.enums.AuthStatus;
import com.genfare.cloud.enums.CaptureStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "transactions")
@Data
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "BIGINT")
    private Long id;
    
    @Column(name = "correlation_id", nullable = false, columnDefinition = "VARCHAR(255)")
    private String correlationId;
    
    @Column(name = "message_type", nullable = false, columnDefinition = "VARCHAR(10)")
    private String messageType;
    
    @Column(name = "mti", columnDefinition = "VARCHAR(4)")
    private String mti;
    
    @Column(name = "pan", columnDefinition = "VARCHAR(19)")
    private String pan;
    
    @Column(name = "processing_code", columnDefinition = "VARCHAR(6)")
    private String processingCode;
    
    @Column(name = "amount", columnDefinition = "BIGINT")
    private Long amount;
    
    @Column(name = "stan", columnDefinition = "VARCHAR(6)")
    private String stan;
    
    @Column(name = "rrn", columnDefinition = "VARCHAR(12)")
    private String rrn;
    
    @Column(name = "authorization_code", columnDefinition = "VARCHAR(6)")
    private String authorizationCode;
    
    @Column(name = "response_code", columnDefinition = "VARCHAR(2)")
    private String responseCode;
    
    @Column(name = "terminal_id", columnDefinition = "VARCHAR(15)")
    private String terminalId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "auth_status", columnDefinition = "VARCHAR(20)")
    private AuthStatus authStatus = AuthStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "capture_status", columnDefinition = "VARCHAR(20)")
    private CaptureStatus captureStatus = CaptureStatus.PENDING;
    
    @Column(name = "raw_message", columnDefinition = "TEXT")
    private String rawMessage;
    
    @Column(name = "created_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
