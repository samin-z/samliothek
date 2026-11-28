package com.samliothek.lending.domain.policy

import com.samliothek.lending.domain.LendingError
import com.samliothek.shared.Outcome

fun interface BorrowingRule {
    fun check(context: BorrowingContext): Outcome<LendingError, Unit>
}
