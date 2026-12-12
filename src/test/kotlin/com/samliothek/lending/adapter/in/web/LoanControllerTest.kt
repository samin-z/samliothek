package com.samliothek.lending.adapter.`in`.web

import com.samliothek.lending.application.port.`in`.CheckOutCopyUseCase
import com.samliothek.lending.application.port.`in`.ListLoansUseCase
import com.samliothek.lending.application.port.`in`.LoanPage
import com.samliothek.lending.application.port.`in`.ReturnCopyUseCase
import com.samliothek.lending.domain.LendingError
import com.samliothek.lending.domain.Loan
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.kotlin.any
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * HTTP adapter tests. Use cases are mocked — no database.
 */
@WebMvcTest(controllers = [LoanController::class])
class LoanControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var checkOutCopy: CheckOutCopyUseCase

    @MockitoBean
    private lateinit var returnCopy: ReturnCopyUseCase

    @MockitoBean
    private lateinit var listLoans: ListLoansUseCase

    private val loanId = LoanId(UUID.fromString("d40a1111-1111-1111-1111-111111111111"))
    private val copyId = CopyId(UUID.fromString("a83d2222-2222-2222-2222-222222222222"))
    private val memberId = MemberId(UUID.fromString("22b91111-1111-1111-1111-111111111111"))

    @Test
    fun `POST loans returns 201 with the created loan`() {
        given(checkOutCopy.checkOut(any())).willReturn(Outcome.Success(sampleLoan()))

        mockMvc
            .perform(
                post("/api/loans")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"memberId":"${memberId.value}","barcode":"BIB-000123"}
                        """.trimIndent(),
                    ),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(loanId.value.toString()))
            .andExpect(jsonPath("$.copyId").value(copyId.value.toString()))
            .andExpect(jsonPath("$.memberId").value(memberId.value.toString()))
            .andExpect(jsonPath("$.dueOn").value("2026-01-29"))
            .andExpect(jsonPath("$.returnedAt").isEmpty)
    }

    @Test
    fun `POST loans returns 409 when loan limit is reached`() {
        given(checkOutCopy.checkOut(any()))
            .willReturn(Outcome.Failure(LendingError.LoanLimitReached(3)))

        mockMvc
            .perform(
                post("/api/loans")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"memberId":"${memberId.value}","barcode":"BIB-000123"}
                        """.trimIndent(),
                    ),
            ).andExpect(status().isConflict)
            .andExpect(jsonPath("$.type").value("https://samliothek.dev/errors/loan-limit-reached"))
    }

    @Test
    fun `POST loans returns 404 when member is missing`() {
        given(checkOutCopy.checkOut(any()))
            .willReturn(Outcome.Failure(LendingError.MemberNotFound(memberId)))

        mockMvc
            .perform(
                post("/api/loans")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"memberId":"${memberId.value}","barcode":"BIB-000123"}
                        """.trimIndent(),
                    ),
            ).andExpect(status().isNotFound)
            .andExpect(jsonPath("$.type").value("https://samliothek.dev/errors/member-not-found"))
    }

    @Test
    fun `POST return returns 200`() {
        val returned = sampleLoan().copy(returnedAt = Instant.parse("2026-01-20T12:00:00Z"))
        given(returnCopy.returnCopy(loanId)).willReturn(Outcome.Success(returned))

        mockMvc
            .perform(post("/api/loans/${loanId.value}/return"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.returnedAt").value("2026-01-20T12:00:00Z"))
    }

    @Test
    fun `POST return returns 404 when loan is missing`() {
        given(returnCopy.returnCopy(loanId)).willReturn(Outcome.Failure(LendingError.LoanNotFound(loanId)))

        mockMvc
            .perform(post("/api/loans/${loanId.value}/return"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.type").value("https://samliothek.dev/errors/loan-not-found"))
    }

    @Test
    fun `POST return returns 409 when loan is already returned`() {
        given(returnCopy.returnCopy(loanId))
            .willReturn(Outcome.Failure(LendingError.AlreadyReturned(loanId)))

        mockMvc
            .perform(post("/api/loans/${loanId.value}/return"))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.type").value("https://samliothek.dev/errors/already-returned"))
    }

    @Test
    fun `GET loans returns a page`() {
        given(listLoans.list(any())).willReturn(LoanPage(items = listOf(sampleLoan()), page = 1, size = 20))

        mockMvc
            .perform(get("/api/loans").param("memberId", memberId.value.toString()))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.items[0].id").value(loanId.value.toString()))
            .andExpect(jsonPath("$.page").value(1))
    }

    @Test
    fun `GET loans returns 400 for invalid page size`() {
        mockMvc
            .perform(get("/api/loans").param("size", "0"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.type").value("https://samliothek.dev/errors/validation"))
    }

    private fun sampleLoan() =
        Loan(
            id = loanId,
            copyId = copyId,
            memberId = memberId,
            checkedOutAt = Instant.parse("2026-01-15T10:00:00Z"),
            dueOn = LocalDate.of(2026, 1, 29),
            returnedAt = null,
        )
}
