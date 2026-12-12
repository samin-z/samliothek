package com.samliothek.lending.application.port.out

import com.samliothek.lending.domain.Loan
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId

internal interface LoanRepository {
    fun findById(id: LoanId): Loan?

    fun save(loan: Loan)

    fun findActiveByMember(memberId: MemberId): List<Loan>

    /** Locks the member's active loan rows for the current transaction (TOCTOU-safe checkout). */
    fun findActiveByMemberForUpdate(memberId: MemberId): List<Loan>

    fun find(
        memberId: MemberId?,
        activeOnly: Boolean,
        page: Int,
        size: Int,
    ): List<Loan>
}
