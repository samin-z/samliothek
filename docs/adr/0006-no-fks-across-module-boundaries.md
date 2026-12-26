# 0006. No foreign keys across module boundaries

- Status: accepted
- Date: 2026-12-26

## Context

`loans` stores `copy_id` and `member_id`. A foreign key from `loans` to `copies` or
`members` would couple modules in the schema: catalog could not evolve `copies`
without a lending migration, and a future split would drag the FK with it.

Inside a module, FKs are fine (`copies.book_id` → `books.id`).

## Decision

**No FKs from `loans` to `copies` or `members`.** The application checks that the
member and copy exist (`MemberDirectory`, `CopyRegistry`). Uniqueness that *is*
lending's job stays in lending: at most one active loan per copy
(`idx_loans_copy_active`).

## Consequences

- The database will accept a loan row whose copy/member UUID is unknown. Use cases
  must not insert that row.
- Module extraction does not require dropping cross-schema FKs later.
- Referential integrity reports that join `loans` to `members` are application-level.
