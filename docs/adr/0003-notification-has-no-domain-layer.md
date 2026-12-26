# 0003. `notification` has no domain layer; contracts live in `shared`

- Status: accepted
- Date: 2026-12-26

## Context

Notifications have no business rules. They listen to lending events and enqueue a
message. Applying the full hexagon (domain, ports, adapters) to that would be ceremony.

If the gateway port lived in `notification`, any module that wanted to enqueue would
depend on `notification`. If the listener lived in `shared`, `shared` would depend on
`lending` and reverse the graph.

## Decision

- `NotificationGateway`, `NotificationMessage`, and `NotificationError` live in
  **`shared`**.
- The **`notification` module** stays thin: `LoanNotificationListener` plus adapters
  (`LoggingNotificationGateway`, Rabbit publisher, optional Mailpit/SMTP consumer).
- The module depends on `shared` and `lending :: events` only. No `domain/` package.

## Consequences

- Adding a second listener does not require changing `lending`.
- There is no notification domain to unit-test in isolation; tests cover mapping,
  enqueue failure, and Rabbit/Mailpit adapters.
- Do not grow a notification aggregate, policy layer, or HTTP API unless the rules
  actually appear.
