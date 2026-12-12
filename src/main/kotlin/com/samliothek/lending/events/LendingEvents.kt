package com.samliothek.lending.events

import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import java.time.Instant
import java.time.LocalDate

/**
 * Integration events published by lending. `recipientEmail` is snapshotted at publish
 * time so notification can enqueue without calling back into member.
 */
data class CopyCheckedOut(
    val loanId: LoanId,
    val memberId: MemberId,
    val copyId: CopyId,
    val dueOn: LocalDate,
    val recipientEmail: String,
)

data class CopyReturned(
    val loanId: LoanId,
    val memberId: MemberId,
    val copyId: CopyId,
    val returnedAt: Instant,
    val wasOverdue: Boolean,
    val recipientEmail: String,
)
