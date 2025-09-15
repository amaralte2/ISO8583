package com.genfare.cloud.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genfare.cloud.message.builder.IsoMessageBuilder;
import com.genfare.cloud.model.AuthTransactionRequest;
import com.genfare.cloud.model.Iso8583Response;
import com.genfare.cloud.service.Iso8583MessageService;
import com.solab.iso8583.IsoMessage;

@WebMvcTest(AuthorizationMessageController.class)
class AuthorizationMessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Iso8583MessageService messageService;

    @MockitoBean
    private IsoMessageBuilder messageBuilder;

    @MockitoBean
    private com.genfare.cloud.exception.GlobalExceptionHandler globalExceptionHandler;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void sendIsoMessage_ValidRequest_ReturnsOk() throws Exception {
        AuthTransactionRequest request = createValidRequest();
        Iso8583Response mockResponse = createMockResponse();
        
        when(messageBuilder.buildIso8583Message(any(), any(Integer.class))).thenReturn(new IsoMessage());
        when(messageService.transmitMessage(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/iso/send-authorization-transaction")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void sendIsoMessage_InvalidRequest_ReturnsBadRequest() throws Exception {
        AuthTransactionRequest request = new AuthTransactionRequest();

        mockMvc.perform(post("/api/iso/send-authorization-transaction")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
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

    private Iso8583Response createMockResponse() {
        Iso8583Response response = new Iso8583Response();
        response.setMti("0110");
        response.setDe039("00");
        return response;
    }
}
