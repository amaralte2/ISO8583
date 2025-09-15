package com.genfare.cloud.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import com.genfare.cloud.exception.TransactionException;
import com.genfare.cloud.model.Iso8583Response;
import com.genfare.cloud.service.TransactionStorageService;
import com.genfare.cloud.util.MessageDecoder;
import com.genfare.cloud.util.MessageEncoder;
import com.solab.iso8583.IsoMessage;

@ExtendWith(MockitoExtension.class)
class Iso8583MessageServiceTest {

	@Mock
	private RestTemplate restTemplate;

	@Mock
	private MessageEncoder messageEncoder;

	@Mock
	private MessageDecoder messageDecoder;

	@Mock
	private TransactionStorageService storageService;

	@InjectMocks
	private Iso8583MessageService service;

	@Test
	void sendAuthorizationRequest_Success_ReturnsResponse() throws Exception {
		ReflectionTestUtils.setField(service, "transactionUrl", "http://test.com");
		ReflectionTestUtils.setField(service, "worldpayHost", "test.com");
		ReflectionTestUtils.setField(service, "authId", "auth123");
		ReflectionTestUtils.setField(service, "isUseASCIIPrefix", true);

		IsoMessage message = new IsoMessage();
		Iso8583Response mockResponse = createMockResponse();

		when(messageEncoder.encodeIsoMessageForTransmission(any(), eq(true))).thenReturn("encoded");
		when(storageService.saveRequest(any(), any())).thenReturn("correlation-id");
		when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
				.thenReturn(new ResponseEntity<>("SUCCESS", HttpStatus.OK));
		when(messageDecoder.parseResponse(any())).thenReturn(mockResponse);

		Iso8583Response result = service.transmitMessage(message);

		assertEquals(mockResponse, result);
	}

	@Test
	void sendAuthorizationRequest_Failure_ThrowsException() throws Exception {
		ReflectionTestUtils.setField(service, "transactionUrl", "http://test.com");
		ReflectionTestUtils.setField(service, "worldpayHost", "test.com");
		ReflectionTestUtils.setField(service, "authId", "auth123");
		ReflectionTestUtils.setField(service, "isUseASCIIPrefix", true);

		IsoMessage message = new IsoMessage();
		when(messageEncoder.encodeIsoMessageForTransmission(any(), eq(true))).thenReturn("encoded");
		when(storageService.saveRequest(any(), any())).thenReturn("correlation-id");
		when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
				.thenReturn(new ResponseEntity<>("ERROR", HttpStatus.BAD_REQUEST));

		assertThrows(TransactionException.class, () -> service.transmitMessage(message));
	}

	private Iso8583Response createMockResponse() {
		Iso8583Response response = new Iso8583Response();
		response.setMti("0110");
		response.setDe039("00");
		return response;
	}
}
