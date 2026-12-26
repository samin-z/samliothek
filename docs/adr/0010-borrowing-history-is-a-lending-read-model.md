# 0010. Borrowing history is a lending read model

- Status: accepted
- Date: 2026-12-26

## Context

Members need a view of past and current loans (`GET /api/members/{id}/history`).
That is not a new business aggregate. `GET /api/loans?memberId=&activeOnly=false` is
the operational list; history is the member-centric overview, including whether a
loan was overdue.

## Decision

History lives in **`lending`**. The HTTP path is member-centric by design, but the
read model queries the `loans` table and returns DTOs (`BorrowingHistoryEntry`), not
a `History` aggregate.

`wasOverdue` is true when return (or today, if still out) is after `dueOn`.

## Consequences

- `member` does not grow a history table or service.
- Changing loan fields may change the history DTO; that mapping stays in lending's
  web adapter.
- Empty history for a member with no loans is success with `items: []`, not 404.
