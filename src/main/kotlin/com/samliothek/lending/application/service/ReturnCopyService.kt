package com.samliothek.lending.application.service

import com.samliothek.lending.application.port.`in`.ReturnCopyUseCase
import com.samliothek.lending.application.port.out.CopyRegistry
import com.samliothek.lending.application.port.out.LendingEventPublisher
import com.samliothek.lending.application.port.out.LoanRepository
import com.samliothek.lending.domain.CopyReturned
import com.samliothek.lending.domain.LendingError
import com.samliothek.lending.domain.Loan
import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.fold
import com.samliothek.shared.ids.LoanId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.LocalDate

@Service
internal class ReturnCopyService(
    private val loans: LoanRepository,
    private val copies: CopyRegistry,
    private val events: LendingEventPublisher,
    private val clock: Clock,
) : ReturnCopyUseCase {
    @Transactional
    override fun returnCopy(loanId: LoanId): Outcome<LendingError, Loan> {
        val loan = loans.findById(loanId) ?: return Failure(LendingError.LoanNotFound(loanId))
        val now = clock.instant()
        val today = LocalDate.ofInstant(now, clock.zone)
        return loan.returnOn(now).fold(
            onFailure = { Failure(it) },
            onSuccess = { returned ->
                copies.release(returned.copyId)
                loans.save(returned)
                events.publish(
                    CopyReturned(
                        loanId = returned.id,
                        memberId = returned.memberId,
                        copyId = returned.copyId,
                        returnedAt = now,
                        wasOverdue = loan.isOverdueOn(today),
                    ),
                )
                Outcome.Success(returned)
            },
        )
    }
}
