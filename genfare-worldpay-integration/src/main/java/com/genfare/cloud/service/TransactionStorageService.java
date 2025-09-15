package com.genfare.cloud.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.genfare.cloud.entity.Transaction;
import com.genfare.cloud.enums.AuthStatus;
import com.genfare.cloud.enums.CaptureStatus;
import com.genfare.cloud.model.Iso8583Response;
import com.genfare.cloud.repository.TransactionRepository;
import com.solab.iso8583.IsoMessage;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionStorageService {
    
    private final TransactionRepository repository;
    
    public String saveRequest(IsoMessage message, String rawMessage) {
        String correlationId = UUID.randomUUID().toString();
        
        Transaction request = new Transaction();
        request.setCorrelationId(correlationId);
        request.setMessageType("REQUEST");
        request.setMti(String.format("%04X", message.getType()));
        
        String pan = message.getField(2).toString().substring(2);
        request.setPan(pan);
        request.setProcessingCode(message.getField(3).toString());
        request.setAmount(Long.parseLong(message.getField(4).toString()));
        request.setStan(message.getField(11).toString());
        request.setRrn(message.getField(37).toString().trim());
        request.setTerminalId(message.getField(41).toString().trim());
        request.setRawMessage(rawMessage);
        
        repository.save(request);
        return correlationId;
    }
    
    @Transactional
    public void saveResponse(String correlationId, Iso8583Response response, String rawResponse) {
        Transaction responseRecord = new Transaction();
        responseRecord.setCorrelationId(correlationId);
        responseRecord.setMessageType("RESPONSE");
        responseRecord.setMti(response.getMti());
        responseRecord.setPan(response.getDe002());
        responseRecord.setProcessingCode(response.getDe003());
        responseRecord.setAmount(Long.parseLong(response.getDe004()));
        responseRecord.setStan(response.getDe011());
        responseRecord.setRrn(response.getDe037().trim());
        responseRecord.setAuthorizationCode(response.getDe038());
        responseRecord.setResponseCode(response.getDe039());
        responseRecord.setTerminalId(response.getDe041().trim());
        responseRecord.setRawMessage(rawResponse);
        
        repository.save(responseRecord);
        
        // Update auth status for 0110 responses
        if ("0110".equals(response.getMti())) {
            AuthStatus authStatus = "00".equals(response.getDe039()) ? AuthStatus.APPROVED : AuthStatus.DECLINED;
            repository.updateAuthStatusByCorrelationId(correlationId, authStatus);
        }
        
        // Update capture status for 0210 responses
        if ("0210".equals(response.getMti())) {
            CaptureStatus captureStatus = "00".equals(response.getDe039()) ? CaptureStatus.CAPTURED : CaptureStatus.FAILED;
            repository.updateCaptureStatusByCorrelationId(correlationId, captureStatus);
        }
    }
    
    @Transactional
    public void updateStatusForReversal(String correlationId, String mti) {
        if ("0100".equals(mti) || "0110".equals(mti)) {
            repository.updateAuthStatusByCorrelationId(correlationId, AuthStatus.REVERSED);
        } else if ("0200".equals(mti) || "0210".equals(mti)) {
            repository.updateCaptureStatusByCorrelationId(correlationId, CaptureStatus.REVERSED);
        }
    }
}
