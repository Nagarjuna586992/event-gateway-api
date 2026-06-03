package com.ledger.eventgateway.api.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record RecordView(
        String id,
        String eventId,
        String accountId,
        String type,
        BigDecimal amount,
        String currency,
        OffsetDateTime eventTimestamp,
        OffsetDateTime createdAt
) {}

