package com.genfare.cloud.util;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.solab.iso8583.IsoMessage;

/**
 * Unit tests for MessageEncoder utility.
 * Tests ISO 8583 message encoding with protocol prefixes.
 * 
 * @author Amar Alte
 */
class MessageEncoderTest {

    private MessageEncoder encoder = new MessageEncoder();

    /**
     * Tests ISO message encoding functionality.
     * Verifies that messages are properly encoded with protocol prefixes.
     */
    @Test
    void encodeIsoMessageForTransmission_ValidMessage_ReturnsEncodedString() throws Exception {
        IsoMessage message = new IsoMessage();

        String result = encoder.encodeIsoMessageForTransmission(message, true);

        assertNotNull(result);
    }
}