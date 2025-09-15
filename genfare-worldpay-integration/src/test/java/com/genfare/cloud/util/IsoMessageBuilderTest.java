package com.genfare.cloud.util;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.genfare.cloud.exception.ValidationException;
import com.genfare.cloud.message.builder.DE62DataBuilder;
import com.genfare.cloud.message.builder.IsoMessageBuilder;
import com.genfare.cloud.model.AuthTransactionRequest;
import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.MessageFactory;

/**
 * Unit tests for IsoMessageBuilder utility.
 * Tests ISO 8583 message construction and validation integration.
 * 
 * @author Amar Alte
 */
@ExtendWith(MockitoExtension.class)
class IsoMessageBuilderTest {

    @Mock
    private MessageFactory<IsoMessage> messageFactory;
    
    @Mock
    private DE62DataBuilder de62VantivTransactionDataBuilder;

    @InjectMocks
    private IsoMessageBuilder builder;

    /**
     * Tests successful ISO message creation from valid request.
     * Verifies that valid requests produce ISO 8583 messages.
     */
    @Test
    void buildAuthorizationMessage_ValidRequest_CreatesMessage() {
        AuthTransactionRequest request = createValidRequest();
        when(messageFactory.newMessage(0x0100)).thenReturn(new IsoMessage());

        IsoMessage result = builder.buildIso8583Message(request, 0x0100);

        assertNotNull(result);
    }

    /**
     * Tests validation exception handling.
     * Verifies that invalid requests throw ValidationException.
     */
    @Test
    void buildAuthorizationMessage_InvalidRequest_ThrowsException() {
        AuthTransactionRequest request = new AuthTransactionRequest();

        assertThrows(ValidationException.class, () -> builder.buildIso8583Message(request,0x0100));
    }

    private AuthTransactionRequest createValidRequest() {
        AuthTransactionRequest request = new AuthTransactionRequest();
        request.setPan("4111111111111111");
        request.setProcessingCode("000000");
        request.setAmount(new BigDecimal("10.00"));
        request.setTerminalId("TERM001");
        request.setCurrencyCode(840L);
        return request;
    }
}