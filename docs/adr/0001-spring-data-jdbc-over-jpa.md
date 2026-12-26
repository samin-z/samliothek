# 0001. Spring Data JDBC over JPA

- Status: accepted
- Date: 2026-12-26

## Context

The domain is meant to stay free of persistence. JPA fights that:

- Lazy loading wants proxies, so Kotlin classes must be open (`all-open` / `no-arg`).
- `data class` + `@Entity` makes generated `equals`/`hashCode` unsafe around nullable ids.
- Dirty checking hides *when* a save happens.

## Decision

Use **Spring Data JDBC**, not JPA. Aggregates are loaded, changed in the domain, and
explicitly `save`d. Mapping between domain types and records lives in adapters
(`toRecord` / `toDomain`). Schema is owned by Flyway SQL, not by entity annotations.

## Consequences

- Domain types stay plain Kotlin (`Loan`, `Copy`, `Member`) with no `@Table` / `@Entity`.
- Adapters do the mapping boilerplate. That is accepted cost.
- Features that depend on JPA (lazy graphs, cascading, dirty checking) are out of scope.
