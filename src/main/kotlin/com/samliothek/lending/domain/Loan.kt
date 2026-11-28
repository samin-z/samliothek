package com.samliothek.lending.domain

import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import java.time.Instant
import java.time.LocalDate

data class Loan(
    val id: LoanId,
    val copyId: CopyId,
    val memberId: MemberId,
    val checkedOutAt: Instant,
    val dueOn: LocalDate,
    val returnedAt: Instant?,
) {
    val isReturned: Boolean get() = returnedAt != null

    fun isOverdueOn(today: LocalDate): Boolean = !isReturned && today.isAfter(dueOn)

    fun returnOn(at: Instant): Outcome<LendingError, Loan> =
        if (isReturned) {
            Failure(LendingError.AlreadyReturned(id))
        } else {
            Success(copy(returnedAt = at))
        }
}
