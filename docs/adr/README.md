# Architecture Decision Records

These record *why* Samliothek is built this way. If a later change would reverse one of
them, update the ADR — do not silently "fix" the decision.

| # | Decision |
| --- | --- |
| [0001](0001-spring-data-jdbc-over-jpa.md) | Spring Data JDBC over JPA |
| [0002](0002-modular-monolith-over-microservices.md) | Modular monolith over microservices |
| [0003](0003-notification-has-no-domain-layer.md) | `notification` has no domain layer; contracts live in `shared` |
| [0004](0004-tier-carries-no-numbers.md) | Membership tier carries no numbers |
| [0005](0005-outcome-over-exceptions.md) | `Outcome` over exceptions for domain errors |
| [0006](0006-no-fks-across-module-boundaries.md) | No foreign keys across module boundaries |
| [0007](0007-problem-detail-rfc-9457.md) | Spring `ProblemDetail` (RFC 9457) |
| [0008](0008-modulith-outbox-and-rabbitmq.md) | Modulith outbox + RabbitMQ for notifications |
| [0009](0009-open-api-no-auth.md) | Open API, no authentication |
| [0010](0010-borrowing-history-is-a-lending-read-model.md) | Borrowing history is a lending read model |

Source list: [PROJECT.md §13](../../PROJECT.md).
