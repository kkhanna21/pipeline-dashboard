package com.kkhanna.pipeline.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@NoArgsConstructor
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String source;      // which data source sent this
    private String eventType;   // e.g. "product.update", "price.change"
    private String status;      // RECEIVED, PROCESSING, PROCESSED, FAILED

    @Column(columnDefinition = "TEXT")
    private String payload;     // raw JSON payload as string

    private String errorMessage;

    private Instant receivedAt;
    private Instant processedAt;

    public Event(String source, String eventType, String payload) {
        this.source = source;
        this.eventType = eventType;
        this.payload = payload;
        this.status = "RECEIVED";
        this.receivedAt = Instant.now();
    }
}
