package com.samliothek.lending.adapter.`in`.web

import com.samliothek.lending.application.port.`in`.GetBorrowingHistoryQuery
import com.samliothek.lending.application.port.`in`.GetBorrowingHistoryUseCase
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.MemberId
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

/**
 * Lending owns the borrowing-history read model; the URL is member-centric by design.
 */
@RestController
@RequestMapping("/api/members")
internal class MemberBorrowingHistoryController(
    private val history: GetBorrowingHistoryUseCase,
    private val advice: LendingExceptionAdvice,
) {
    @GetMapping("/{memberId}/history")
    fun history(
        @PathVariable memberId: UUID,
        @RequestParam(required = false, defaultValue = "1") page: Int,
        @RequestParam(required = false, defaultValue = "20") size: Int,
    ): ResponseEntity<*> {
        val query =
            when (
                val parsed =
                    GetBorrowingHistoryQuery.of(
                        memberId = MemberId(memberId),
                        page = page,
                        size = size,
                    )
            ) {
                is Outcome.Failure -> return advice.validationProblem(parsed.error)
                is Outcome.Success -> parsed.value
            }
        val result = history.history(query)
        return ResponseEntity.ok(result.toResponse())
    }
}
