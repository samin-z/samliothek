package com.samliothek.lending.application.service

import com.samliothek.lending.application.port.`in`.ListLoansQuery
import com.samliothek.lending.application.port.`in`.ListLoansUseCase
import com.samliothek.lending.application.port.`in`.LoanPage
import com.samliothek.lending.application.port.out.LoanRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
internal class ListLoansService(
    private val loans: LoanRepository,
) : ListLoansUseCase {
    @Transactional(readOnly = true)
    override fun list(query: ListLoansQuery): LoanPage {
        val items =
            loans.find(
                memberId = query.memberId,
                activeOnly = query.activeOnly,
                page = query.page,
                size = query.size,
            )
        return LoanPage(items = items, page = query.page, size = query.size)
    }
}
