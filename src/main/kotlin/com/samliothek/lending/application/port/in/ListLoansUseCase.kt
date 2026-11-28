package com.samliothek.lending.application.port.`in`

import com.samliothek.lending.domain.Loan
import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success
import com.samliothek.shared.ValidationError
import com.samliothek.shared.ids.MemberId

@ConsistentCopyVisibility
data class ListLoansQuery private constructor(
    val memberId: MemberId?,
    val activeOnly: Boolean,
    val page: Int,
    val size: Int,
) {
    companion object {
        const val DEFAULT_PAGE = 1
        const val DEFAULT_SIZE = 20
        const val MIN_PAGE_SIZE = 1
        const val MAX_PAGE_SIZE = 100

        fun of(
            memberId: MemberId? = null,
            activeOnly: Boolean = true,
            page: Int = DEFAULT_PAGE,
            size: Int = DEFAULT_SIZE,
        ): Outcome<ValidationError, ListLoansQuery> {
            if (page < 1) {
                return Failure(ValidationError("page must be >= 1"))
            }
            if (size < MIN_PAGE_SIZE || size > MAX_PAGE_SIZE) {
                return Failure(
                    ValidationError("size must be between $MIN_PAGE_SIZE and $MAX_PAGE_SIZE"),
                )
            }
            return Success(
                ListLoansQuery(
                    memberId = memberId,
                    activeOnly = activeOnly,
                    page = page,
                    size = size,
                ),
            )
        }
    }
}

data class LoanPage(
    val items: List<Loan>,
    val page: Int,
    val size: Int,
)

fun interface ListLoansUseCase {
    fun list(query: ListLoansQuery): LoanPage
}
