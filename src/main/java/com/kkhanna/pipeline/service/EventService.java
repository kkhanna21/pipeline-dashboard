package com.kkhanna.pipeline.service;

import com.kkhanna.pipeline.model.Event;
import com.kkhanna.pipeline.model.PipelineRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository repository;
    private final Map<String, PipelineRule> pipelineRules;

    public Event ingest(String source, String eventType, String payload) {
        Event event = new Event(source, eventType, payload);
        Event saved = repository.save(event);
        processAsync(saved.getId());
        return saved;
    }

    @Async
    public void processAsync(Long eventId) {
        Event event = repository.findById(eventId).orElseThrow();
        event.setStatus("PROCESSING");
        repository.save(event);

        try {
            PipelineRule rule = pipelineRules.get(event.getEventType());

            if (rule == null) {
                // unknown event type — still process but flag it
                log.warn("No rule found for eventType={}, using defaults", event.getEventType());
            }

            // TODO: implement actual transform logic based on rule.getTransformStrategy()
            // For now just simulating processing time
            int delay = rule != null ? rule.getProcessingDelayMs() : 500;
            Thread.sleep(delay);

            // TODO: add validation logic if rule.isRequiresValidation()

            event.setStatus("PROCESSED");
            event.setProcessedAt(Instant.now());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            event.setStatus("FAILED");
            event.setErrorMessage("Processing interrupted");
        } catch (Exception e) {
            log.error("Failed to process event id={}", eventId, e);
            event.setStatus("FAILED");
            event.setErrorMessage(e.getMessage());
        }

        repository.save(event);
    }

    public List<Event> getRecent() {
        return repository.findTop50ByOrderByReceivedAtDesc();
    }

    public Map<String, Long> getStats() {
        Map<String, Long> stats = new HashMap<>(Map.of(
                "RECEIVED", 0L, "PROCESSING", 0L, "PROCESSED", 0L, "FAILED", 0L
        ));
        repository.countByStatus().forEach(row -> stats.put((String) row[0], (Long) row[1]));
        return stats;
    }
}
