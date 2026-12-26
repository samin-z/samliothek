# 0008. Modulith outbox + RabbitMQ for notifications

- Status: accepted
- Date: 2026-12-26

## Context

Checkout/return must succeed even if mail or RabbitMQ is down. Publishing an event
*after* commit without an outbox can lose the notification if the JVM dies. Calling
Rabbit inside the loan transaction would let a broker outage roll back a loan.

## Decision

Two layers:

1. **In-process:** `lending` publishes `CopyCheckedOut` / `CopyReturned` in the same
   transaction as the loan write. Modulith persists the publication in the JDBC
   outbox. `@ApplicationModuleListener` runs **after commit**, asynchronously.
2. **External:** the listener maps the event to `NotificationMessage` and calls
   `NotificationGateway`. The Rabbit adapter enqueues; an optional consumer sends
   mail (Mailpit locally). If enqueue fails, the listener throws so Modulith retries.
   The loan stays committed.

Default profile uses the logging stub (`!rabbit`). Real broker: `spring.profiles.active=rabbit`.

## Consequences

- Checkout HTTP latency does not include Rabbit or SMTP.
- Incomplete publications are queryable in `event_publication`.
- Moving `events.publish` outside the transaction would break the outbox.
- Kafka is out of scope; this volume does not need it.
