# pipeline-dashboard

<!-- Write this yourself — explain WHY you built it, what problem it solves,
     and any design decisions you made. That's what hiring managers actually read. -->

## What it does

<!-- 2-3 sentences in your own words -->

## Architecture

<!-- Quick diagram or description of the flow:
     HTTP request → EventController → EventService → async processing → DB
     Frontend polls /api/events every 2.5s for the live feed -->

## Tech

- Java 17, Spring Boot 3.2
- H2 (in-memory, swap for Postgres in prod)
- Vanilla JS frontend, no framework
- Config-driven processing rules via `pipeline-rules.json`

## Running locally

```bash
./mvnw spring-boot:run
# open http://localhost:8080
```

## Deploy

<!-- Add Railway / Render deploy instructions once you have a live URL -->

## What I'd add next

<!-- This section matters — shows engineering thinking:
     - Kafka integration for durable event queuing
     - Persistent DB (Postgres)
     - Auth
     - Metrics endpoint wired to a Grafana dashboard -->
