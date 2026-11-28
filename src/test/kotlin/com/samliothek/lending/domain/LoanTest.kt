package com.samliothek.lending.domain

import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Loan behaviour — return and overdue — before production types exist.
 */
class LoanTest {
    private val loanId = LoanId(UUID.fromString("44444444-4444-4444-4444-444444444444"))
    private val copyId = CopyId(UUID.fromString("55555555-5555-5555-5555-555555555555"))
    private val memberId = MemberId(UUID.fromString("66666666-6666-6666-6666-666666666666"))
    private val checkedOutAt = Instant.parse("2026-01-10T10:00:00Z")
    private val dueOn = LocalDate.of(2026, 1, 24)

    private fun activeLoan() =
        Loan(
            id = loanId,
            copyId = copyId,
            memberId = memberId,
            checkedOutAt = checkedOutAt,
            dueOn = dueOn,
            returnedAt = null,
        )

    @Test
    fun `active loan is not returned and not overdue on or before due date`() {
        val loan = activeLoan()

        loan.isReturned shouldBe false
        loan.isOverdueOn(dueOn) shouldBe false
        loan.isOverdueOn(dueOn.minusDays(1)) shouldBe false
    }

    @Test
    fun `active loan is overdue after due date`() {
        activeLoan().isOverdueOn(dueOn.plusDays(1)) shouldBe true
    }

    @Test
    fun `returnOn succeeds for an active loan`() {
        val returnedAt = Instant.parse("2026-01-20T12:00:00Z")

        val result = activeLoan().returnOn(returnedAt)

        result.shouldBeInstanceOf<Outcome.Success<Loan>>()
        result.value.isReturned shouldBe true
        result.value.returnedAt shouldBe returnedAt
    }

    @Test
    fun `returnOn fails when loan is already returned`() {
        val returned =
            activeLoan().copy(returnedAt = Instant.parse("2026-01-20T12:00:00Z"))

        val result = returned.returnOn(Instant.parse("2026-01-21T12:00:00Z"))

        result.shouldBeInstanceOf<Outcome.Failure<LendingError>>()
        result.error shouldBe LendingError.AlreadyReturned(loanId)
    }

    @Test
    fun `returned loan is never overdue`() {
        val returned =
            activeLoan().copy(returnedAt = Instant.parse("2026-01-30T12:00:00Z"))

        returned.isOverdueOn(LocalDate.of(2026, 2, 1)) shouldBe false
    }
}
