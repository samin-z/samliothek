package com.samliothek.lending.domain.policy

import com.samliothek.lending.domain.LendingError
import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success

class NoOverdueLoansRule : BorrowingRule {
    override fun check(context: BorrowingContext): Outcome<LendingError, Unit> =
        if (context.activeLoans.any { it.isOverdueOn(context.today) }) {
            Failure(LendingError.HasOverdueLoans)
        } else {
            Success(Unit)
        }
}
