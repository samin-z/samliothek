# 0007. Spring `ProblemDetail` (RFC 9457)

- Status: accepted
- Date: 2026-12-26

## Context

API errors need a stable machine-readable shape. Zalando `problem-spring-web` is in
maintenance mode because Spring Framework now implements RFC 9457 (`ProblemDetail`).

## Decision

Use **Spring's `ProblemDetail`**, not the Zalando library. Keep Zalando-style
conventions:

- `application/problem+json`
- typed `type` URIs (`https://samliothek.dev/errors/…`)
- one advice per module
- helpers in `shared`

Domain failures map through each module's error mapper. Validation failures use the
same shape.

## Consequences

- Clients parse one error format for 4xx/5xx.
- We do not add `problem-spring-web`.
- A synchronous path that must report a down notification queue can still return
  `503` / `queue-unavailable`; checkout itself never fails because the queue is down
  (see [0008](0008-modulith-outbox-and-rabbitmq.md)).
