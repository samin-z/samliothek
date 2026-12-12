package com.samliothek.lending.application

import com.samliothek.lending.application.port.`in`.CheckOutCopyCommand
import com.samliothek.lending.application.port.`in`.CheckOutCopyUseCase
import com.samliothek.lending.application.port.`in`.GetBorrowingHistoryQuery
import com.samliothek.lending.application.port.`in`.GetBorrowingHistoryUseCase
import com.samliothek.lending.application.port.`in`.ListLoansQuery
import com.samliothek.lending.application.port.`in`.ListLoansUseCase
import com.samliothek.lending.application.port.`in`.ReturnCopyUseCase
import com.samliothek.lending.application.port.out.CopyRegistry
import com.samliothek.lending.application.port.out.LendingEventPublisher
import com.samliothek.lending.application.port.out.LoanRepository
import com.samliothek.lending.application.port.out.MemberDirectory
import com.samliothek.lending.application.service.CheckOutCopyService
import com.samliothek.lending.application.service.GetBorrowingHistoryService
import com.samliothek.lending.application.service.ListLoansService
import com.samliothek.lending.application.service.ReturnCopyService
import com.samliothek.lending.domain.Borrower
import com.samliothek.lending.domain.LendingError
import com.samliothek.lending.domain.Loan
import com.samliothek.lending.domain.policy.LendingPolicies
import com.samliothek.lending.events.CopyCheckedOut
import com.samliothek.lending.events.CopyReturned
import com.samliothek.shared.Barcode
import com.samliothek.shared.Email
import com.samliothek.shared.MembershipTier
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import com.samliothek.support.requireSuccess
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Use-case tests with in-memory fakes (no Spring, no database).
 */
class LendingUseCaseTest {
    private val clock: Clock =
        Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC)

    private lateinit var members: InMemoryMemberDirectory
    private lateinit var copies: InMemoryCopyRegistry
    private lateinit var loans: InMemoryLoanRepository
    private lateinit var events: RecordingEventPublisher
    private lateinit var checkOut: CheckOutCopyUseCase
    private lateinit var returnCopy: ReturnCopyUseCase
    private lateinit var listLoans: ListLoansUseCase
    private lateinit var history: GetBorrowingHistoryUseCase

    private val memberId = MemberId(UUID.fromString("66666666-6666-6666-6666-666666666666"))
    private val copyId = CopyId(UUID.fromString("55555555-5555-5555-5555-555555555555"))
    private val barcode = Barcode("BIB-000123")

    @BeforeEach
    fun setUp() {
        members = InMemoryMemberDirectory()
        copies = InMemoryCopyRegistry()
        loans = InMemoryLoanRepository()
        events = RecordingEventPublisher()
        checkOut =
            CheckOutCopyService(
                members,
                copies,
                loans,
                events,
                clock,
                LendingPolicies.defaultRules(),
                LendingPolicies.defaultPeriodPolicy(),
            )
        returnCopy = ReturnCopyService(loans, copies, members, events, clock)
        listLoans = ListLoansService(loans)
        history = GetBorrowingHistoryService(loans, clock)

        members.add(
            Borrower(
                memberId,
                Email.of("sam@example.com").requireSuccess(),
                MembershipTier.STANDARD,
            ),
        )
        copies.addAvailable(barcode, copyId)
    }

    @Test
    fun `check out creates a loan with standard due date and publishes event`() {
        val result = checkOut.checkOut(CheckOutCopyCommand(memberId, barcode))

        result.shouldBeInstanceOf<Outcome.Success<Loan>>()
        val loan = result.value
        loan.memberId shouldBe memberId
        loan.copyId shouldBe copyId
        loan.dueOn shouldBe LocalDate.of(2026, 1, 29) // 14 days
        loan.isReturned shouldBe false
        copies.isReserved(copyId) shouldBe true
        val event = events.published.single() as CopyCheckedOut
        event.recipientEmail shouldBe "sam@example.com"
        event.dueOn shouldBe loan.dueOn
    }

    @Test
    fun `check out fails when member is unknown`() {
        val missing = MemberId(UUID.fromString("99999999-9999-9999-9999-999999999999"))

        val result = checkOut.checkOut(CheckOutCopyCommand(missing, barcode))

        result.shouldBeInstanceOf<Outcome.Failure<LendingError>>()
        result.error shouldBe LendingError.MemberNotFound(missing)
    }

    @Test
    fun `check out fails when copy is not available`() {
        copies.markUnavailable(barcode)

        val result = checkOut.checkOut(CheckOutCopyCommand(memberId, barcode))

        result.shouldBeInstanceOf<Outcome.Failure<LendingError>>()
        result.error shouldBe LendingError.CopyNotAvailable(barcode)
    }

    @Test
    fun `check out fails when standard loan limit is reached`() {
        repeat(3) { i ->
            val b = Barcode("BIB-00$i")
            copies.addAvailable(b, CopyId(UUID.randomUUID()))
            checkOut.checkOut(CheckOutCopyCommand(memberId, b)).requireSuccess()
        }

        val result = checkOut.checkOut(CheckOutCopyCommand(memberId, barcode))

        result.shouldBeInstanceOf<Outcome.Failure<LendingError>>()
        result.error shouldBe LendingError.LoanLimitReached(3)
    }

    @Test
    fun `check out fails when member has an overdue loan`() {
        val overdueBarcode = Barcode("BIB-OVERDUE")
        val overdueCopy = CopyId(UUID.randomUUID())
        copies.addAvailable(overdueBarcode, overdueCopy)
        checkOut.checkOut(CheckOutCopyCommand(memberId, overdueBarcode)).requireSuccess()
        loans.forceDueOn(
            loans.findActiveByMember(memberId).single().id,
            LocalDate.of(2026, 1, 1),
        )

        val result = checkOut.checkOut(CheckOutCopyCommand(memberId, barcode))

        result.shouldBeInstanceOf<Outcome.Failure<LendingError>>()
        result.error shouldBe LendingError.HasOverdueLoans
    }

    @Test
    fun `return copy marks loan returned releases copy and publishes event`() {
        val loan = checkOut.checkOut(CheckOutCopyCommand(memberId, barcode)).requireSuccess()

        val result = returnCopy.returnCopy(loan.id)

        result.shouldBeInstanceOf<Outcome.Success<Loan>>()
        result.value.isReturned shouldBe true
        copies.isReserved(copyId) shouldBe false
        events.published.last().shouldBeInstanceOf<CopyReturned>()
    }

    @Test
    fun `return overdue copy sets wasOverdue on event`() {
        val loan = checkOut.checkOut(CheckOutCopyCommand(memberId, barcode)).requireSuccess()
        loans.forceDueOn(loan.id, LocalDate.of(2026, 1, 1))

        returnCopy.returnCopy(loan.id).requireSuccess()

        val event = events.published.last() as CopyReturned
        event.wasOverdue shouldBe true
    }

    @Test
    fun `return copy fails when loan is unknown`() {
        val missing = LoanId(UUID.fromString("99999999-9999-9999-9999-999999999999"))

        val result = returnCopy.returnCopy(missing)

        result.shouldBeInstanceOf<Outcome.Failure<LendingError>>()
        result.error shouldBe LendingError.LoanNotFound(missing)
    }

    @Test
    fun `list loans returns active loans for a member`() {
        val loan = checkOut.checkOut(CheckOutCopyCommand(memberId, barcode)).requireSuccess()

        val page =
            listLoans.list(
                ListLoansQuery.of(memberId = memberId, activeOnly = true).requireSuccess(),
            )

        page.items.shouldHaveSize(1)
        page.items.single().id shouldBe loan.id
        page.page shouldBe 1
    }

    @Test
    fun `borrowing history includes active and returned loans with wasOverdue`() {
        val active = checkOut.checkOut(CheckOutCopyCommand(memberId, barcode)).requireSuccess()
        val secondBarcode = Barcode("BIB-000124")
        val secondCopyId = CopyId(UUID.fromString("55555555-5555-5555-5555-555555555556"))
        copies.addAvailable(secondBarcode, secondCopyId)
        val returned = checkOut.checkOut(CheckOutCopyCommand(memberId, secondBarcode)).requireSuccess()
        loans.forceDueOn(returned.id, LocalDate.of(2026, 1, 1))
        returnCopy.returnCopy(returned.id).requireSuccess()

        val page =
            history.history(
                GetBorrowingHistoryQuery.of(memberId = memberId).requireSuccess(),
            )

        page.items.shouldHaveSize(2)
        val returnedEntry = page.items.single { it.loanId == returned.id }
        returnedEntry.wasOverdue shouldBe true
        returnedEntry.returnedAt shouldBe Instant.parse("2026-01-15T10:00:00Z")
        val activeEntry = page.items.single { it.loanId == active.id }
        activeEntry.wasOverdue shouldBe false
        activeEntry.returnedAt shouldBe null
    }

    @Test
    fun `borrowing history is empty for a member with no loans`() {
        val other = MemberId(UUID.fromString("77777777-7777-7777-7777-777777777777"))

        val page =
            history.history(
                GetBorrowingHistoryQuery.of(memberId = other).requireSuccess(),
            )

        page.items.shouldHaveSize(0)
    }
}

private class InMemoryMemberDirectory : MemberDirectory {
    private val byId = ConcurrentHashMap<MemberId, Borrower>()

    fun add(borrower: Borrower) {
        byId[borrower.id] = borrower
    }

    override fun findById(id: MemberId): Borrower? = byId[id]
}

private class InMemoryCopyRegistry : CopyRegistry {
    private data class Entry(
        val copyId: CopyId,
        var available: Boolean,
    )

    private val byBarcode = ConcurrentHashMap<String, Entry>()

    fun addAvailable(
        barcode: Barcode,
        copyId: CopyId,
    ) {
        byBarcode[barcode.value] = Entry(copyId, available = true)
    }

    fun markUnavailable(barcode: Barcode) {
        byBarcode[barcode.value]?.available = false
    }

    fun isReserved(copyId: CopyId): Boolean = byBarcode.values.any { it.copyId == copyId && !it.available }

    override fun reserveForLoan(barcode: Barcode): Outcome<LendingError, CopyId> {
        val entry = byBarcode[barcode.value] ?: return Outcome.Failure(LendingError.CopyNotFound(barcode))
        if (!entry.available) {
            return Outcome.Failure(LendingError.CopyNotAvailable(barcode))
        }
        entry.available = false
        return Outcome.Success(entry.copyId)
    }

    override fun release(copyId: CopyId) {
        byBarcode.values.firstOrNull { it.copyId == copyId }?.available = true
    }
}

private class InMemoryLoanRepository : LoanRepository {
    private val byId = ConcurrentHashMap<LoanId, Loan>()

    override fun findById(id: LoanId): Loan? = byId[id]

    override fun save(loan: Loan) {
        byId[loan.id] = loan
    }

    override fun findActiveByMember(memberId: MemberId): List<Loan> = byId.values.filter { it.memberId == memberId && !it.isReturned }

    override fun findActiveByMemberForUpdate(memberId: MemberId): List<Loan> = findActiveByMember(memberId)

    override fun find(
        memberId: MemberId?,
        activeOnly: Boolean,
        page: Int,
        size: Int,
    ): List<Loan> {
        val filtered =
            byId.values
                .filter { memberId == null || it.memberId == memberId }
                .filter { !activeOnly || !it.isReturned }
                .sortedByDescending { it.checkedOutAt }
        val from = (page - 1) * size
        if (from >= filtered.size) return emptyList()
        return filtered.subList(from, minOf(from + size, filtered.size))
    }

    fun forceDueOn(
        loanId: LoanId,
        dueOn: LocalDate,
    ) {
        val loan = byId.getValue(loanId)
        byId[loanId] = loan.copy(dueOn = dueOn)
    }
}

private class RecordingEventPublisher : LendingEventPublisher {
    val published = CopyOnWriteArrayList<Any>()

    override fun publish(event: Any) {
        published += event
    }
}
