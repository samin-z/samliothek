package com.samliothek.lending.application.service

import com.samliothek.lending.application.port.`in`.BorrowingHistoryEntry
import com.samliothek.lending.application.port.`in`.BorrowingHistoryPage
import com.samliothek.lending.application.port.`in`.GetBorrowingHistoryQuery
import com.samliothek.lending.application.port.`in`.GetBorrowingHistoryUseCase
import com.samliothek.lending.application.port.out.LoanRepository
import com.samliothek.lending.domain.Loan
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.LocalDate

@Service
internal class GetBorrowingHistoryService(
    private val loans: LoanRepository,
    private val clock: Clock,
) : GetBorrowingHistoryUseCase {
    @Transactional(readOnly = true)
    override fun history(query: GetBorrowingHistoryQuery): BorrowingHistoryPage {
        val today = LocalDate.now(clock)
        val items =
            loans
                .find(
                    memberId = query.memberId,
                    activeOnly = false,
                    page = query.page,
                    size = query.size,
                ).map { it.toHistoryEntry(today) }
        return BorrowingHistoryPage(items = items, page = query.page, size = query.size)
    }

    private fun Loan.toHistoryEntry(today: LocalDate): BorrowingHistoryEntry {
        val asOf = returnedAt?.let { LocalDate.ofInstant(it, clock.zone) } ?: today
        return BorrowingHistoryEntry(
            loanId = id,
            copyId = copyId,
            checkedOutAt = checkedOutAt,
            dueOn = dueOn,
            returnedAt = returnedAt,
            wasOverdue = asOf.isAfter(dueOn),
        )
    }
}
