package com.samliothek.lending.adapter.out.persistence

import com.samliothek.lending.application.port.out.LoanRepository
import com.samliothek.lending.domain.Loan
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import org.springframework.stereotype.Component

@Component
internal class LoanRepositoryJdbcAdapter(
    private val loans: LoanJdbcRepository,
) : LoanRepository {
    override fun findById(id: LoanId): Loan? = loans.findById(id.value).orElse(null)?.toDomain()

    override fun save(loan: Loan) {
        // Preserve @Version so returns stay UPDATEs (null version = INSERT).
        val version = loans.findById(loan.id.value).map { it.version }.orElse(null)
        loans.save(loan.toRecord(version = version))
    }

    override fun findActiveByMember(memberId: MemberId): List<Loan> = loans.findActiveByMemberId(memberId.value).map { it.toDomain() }

    override fun findActiveByMemberForUpdate(memberId: MemberId): List<Loan> =
        loans.findActiveByMemberIdForUpdate(memberId.value).map { it.toDomain() }

    override fun find(
        memberId: MemberId?,
        activeOnly: Boolean,
        page: Int,
        size: Int,
    ): List<Loan> =
        loans
            .findPage(
                memberId = memberId?.value,
                activeOnly = activeOnly,
                limit = size,
                offset = (page - 1) * size,
            ).map { it.toDomain() }
}
