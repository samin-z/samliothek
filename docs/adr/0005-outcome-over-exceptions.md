# 0005. `Outcome` over exceptions for domain errors

- Status: accepted
- Date: 2026-12-26

## Context

Checkout and return fail for expected reasons: member not found, copy unavailable,
loan limit, overdue, already returned. Throwing for those mixes control flow with
bugs and hides failure from the type of the use case.

## Decision

Domain and use-case APIs return `Outcome<Error, Value>`. Sealed error types
(`LendingError`, `CatalogError`, `MemberError`, `NotificationError`) name the failure.
HTTP adapters map those to RFC 9457 `ProblemDetail`. Unexpected infrastructure
failures may still throw.

## Consequences

- Callers must handle success and failure; ignoring a result is a compile-time smell.
- Tests assert on `Outcome.Failure` instead of catching exceptions.
- Do not wrap every JDBC blip in `Outcome`; that layer stays exceptions + translation.
