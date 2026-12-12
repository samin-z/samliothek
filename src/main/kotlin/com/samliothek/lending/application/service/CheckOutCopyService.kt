package com.samliothek.lending.application.service

import com.samliothek.lending.application.port.`in`.CheckOutCopyCommand
import com.samliothek.lending.application.port.`in`.CheckOutCopyUseCase
import com.samliothek.lending.application.port.out.CopyRegistry
import com.samliothek.lending.application.port.out.LendingEventPublisher
import com.samliothek.lending.application.port.out.LoanRepository
import com.samliothek.lending.application.port.out.MemberDirectory
import com.samliothek.lending.domain.LendingError
import com.samliothek.lending.domain.Loan
import com.samliothek.lending.domain.policy.BorrowingContext
import com.samliothek.lending.domain.policy.BorrowingRule
import com.samliothek.lending.domain.policy.LoanPeriodPolicy
import com.samliothek.lending.events.CopyCheckedOut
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
 * Checkout spans two modules in one DB transaction:
 * - this method's `@Transactional` is the outer boundary
 * - `CopyRegistry` → `CatalogApiService.reserveForLoan` joins with Propagation.REQUIRED
 *   (same datasource), so a failure after reserve rolls back the copy status too
 *
 * Events are published in the same transaction so Modulith's JDBC outbox can persist
 * them. `@ApplicationModuleListener` runs AFTER_COMMIT (+ async), so a notification
 * failure never rolls back a committed loan. Do not move publish outside this TX —
 * that would break the outbox.
 *
 * Concurrent checkouts for the same member: active loans are locked with
 * `SELECT … FOR UPDATE` before rules run (TOCTOU-safe against the loan-limit race).
 * `idx_loans_copy_active` still separately prevents two active loans on one copy.
 */
@Service
internal class CheckOutCopyService(
    private val members: MemberDirectory,
    private val copies: CopyRegistry,
    private val loans: LoanRepository,
    private val events: LendingEventPublisher,
    private val clock: Clock,
    private val borrowingRules: List<BorrowingRule>,
    private val loanPeriodPolicy: LoanPeriodPolicy,
) : CheckOutCopyUseCase {
    @Transactional
    override fun checkOut(command: CheckOutCopyCommand): Outcome<LendingError, Loan> {
        val borrower =
            members.findById(command.memberId)
                ?: return Failure(LendingError.MemberNotFound(command.memberId))

        val today = LocalDate.now(clock)
        val active = loans.findActiveByMemberForUpdate(borrower.id)
        val context = BorrowingContext(borrower = borrower, activeLoans = active, today = today)
        for (rule in borrowingRules) {
            when (val result = rule.check(context)) {
                is Failure -> return result
                is Success -> Unit
            }
        }

        return copies.reserveForLoan(command.barcode).fold(
            onFailure = { Failure(it) },
            onSuccess = { copyId ->
                val loan =
                    Loan(
                        id = LoanId(UUID.randomUUID()),
                        copyId = copyId,
                        memberId = borrower.id,
                        checkedOutAt = clock.instant(),
                        dueOn = loanPeriodPolicy.dueDateFor(borrower, today),
                        returnedAt = null,
                    )
                loans.save(loan)
                events.publish(
                    CopyCheckedOut(
                        loanId = loan.id,
                        memberId = loan.memberId,
                        copyId = loan.copyId,
                        dueOn = loan.dueOn,
                        recipientEmail = borrower.email.value,
                    ),
                )
                Success(loan)
            },
        )
    }
}
