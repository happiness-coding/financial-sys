# GEMINI.md

## Role

You are assisting with the `apps-workflow-manager` repository. Treat this as an enterprise financial workflow system.

## Architectural rules

1. Keep modules business-oriented, not technical-layer-oriented.
2. Do not put business logic in controllers.
3. Do not put business rules in persistence classes.
4. Keep domain model free from Spring and JPA annotations where possible.
5. Use events for module-to-module communication.
6. Do not introduce direct module service calls unless explicitly approved.
7. Do not add full CQRS, event sourcing, Kafka, or microservices without an architecture decision record.
8. All logs must include correlation ID through MDC.
9. Domain events must include event ID, correlation ID, and occurred-at timestamp.
10. Never log secrets or sensitive financial payloads.

## Package purpose

- `web`: REST controllers and request/response mapping.
- `application`: commands, queries, handlers, transaction orchestration.
- `domain`: entities, value objects, domain events, repository interfaces, domain services.
- `infrastructure`: persistence, event adapters, configuration.

## Coding style

- Prefer explicit names over generic `Manager` or `Processor`.
- Prefer small handlers over giant services.
- Prefer value objects for financial concepts.
- Prefer tests for domain invariants first.
- Keep module dependencies intentional.
