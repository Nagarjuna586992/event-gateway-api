package com.ledger.eventgateway.service;

import com.ledger.eventgateway.api.dto.RecordView;
import com.ledger.eventgateway.api.dto.EventResponse;
import com.ledger.eventgateway.api.dto.EventRequest;
import com.ledger.eventgateway.client.AccountClient;
import com.ledger.eventgateway.entity.EventEntity;
import com.ledger.eventgateway.repo.EventRepository;
import com.ledger.eventgateway.util.AccountUnavailableException;
import com.ledger.eventgateway.util.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private  EventRepository eventRepository;
    private  AccountClient accountClient;

    @Transactional
    public EventResponse submit(EventRequest req) {
        // Idempotency by eventId
        var existing = eventRepository.findByEventId(req.eventId());
        if (existing.isPresent()) {
            return EventResponse.builder()
                    .eventId(req.eventId())
                    .accountId(req.accountId())
                    .status("duplicate")
                    .newBalance(null)
                    .processedAt(existing.get().getCreatedAt())
                    .build();
        }

        var entity = EventEntity.builder()
                .eventId(req.eventId())
                .accountId(req.accountId())
                .type(req.type())
                .amount(req.amount())
                .currency(req.currency())
                .eventTimestamp(req.eventTimestamp())
                .metadata(req.metadata() == null ? null : req.metadata().toString())
                .build();
        entity = eventRepository.saveAndFlush(entity);

        var traceId = MDC.get("traceId");
        var applyResp = accountClient.applyTransaction(
                traceId,
                req.accountId(),
                new AccountClient.ApplyTransactionRequest(
                        req.eventId(),
                        req.type(),
                        req.amount(),
                        req.currency(),
                        req.eventTimestamp(),
                        req.eventId()
                )
        );

        if ("unavailable".equalsIgnoreCase(applyResp.status())) {
            // keep event persisted, but surface 503 to client
            throw new AccountUnavailableException("Account Service is unavailable");
        }

        return EventResponse.builder()
                .eventId(req.eventId())
                .accountId(req.accountId())
                .status(applyResp.status().equals("duplicate") ? "duplicate" : "processed")
                .newBalance(applyResp.newBalance())
                .processedAt(OffsetDateTime.now())
                .build();
    }

    @Transactional(readOnly = true)
    public RecordView getById(String id) {
        var e = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        return new RecordView(
                e.getId(), e.getEventId(), e.getAccountId(), e.getType(), e.getAmount(),
                e.getCurrency(), e.getEventTimestamp(), e.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<RecordView> listByAccount(String accountId) {
        return eventRepository.findByAccountIdOrderByEventTimestampDesc(accountId)
                .stream()
                .map(e -> new RecordView(
                        e.getId(), e.getEventId(), e.getAccountId(), e.getType(), e.getAmount(),
                        e.getCurrency(), e.getEventTimestamp(), e.getCreatedAt()))
                .toList();
    }
}
