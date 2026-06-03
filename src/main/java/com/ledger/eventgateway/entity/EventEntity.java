package com.ledger.eventgateway.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "events", indexes = {
        @Index(name = "ixeventsaccount", columnList = "accountId")
}, uniqueConstraints = {
        @UniqueConstraint(name = "ukeventseventid", columnNames = "eventId")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 100)
    private String eventId; // idempotency key

    @Column(nullable = false, length = 100)
    private String accountId;

    @Column(nullable = false, length = 10)
    private String type; // CREDIT/DEBIT

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private OffsetDateTime eventTimestamp;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String metadata; // JSON string

    @CreationTimestamp
    private OffsetDateTime createdAt;
}
