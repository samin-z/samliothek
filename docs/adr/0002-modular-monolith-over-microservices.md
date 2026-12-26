# 0002. Modular monolith over microservices

- Status: accepted
- Date: 2026-12-26

## Context

The system has a few bounded contexts (`catalog`, `member`, `lending`, `notification`)
and a small API. Splitting them into services would add network, deployment, and
consistency cost without a driver.

## Decision

Ship **one deployable** Spring Boot app. Spring Modulith enforces module boundaries
(`ApplicationModules.verify()`): nested packages are internal; other modules may use
only named interfaces (`catalog :: api`, `member :: api`, `lending :: events`).

Allowed graph:

```
notification → lending → shared
catalog ───────────────► shared
member ────────────────► shared
```

`lending` talks to catalog/member through its own ports (`CopyRegistry`,
`MemberDirectory`), implemented by adapters in `lending`.

## Consequences

- Boundaries are a failing test, not a wiki page.
- Extracting a module later stays possible because internals are already hidden.
- We do not run multiple services, message-bus sagas across processes, or per-module
  databases.
