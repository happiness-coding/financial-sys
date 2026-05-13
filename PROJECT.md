# Apps Workflow Manager Project Design

## Architecture choice

This repository is a Spring Boot 4, Java 21, Gradle multi-module modular monolith. It is designed for financial workflow use cases where domain logic, auditability, and module boundaries are more important than simple CRUD speed.

The initial modules are:

- `apps-common`
- `access-manager`
- `liquidity-manager`

The application is prepared for Spring Modulith so that module boundaries can be verified and modules can communicate through events.

## Module structure

Each business module follows this structure:

```text
application/
  command/
  query/
  handler/
domain/
  model/
  event/
  repository/
  service/
infrastructure/
  persistence/
  event/
  config/
web/
  controller/
```

## Why not standard three-tier only?

A classic three-tier structure is usually:

```text
controller -> service -> repository
```

This is fine for small CRUD services. In a financial workflow platform, the service layer quickly becomes too large because it accumulates validation, orchestration, business rules, persistence logic, event publishing, and integration logic.

The chosen structure separates responsibilities:

- `web`: HTTP/API concerns only.
- `application`: use-case orchestration and transaction boundary.
- `domain`: business rules, invariants, value objects, and domain events.
- `infrastructure`: database, messaging, and framework-specific implementation.

This makes business rules easier to test and protects them from framework details.

## Why no `api/` folder initially?

Modules are expected to communicate asynchronously through events, not direct Java service calls. Therefore, public service interfaces such as `AccessCommandService` are not necessary at this stage.

The public module contract is the event contract, for example:

- `PaymentInstructionReceivedEvent`
- `LiquidityReservedEvent`

If future requirements introduce synchronous module-to-module calls, an `api/` package can be added deliberately.

## Lightweight CQRS

The project separates command and query code in the application layer, but it does not use full CQRS.

This means:

- same database is allowed
- no separate read/write database initially
- no event sourcing initially
- command classes represent state-changing intent
- query classes represent read-only use cases

This gives clarity without unnecessary infrastructure complexity.

## Event-driven module communication

Modules communicate by publishing and listening to events.

Example:

```text
access-manager publishes PaymentInstructionReceivedEvent
liquidity-manager listens to PaymentInstructionReceivedEvent
```

This prevents direct dependency on another module's service or repository internals.

## Correlation ID and logging

Each incoming HTTP request receives a correlation ID.

Rules:

- If `X-Correlation-Id` exists, reuse it.
- Otherwise generate a UUID.
- Store it in SLF4J MDC.
- Return it in the response header.
- Include it in every domain event.

Logging stack:

- SLF4J
- Logback
- logstash-logback-encoder
- JSON structured logs
- async console appender

Recommended log fields:

- timestamp
- level
- service
- module
- thread
- correlationId
- eventId
- operation
- status
- message

Log code format:

```text
AWM-{MODULE}-{CATEGORY}-{CODE}
```

Examples:

- `AWM-ACCESS-AUTH-001`
- `AWM-LIQUIDITY-RESERVE-001`
- `AWM-COMMON-VALIDATION-001`

## Security logging rules

Never log:

- passwords
- tokens
- private keys
- wallet secrets
- raw credentials
- full payment payloads
- sensitive account identifiers without masking

## Future Spring Modulith usage

Spring Modulith will be used for:

- module boundary verification
- module integration testing
- event-driven communication
- event publication observability
- architecture documentation

Until Spring Modulith is approved, repository-level integration tests use standard Spring Boot testing.
