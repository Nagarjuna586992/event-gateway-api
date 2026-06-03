package com.ledger.eventgateway.api.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

@Builder
public record EventRequest(
        @NotBlank String eventId,
        @NotBlank String accountId,
        @NotBlank @Pattern(regexp = "CREDIT|DEBIT") String type,
        @NotNull @DecimalMin("0.00") BigDecimal amount,
        @NotBlank String currency,
        @NotNull OffsetDateTime eventTimestamp,
        Map<String, Object> metadata
) {}

