package com.samliothek.lending.domain.policy

import com.samliothek.lending.domain.Borrower
import java.time.LocalDate

fun interface LoanPeriodPolicy {
    fun dueDateFor(
        borrower: Borrower,
        from: LocalDate,
    ): LocalDate
}
