package com.samliothek.lending.domain

import com.samliothek.shared.Barcode
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId

sealed interface LendingError {
    data class CopyNotFound(
        val barcode: Barcode,
    ) : LendingError

    data class CopyNotAvailable(
        val barcode: Barcode,
    ) : LendingError

    data class MemberNotFound(
        val id: MemberId,
    ) : LendingError

    data class LoanLimitReached(
        val limit: Int,
    ) : LendingError

    data object HasOverdueLoans : LendingError

    data class LoanNotFound(
        val id: LoanId,
    ) : LendingError

    data class AlreadyReturned(
        val id: LoanId,
    ) : LendingError
}
