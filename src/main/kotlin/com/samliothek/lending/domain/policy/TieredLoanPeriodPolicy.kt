package com.samliothek.lending.domain.policy

import com.samliothek.lending.domain.Borrower
import com.samliothek.shared.MembershipTier
import java.time.LocalDate

class TieredLoanPeriodPolicy(
    private val days: Map<MembershipTier, Long>,
) : LoanPeriodPolicy {
    override fun dueDateFor(
        borrower: Borrower,
        from: LocalDate,
    ): LocalDate {
        val periodDays =
            days[borrower.tier]
                ?: error("No loan period configured for tier ${borrower.tier}")
        return from.plusDays(periodDays)
    }
}
