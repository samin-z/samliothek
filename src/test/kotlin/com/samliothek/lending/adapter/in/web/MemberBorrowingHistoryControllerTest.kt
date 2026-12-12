package com.samliothek.lending.adapter.`in`.web

import com.samliothek.lending.application.port.`in`.BorrowingHistoryEntry
import com.samliothek.lending.application.port.`in`.BorrowingHistoryPage
import com.samliothek.lending.application.port.`in`.GetBorrowingHistoryUseCase
import com.samliothek.shared.ids.CopyId
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.kotlin.any
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@WebMvcTest(controllers = [MemberBorrowingHistoryController::class])
class MemberBorrowingHistoryControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var history: GetBorrowingHistoryUseCase

    private val memberId = MemberId(UUID.fromString("22b91111-1111-1111-1111-111111111111"))
    private val loanId = LoanId(UUID.fromString("d40a1111-1111-1111-1111-111111111111"))
    private val copyId = CopyId(UUID.fromString("a83d2222-2222-2222-2222-222222222222"))

    @Test
    fun `GET history returns borrowing overview for a member`() {
        given(history.history(any())).willReturn(
            BorrowingHistoryPage(
                items =
                    listOf(
                        BorrowingHistoryEntry(
                            loanId = loanId,
                            copyId = copyId,
                            checkedOutAt = Instant.parse("2026-01-01T10:00:00Z"),
                            dueOn = LocalDate.of(2026, 1, 15),
                            returnedAt = Instant.parse("2026-01-20T12:00:00Z"),
                            wasOverdue = true,
                        ),
                    ),
                page = 1,
                size = 20,
            ),
        )

        mockMvc
            .perform(get("/api/members/${memberId.value}/history"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.items[0].loanId").value(loanId.value.toString()))
            .andExpect(jsonPath("$.items[0].copyId").value(copyId.value.toString()))
            .andExpect(jsonPath("$.items[0].wasOverdue").value(true))
            .andExpect(jsonPath("$.items[0].returnedAt").value("2026-01-20T12:00:00Z"))
            .andExpect(jsonPath("$.page").value(1))
    }

    @Test
    fun `GET history returns 400 for invalid page size`() {
        mockMvc
            .perform(get("/api/members/${memberId.value}/history").param("size", "0"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.type").value("https://samliothek.dev/errors/validation"))
    }
}
