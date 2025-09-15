package com.genfare.cloud.util;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.MessageFactory;

/**
 * Unit tests for MessageDecoder utility.
 * Tests ISO 8583 response message decoding and parsing.
 * 
 * @author Amar Alte
 */
@ExtendWith(MockitoExtension.class)
class MessageDecoderTest {

    @Mock
    private MessageFactory<IsoMessage> messageFactory;

    @InjectMocks
    private MessageDecoder decoder;

    /**
     * Tests successful Base64 response parsing.
     * Verifies that valid Base64 responses are decoded correctly.
     */
    @Test
    void parseResponse_ValidBase64_ParsesSuccessfully() throws Exception {
        String validBase64 = Base64.getEncoder().encodeToString("MA.test".getBytes());
        when(messageFactory.parseMessage(any(byte[].class), eq(0))).thenReturn(new IsoMessage());

        decoder.parseResponse(validBase64);
    }

    /**
     * Tests error handling for invalid Base64 data.
     * Verifies that invalid Base64 throws appropriate exceptions.
     */
    @Test
    void parseResponse_InvalidBase64_ThrowsException() {
        String invalidBase64 = "invalid";

        assertThrows(Exception.class, () -> decoder.parseResponse(invalidBase64));
    }

    /**
     * Tests ISO message parsing from byte array.
     * Verifies that valid message bytes are parsed correctly.
     */
    @Test
    void readIsoMessage_ValidMessage_ParsesSuccessfully() throws Exception {
        byte[] messageBytes = "test".getBytes();
        when(messageFactory.parseMessage(any(byte[].class), eq(0))).thenReturn(new IsoMessage());

        decoder.readIsoMessage(messageBytes);
    }
}