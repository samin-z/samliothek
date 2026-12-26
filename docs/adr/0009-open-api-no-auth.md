# 0009. Open API, no authentication

- Status: accepted
- Date: 2026-12-26

## Context

Samliothek is a small lending demo. Authentication, authorisation, and users-vs-members
are listed as out of scope in PROJECT.md §1.

## Decision

**No Spring Security on the classpath.** OpenAPI / Swagger UI is public. Anyone who
can reach the process can call `/api/**`.

## Consequences

- Local demos and tests stay simple.
- This is not a production security posture. Adding auth is a new decision, not a
  silent patch to controllers.
- Do not invent a `user` aggregate to paper over this.
