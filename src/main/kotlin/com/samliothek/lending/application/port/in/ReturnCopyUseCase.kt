package com.samliothek.lending.application.port.`in`

import com.samliothek.lending.domain.LendingError
import com.samliothek.lending.domain.Loan
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.LoanId

fun interface ReturnCopyUseCase {
    fun returnCopy(loanId: LoanId): Outcome<LendingError, Loan>
}
