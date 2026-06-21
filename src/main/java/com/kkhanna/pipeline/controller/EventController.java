package com.kkhanna.pipeline.controller;

import com.kkhanna.pipeline.model.Event;
import com.kkhanna.pipeline.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@CrossOrigin  // fine for a demo, lock this down in prod
public class EventController {

    private final EventService eventService;

    // POST /api/events
    // Body: { "source": "product-service", "eventType": "product.update", "payload": "{...}" }
    @PostMapping
    public ResponseEntity<Event> ingest(@RequestBody Map<String, String> body) {
        String source    = body.get("source");
        String eventType = body.get("eventType");
        String payload   = body.get("payload");

        if (source == null || eventType == null || payload == null) {
            return ResponseEntity.badRequest().build();
        }

        Event event = eventService.ingest(source, eventType, payload);
        return ResponseEntity.accepted().body(event);
    }

    // GET /api/events — last 50 events for the dashboard feed
    @GetMapping
    public List<Event> getRecent() {
        return eventService.getRecent();
    }

    // GET /api/events/stats — counts by status (RECEIVED / PROCESSING / PROCESSED / FAILED)
    // TODO: wire up once EventService.getStats() is implemented
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        return ResponseEntity.ok(eventService.getStats());
    }
}
