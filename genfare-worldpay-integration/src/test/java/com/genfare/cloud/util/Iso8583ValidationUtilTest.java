package com.genfare.cloud.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.genfare.cloud.model.AuthTransactionRequest;
import com.genfare.cloud.model.ValidationError;

/**
 * Unit tests for Iso8583ValidationUtil.
 * Tests validation logic for authorization transaction requests.
 * 
 * @author Amar Alte
 */
class Iso8583ValidationUtilTest {

    /**
     * Tests validation of valid request data.
     * Verifies that valid requests pass all validation rules.
     */
    @Test
    void validateRequest_ValidData_ReturnsNoErrors() {
        AuthTransactionRequest request = createValidRequest();

        List<ValidationError> errors = Iso8583ValidationUtil.validateRequest(request);

        assertTrue(errors.isEmpty());
    }

    /**
     * Tests PAN validation logic.
     * Verifies that invalid PAN formats are rejected.
     */
    @Test
    void validateRequest_InvalidPAN_ReturnsErrors() {
        AuthTransactionRequest request = createValidRequest();
        request.setPan("123");

        List<ValidationError> errors = Iso8583ValidationUtil.validateRequest(request);

        assertEquals(1, errors.size());
        assertEquals("pan", errors.get(0).getField());
    }

    /**
     * Tests required field validation.
     * Verifies that null required fields are rejected.
     */
    @Test
    void validateRequest_NullFields_ReturnsErrors() {
        AuthTransactionRequest request = new AuthTransactionRequest();

        List<ValidationError> errors = Iso8583ValidationUtil.validateRequest(request);

        assertEquals(4, errors.size());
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