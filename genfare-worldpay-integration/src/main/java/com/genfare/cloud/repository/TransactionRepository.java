package com.genfare.cloud.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.genfare.cloud.entity.Transaction;
import com.genfare.cloud.enums.AuthStatus;
import com.genfare.cloud.enums.CaptureStatus;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	List<Transaction> findByCorrelationIdOrderByCreatedAt(String correlationId);

	@Query("SELECT t FROM Transaction t WHERE t.messageType = 'RESPONSE' AND t.mti = '0110' "
			+ "AND t.responseCode = '00' AND t.pan = :pan AND t.createdAt BETWEEN :startDate AND :endDate")
	List<Transaction> findSuccessfulAuthorizationsForDateAndPan(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate, @Param("pan") String pan);

	@Modifying
	@Query("UPDATE Transaction t SET t.authStatus = :status WHERE t.correlationId = :correlationId")
	void updateAuthStatusByCorrelationId(@Param("correlationId") String correlationId,
			@Param("status") AuthStatus status);

	@Modifying
	@Query("UPDATE Transaction t SET t.captureStatus = :status WHERE t.correlationId = :correlationId")
	void updateCaptureStatusByCorrelationId(@Param("correlationId") String correlationId,
			@Param("status") CaptureStatus status);

	@Query("SELECT t FROM Transaction t WHERE t.correlationId = :correlationId AND t.messageType = 'REQUEST'")
	Optional<Transaction> findRequestByCorrelationId(@Param("correlationId") String correlationId);
}
