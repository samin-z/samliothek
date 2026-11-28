package com.samliothek.lending.domain.policy

import com.samliothek.lending.domain.LendingError
import com.samliothek.shared.MembershipTier
import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success

class LoanLimitRule(
    private val limits: Map<MembershipTier, Int>,
) : BorrowingRule {
    override fun check(context: BorrowingContext): Outcome<LendingError, Unit> {
        val limit =
            limits[context.borrower.tier]
                ?: error("No loan limit configured for tier ${context.borrower.tier}")
        return if (context.activeLoans.size >= limit) {
            Failure(LendingError.LoanLimitReached(limit))
        } else {
            Success(Unit)
        }
    }
}
