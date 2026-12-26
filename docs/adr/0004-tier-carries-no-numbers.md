# 0004. Membership tier carries no numbers

- Status: accepted
- Date: 2026-12-26

## Context

`member` owns who someone is. `lending` owns borrowing policy (how many books, how
long). If `MembershipTier` carried loan limits or period days, `member` would own
lending rules, and changing a policy would touch identity.

## Decision

`MembershipTier` is a **label only** (`STANDARD`, `PREMIUM`). Loan limits and period
days live in `lending` (`LendingPolicies`, `LoanLimitRule`, `TieredLoanPeriodPolicy`).

Lending projects a member as `Borrower` (id, email, tier) through `MemberDirectory`.
It does not import `member.domain.Member`.

## Consequences

- `member` can change registration fields without touching loan math.
- A new tier still needs a row in lending's maps; that is lending's job.
- The member API may expose `tier`; it must not expose `maxLoans` or `loanDays`.
