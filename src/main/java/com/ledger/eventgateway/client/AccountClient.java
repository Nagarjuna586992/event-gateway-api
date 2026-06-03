package com.ledger.eventgateway.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@FeignClient(
        name = "accountClient",
        url = "${account-service.url}",
        configuration = FeignConfiguration.class
)
public interface AccountClient {

    @PostMapping(path = "/accounts/{accountId}/transactions",
            consumes = "application/json", produces = "application/json")
    @CircuitBreaker(name = "accountService", fallbackMethod = "fallbackApply")
    ApplyTransactionResponse applyTransaction(
            @RequestHeader("X-Trace-Id") String traceId,
            @PathVariable("accountId") String accountId,
            @RequestBody ApplyTransactionRequest request
    );

    // Fallback signature must match + Throwable at the end
    default ApplyTransactionResponse fallbackApply(String traceId, String accountId, ApplyTransactionRequest request, Throwable t) {
        // Indicate service unavailable; Event Gateway will map to 503
        return new ApplyTransactionResponse(request.transactionId(), accountId, null, OffsetDateTime.now(), "unavailable");
    }

    record ApplyTransactionRequest(
            String transactionId,
            String type,
            BigDecimal amount,
            String currency,
            OffsetDateTime eventTimestamp,
            String idempotencyKey
    ) {}

    record ApplyTransactionResponse(
            String transactionId,
            String accountId,
            BigDecimal newBalance,
            OffsetDateTime appliedAt,
            String status // applied | duplicate | unavailable
    ) {}
}

