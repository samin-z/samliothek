package com.samliothek.lending.application.service

import com.samliothek.lending.application.port.`in`.CheckOutCopyCommand
import com.samliothek.lending.application.port.`in`.CheckOutCopyUseCase
import com.samliothek.lending.application.port.out.CopyRegistry
import com.samliothek.lending.application.port.out.LendingEventPublisher
import com.samliothek.lending.application.port.out.LoanRepository
import com.samliothek.lending.application.port.out.MemberDirectory
import com.samliothek.lending.domain.Borrower
import com.samliothek.lending.domain.CopyCheckedOut
import com.samliothek.lending.domain.LendingError
import com.samliothek.lending.domain.Loan
import com.samliothek.shared.MembershipTier
import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success
import com.samliothek.shared.fold
import com.samliothek.shared.ids.LoanId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

/**
 * Ugly `when` for limits/periods on purpose — next step extracts BorrowingRule / LoanPeriodPolicy.
 */
@Service
internal class CheckOutCopyService(
    private val members: MemberDirectory,
    private val copies: CopyRegistry,
    private val loans: LoanRepository,
    private val events: LendingEventPublisher,
    private val clock: Clock,
) : CheckOutCopyUseCase {
    @Transactional
    override fun checkOut(command: CheckOutCopyCommand): Outcome<LendingError, Loan> {
        val borrower =
            members.findById(command.memberId)
                ?: return Failure(LendingError.MemberNotFound(command.memberId))

        val today = LocalDate.now(clock)
        val active = loans.findActiveByMember(borrower.id)
        assertCanBorrow(borrower, active, today)?.let { return it }

        return copies.reserveForLoan(command.barcode).fold(
            onFailure = { Failure(it) },
            onSuccess = { copyId ->
                val loan =
                    Loan(
                        id = LoanId(UUID.randomUUID()),
                        copyId = copyId,
                        memberId = borrower.id,
                        checkedOutAt = clock.instant(),
                        dueOn = dueDateFor(borrower, today),
                        returnedAt = null,
                    )
                loans.save(loan)
                events.publish(
                    CopyCheckedOut(
                        loanId = loan.id,
                        memberId = loan.memberId,
                        copyId = loan.copyId,
                        dueOn = loan.dueOn,
                    ),
                )
                Success(loan)
            },
        )
    }

    private fun assertCanBorrow(
        borrower: Borrower,
        active: List<Loan>,
        today: LocalDate,
    ): Outcome.Failure<LendingError>? {
        val limit =
            when (borrower.tier) {
                MembershipTier.STANDARD -> STANDARD_LOAN_LIMIT
                MembershipTier.PREMIUM -> PREMIUM_LOAN_LIMIT
            }
        if (active.size >= limit) {
            return Failure(LendingError.LoanLimitReached(limit))
        }
        if (active.any { it.isOverdueOn(today) }) {
            return Failure(LendingError.HasOverdueLoans)
        }
        return null
    }

    private fun dueDateFor(
        borrower: Borrower,
        from: LocalDate,
    ): LocalDate {
        val periodDays =
            when (borrower.tier) {
                MembershipTier.STANDARD -> STANDARD_LOAN_DAYS
                MembershipTier.PREMIUM -> PREMIUM_LOAN_DAYS
            }
        return from.plusDays(periodDays)
    }

    private companion object {
        const val STANDARD_LOAN_LIMIT = 3
        const val PREMIUM_LOAN_LIMIT = 10
        const val STANDARD_LOAN_DAYS = 14L
        const val PREMIUM_LOAN_DAYS = 28L
    }
}
