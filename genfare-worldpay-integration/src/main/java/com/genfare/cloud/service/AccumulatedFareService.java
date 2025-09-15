package com.genfare.cloud.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.genfare.cloud.entity.Transaction;
import com.genfare.cloud.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccumulatedFareService {

	private final TransactionRepository transactionRepository;

	public long getTodaysTotalAmount(String pan) {
		LocalDate today = LocalDate.now();
		List<Transaction> successfulAuths = transactionRepository
				.findSuccessfulAuthorizationsForDateAndPan(today.atStartOfDay(), today.atTime(LocalTime.MAX), pan);
		return successfulAuths.stream().mapToLong(Transaction::getAmount).sum();
	}
}
