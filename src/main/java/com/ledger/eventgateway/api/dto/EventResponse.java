package com.ledger.eventgateway.api.dto;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record EventResponse(
        String eventId,
        String accountId,
        String status, // processed | duplicate
        BigDecimal newBalance,
        OffsetDateTime processedAt
) {}