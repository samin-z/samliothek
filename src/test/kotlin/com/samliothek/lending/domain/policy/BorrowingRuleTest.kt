package com.samliothek.lending.domain.policy

import com.samliothek.lending.domain.Borrower
import com.samliothek.lending.domain.LendingError
import com.samliothek.lending.domain.Loan
import com.samliothek.shared.Email
import com.samliothek.shared.MembershipTier
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import com.samliothek.support.requireSuccess
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class BorrowingRuleTest {
    private val memberId = MemberId(UUID.fromString("66666666-6666-6666-6666-666666666666"))
    private val email = Email.of("sam@example.com").requireSuccess()
    private val today = LocalDate.of(2026, 1, 15)

    @Test
    fun `loan limit rule rejects when standard tier is at capacity`() {
        val rule = LoanLimitRule(LendingPolicies.defaultLoanLimits)
        val context =
            BorrowingContext(
                borrower = Borrower(memberId, email, MembershipTier.STANDARD),
                activeLoans = List(3) { activeLoan() },
                today = today,
            )

        val result = rule.check(context)

        result.shouldBeInstanceOf<Outcome.Failure<LendingError>>()
        result.error shouldBe LendingError.LoanLimitReached(3)
    }

    @Test
    fun `no overdue rule rejects when any active loan is past due`() {
        val rule = NoOverdueLoansRule()
        val overdue = activeLoan().copy(dueOn = today.minusDays(1))
        val context =
            BorrowingContext(
                borrower = Borrower(memberId, email, MembershipTier.STANDARD),
                activeLoans = listOf(overdue),
                today = today,
            )

        val result = rule.check(context)

        result.shouldBeInstanceOf<Outcome.Failure<LendingError>>()
        result.error shouldBe LendingError.HasOverdueLoans
    }

    @Test
    fun `tiered period policy uses fourteen days for standard`() {
        val policy = TieredLoanPeriodPolicy(LendingPolicies.defaultLoanPeriodsDays)
        val borrower = Borrower(memberId, email, MembershipTier.STANDARD)

        policy.dueDateFor(borrower, today) shouldBe today.plusDays(14)
    }

    private fun activeLoan() =
        Loan(
            id = LoanId(UUID.randomUUID()),
            copyId = CopyId(UUID.randomUUID()),
            memberId = memberId,
            checkedOutAt = Instant.parse("2026-01-01T10:00:00Z"),
            dueOn = today.plusDays(14),
            returnedAt = null,
        )
}
