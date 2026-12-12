package com.samliothek.lending.adapter.out.persistence

import com.samliothek.lending.domain.Loan
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId

internal fun Loan.toRecord(version: Long? = null): LoanRecord =
    LoanRecord(
        id = id.value,
        copyId = copyId.value,
        memberId = memberId.value,
        checkedOutAt = checkedOutAt,
        dueOn = dueOn,
        returnedAt = returnedAt,
        version = version,
    )

internal fun LoanRecord.toDomain(): Loan =
    Loan(
        id = LoanId(id),
        copyId = CopyId(copyId),
        memberId = MemberId(memberId),
        checkedOutAt = checkedOutAt,
        dueOn = dueOn,
        returnedAt = returnedAt,
    )
