package com.samliothek.lending.application.port.`in`

import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success
import com.samliothek.shared.ValidationError
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import java.time.Instant
import java.time.LocalDate

@ConsistentCopyVisibility
data class GetBorrowingHistoryQuery private constructor(
    val memberId: MemberId,
    val page: Int,
    val size: Int,
) {
    companion object {
        const val DEFAULT_PAGE = 1
        const val DEFAULT_SIZE = 20
        const val MIN_PAGE_SIZE = 1
        const val MAX_PAGE_SIZE = 100

        fun of(
            memberId: MemberId,
            page: Int = DEFAULT_PAGE,
            size: Int = DEFAULT_SIZE,
        ): Outcome<ValidationError, GetBorrowingHistoryQuery> {
            if (page < 1) {
                return Failure(ValidationError("page must be >= 1"))
            }
            if (size < MIN_PAGE_SIZE || size > MAX_PAGE_SIZE) {
                return Failure(
                    ValidationError("size must be between $MIN_PAGE_SIZE and $MAX_PAGE_SIZE"),
                )
            }
            return Success(GetBorrowingHistoryQuery(memberId = memberId, page = page, size = size))
        }
    }
}

/** Member-centric borrowing overview — not the Loan aggregate. */
data class BorrowingHistoryEntry(
    val loanId: LoanId,
    val copyId: CopyId,
    val checkedOutAt: Instant,
    val dueOn: LocalDate,
    val returnedAt: Instant?,
    val wasOverdue: Boolean,
)

data class BorrowingHistoryPage(
    val items: List<BorrowingHistoryEntry>,
    val page: Int,
    val size: Int,
)

fun interface GetBorrowingHistoryUseCase {
    fun history(query: GetBorrowingHistoryQuery): BorrowingHistoryPage
}
