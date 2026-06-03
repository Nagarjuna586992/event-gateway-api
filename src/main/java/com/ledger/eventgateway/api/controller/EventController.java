package com.ledger.eventgateway.api.controller;

import com.ledger.eventgateway.api.dto.RecordView;
import com.ledger.eventgateway.api.dto.EventResponse;
import com.ledger.eventgateway.api.dto.EventRequest;
import com.ledger.eventgateway.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class EventController {

    private  EventService service;

    @PostMapping("/events")
    public ResponseEntity<EventResponse> create(@Valid @RequestBody EventRequest req) {
        return ResponseEntity.ok(service.submit(req));
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<RecordView> get(@PathVariable String id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping(value = "/events")
    public ResponseEntity<List<RecordView>> list(@RequestParam("account") String accountId) {
        return ResponseEntity.ok(service.listByAccount(accountId));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
