package com.ledger.eventgateway.repo;

import com.ledger.eventgateway.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<EventEntity, String> {
    Optional<EventEntity> findByEventId(String eventId);
    List<EventEntity> findByAccountIdOrderByEventTimestampDesc(String accountId);
}
