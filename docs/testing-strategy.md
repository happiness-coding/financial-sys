# Testing Strategy

## Context

This system receives ISO 20022 payment messages such as `pacs.008` and `pacs.009` from core banking, performs internal workflow checks, and later submits approved instructions to blockchain infrastructure.

The test design should prove four things:

- banking messages are accepted, validated, and correlated correctly
- domain rules are deterministic and isolated from frameworks
- module boundaries are enforced
- external infrastructure behavior is verified with production-like dependencies

## Test Layers

### Unit Tests

Scope:

- domain model invariants
- value objects
- application handlers
- request mapping where useful

Recommended stack:

- JUnit Jupiter
- AssertJ
- Mockito only where a fake would be noisy
- XMLUnit for ISO 20022 XML assertions

Examples:

- `CoreBankPaymentInstruction` rejects blank `rawMessage`
- `SubmitPaymentInstructionHandler` saves the instruction and publishes `PaymentInstructionReceivedEvent`
- API controller maps `pacs.008` and `pacs.009` requests to the application command

### Slice Tests

Scope:

- web layer request validation and response shape
- persistence adapter behavior
- XML parser/validator behavior

Recommended stack:

- Spring MVC test for controllers
- Spring Boot test slices where they add value
- XML schema validation tests for ISO 20022 messages

### Repository-Level Integration Tests

Scope:

- Spring application context
- module wiring
- API flow across modules
- transaction and persistence behavior
- event publication and consumption

Recommended stack:

- Spring Boot `@SpringBootTest`
- Testcontainers
- Awaitility for asynchronous event assertions
- RestAssured or Spring `WebTestClient` for HTTP API tests
- ArchUnit for architecture rules before adopting Spring Modulith

Initial containers:

- PostgreSQL for workflow and payment instruction persistence
- Kafka or RabbitMQ only after event delivery moves out of in-process Spring events
- Blockchain node container when the blockchain adapter exists

### Component Integration Tests

Scope:

- application plus real infrastructure containers
- no mocks for database, broker, or blockchain adapter
- mocked upstream/downstream only at network boundaries

Recommended stack:

- Testcontainers PostgreSQL
- Testcontainers Kafka or RabbitMQ
- WireMock for core banking callbacks or external HTTP systems
- Local blockchain devnet container matching the target chain technology

### Contract Tests

Scope:

- core banking request contract
- blockchain submission adapter contract
- callback/status notification contract

Recommended stack:

- Pact for provider/consumer HTTP contracts
- JSON Schema or OpenAPI validation for REST APIs
- ISO 20022 XSD validation for XML payloads

## Testcontainers Recommendation

Use Testcontainers for integration and component tests. Do not use embedded databases for this class of application.

Recommended baseline:

```text
JUnit Jupiter
Spring Boot Test
Testcontainers PostgreSQL
Awaitility
RestAssured or WebTestClient
ArchUnit
XMLUnit
WireMock
```

Use containers when the behavior depends on infrastructure semantics:

- database transactions, constraints, indexes, locks, migrations
- broker delivery, retry, dead-letter behavior
- blockchain RPC calls and transaction receipts
- idempotency under duplicate message delivery

Keep pure domain tests container-free.

## Spring Modulith Position

Current requirement says to design for Spring Modulith but not apply it yet.

Before adopting Spring Modulith:

- use package structure and Gradle modules to keep boundaries clear
- use ArchUnit to enforce dependency direction
- use Spring events through the local `DomainEventPublisher`
- keep module contracts as commands, queries, and domain events

When Spring Modulith is approved:

- replace ArchUnit boundary tests with `ApplicationModules.verify()` where appropriate
- add `@ApplicationModuleTest` for module-level integration
- use Modulith event publication testing for cross-module flows
- generate architecture documentation from the discovered module model

## Priority Test Scenarios

1. Accept valid `pacs.008` from core banking and return `202 Accepted` with workflow id.
2. Accept valid `pacs.009` from core banking and return `202 Accepted` with workflow id.
3. Reject unsupported or malformed message types.
4. Reject invalid XML against the selected ISO 20022 schema.
5. Preserve `X-Correlation-Id` from request to logs and domain events.
6. Enforce idempotency by `messageId` and core-bank identity.
7. Persist payment instruction status transitions.
8. Publish an internal event after acceptance.
9. Submit a processed instruction to blockchain adapter and persist transaction hash.
10. Retry recoverable blockchain submission failures without duplicating accepted instructions.

