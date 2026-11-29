package com.samliothek.lending.adapter.`in`.web

import com.samliothek.lending.adapter.`in`.web.dto.LoanPageResponse
import com.samliothek.lending.adapter.`in`.web.dto.LoanResponse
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
