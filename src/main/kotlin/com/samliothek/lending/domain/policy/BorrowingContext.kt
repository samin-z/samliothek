package com.samliothek.lending.domain.policy

import com.samliothek.lending.domain.Borrower
import com.samliothek.lending.domain.Loan
import java.time.LocalDate

data class BorrowingContext(
    val borrower: Borrower,
    val activeLoans: List<Loan>,
    val today: LocalDate,
)
