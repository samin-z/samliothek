package com.samliothek.lending.adapter.out.persistence

import com.samliothek.lending.domain.Loan
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import com.samliothek.support.PostgresIntegrationTest
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Persistence adapter tests against real Postgres (Testcontainers).
 */
@DataJdbcTest(properties = ["spring.flyway.enabled=true"])
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(LoanRepositoryJdbcAdapter::class)
class LoanPersistenceTest : PostgresIntegrationTest() {
    @Autowired
    private lateinit var loans: LoanRepositoryJdbcAdapter

    @Autowired
    private lateinit var jdbc: JdbcTemplate

    @Test
    fun `loan round-trip preserves fields`() {
        val loan = sampleLoan()

        loans.save(loan)

        loans.findById(loan.id) shouldBe loan
        jdbc.queryForObject("select count(*) from loans", Int::class.java) shouldBe 1
    }

    @Test
    fun `find active by member ignores returned loans`() {
        val memberId = MemberId(UUID.randomUUID())
        val active = sampleLoan(memberId = memberId)
        val returned =
            sampleLoan(memberId = memberId).copy(
                returnedAt = Instant.parse("2026-01-20T12:00:00Z"),
            )

        loans.save(active)
        loans.save(returned)

        loans.findActiveByMember(memberId) shouldBe listOf(active)
    }

    @Test
    fun `find paginates active loans for a member`() {
        val memberId = MemberId(UUID.randomUUID())
        val first =
            sampleLoan(
                memberId = memberId,
                checkedOutAt = Instant.parse("2026-01-10T10:00:00Z"),
            )
        val second =
            sampleLoan(
                memberId = memberId,
                checkedOutAt = Instant.parse("2026-01-12T10:00:00Z"),
            )
        val third =
            sampleLoan(
                memberId = memberId,
                checkedOutAt = Instant.parse("2026-01-14T10:00:00Z"),
            )

        loans.save(first)
        loans.save(second)
        loans.save(third)

        val page1 = loans.find(memberId = memberId, activeOnly = true, page = 1, size = 2)
        val page2 = loans.find(memberId = memberId, activeOnly = true, page = 2, size = 2)

        page1.shouldHaveSize(2)
        page1.map { it.id } shouldBe listOf(third.id, second.id)
        page2.shouldHaveSize(1)
        page2.single().id shouldBe first.id
    }

    @Test
    fun `finders return empty when nothing matches`() {
        loans.findById(LoanId(UUID.randomUUID())).shouldBeNull()
        loans.findActiveByMember(MemberId(UUID.randomUUID())) shouldBe emptyList()
        loans.find(memberId = MemberId(UUID.randomUUID()), activeOnly = true, page = 1, size = 20) shouldBe emptyList()
    }

    @Test
    fun `returning a loan updates the same row`() {
        val loan = sampleLoan()
        loans.save(loan)

        val returned = loan.copy(returnedAt = Instant.parse("2026-01-20T12:00:00Z"))
        loans.save(returned)

        loans.findById(loan.id) shouldBe returned
        jdbc.queryForObject("select count(*) from loans", Int::class.java) shouldBe 1
        loans.findActiveByMember(loan.memberId) shouldBe emptyList()
    }

    private fun sampleLoan(
        memberId: MemberId = MemberId(UUID.randomUUID()),
        checkedOutAt: Instant = Instant.parse("2026-01-15T10:00:00Z"),
    ) = Loan(
        id = LoanId(UUID.randomUUID()),
        copyId = CopyId(UUID.randomUUID()),
        memberId = memberId,
        checkedOutAt = checkedOutAt,
        dueOn = LocalDate.of(2026, 1, 29),
        returnedAt = null,
    )
}
