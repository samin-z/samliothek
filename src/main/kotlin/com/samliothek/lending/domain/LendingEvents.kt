package com.samliothek.lending.domain

import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import java.time.Instant
import java.time.LocalDate

data class CopyCheckedOut(
    val loanId: LoanId,
    val memberId: MemberId,
    val copyId: CopyId,
    val dueOn: LocalDate,
)

data class CopyReturned(
    val loanId: LoanId,
    val memberId: MemberId,
    val copyId: CopyId,
    val returnedAt: Instant,
    val wasOverdue: Boolean,
)
