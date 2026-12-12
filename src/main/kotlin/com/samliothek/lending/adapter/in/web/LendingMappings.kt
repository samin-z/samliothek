package com.samliothek.lending.adapter.`in`.web

import com.samliothek.lending.adapter.`in`.web.dto.BorrowingHistoryEntryResponse
import com.samliothek.lending.adapter.`in`.web.dto.BorrowingHistoryPageResponse
import com.samliothek.lending.adapter.`in`.web.dto.LoanPageResponse
import com.samliothek.lending.adapter.`in`.web.dto.LoanResponse
import com.samliothek.lending.application.port.`in`.BorrowingHistoryEntry
import com.samliothek.lending.application.port.`in`.BorrowingHistoryPage
import com.samliothek.lending.domain.Loan

internal fun Loan.toResponse() =
    LoanResponse(
        id = id.value.toString(),
        copyId = copyId.value.toString(),
        memberId = memberId.value.toString(),
        checkedOutAt = checkedOutAt.toString(),
        dueOn = dueOn.toString(),
        returnedAt = returnedAt?.toString(),
    )

internal fun List<Loan>.toPageResponse(
    page: Int,
    size: Int,
) = LoanPageResponse(
    items = map { it.toResponse() },
    page = page,
    size = size,
)

internal fun BorrowingHistoryEntry.toResponse() =
    BorrowingHistoryEntryResponse(
        loanId = loanId.value.toString(),
        copyId = copyId.value.toString(),
        checkedOutAt = checkedOutAt.toString(),
        dueOn = dueOn.toString(),
        returnedAt = returnedAt?.toString(),
        wasOverdue = wasOverdue,
    )

internal fun BorrowingHistoryPage.toResponse() =
    BorrowingHistoryPageResponse(
        items = items.map { it.toResponse() },
        page = page,
        size = size,
    )
