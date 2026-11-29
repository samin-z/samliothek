package com.samliothek.lending.adapter.`in`.web

import com.samliothek.lending.adapter.`in`.web.dto.CheckOutCopyRequest
import com.samliothek.lending.application.port.`in`.CheckOutCopyCommand
import com.samliothek.lending.application.port.`in`.CheckOutCopyUseCase
import com.samliothek.lending.application.port.`in`.ListLoansQuery
import com.samliothek.lending.application.port.`in`.ListLoansUseCase
import com.samliothek.lending.application.port.`in`.ReturnCopyUseCase
import com.samliothek.shared.Barcode
import com.samliothek.shared.Outcome
import com.samliothek.shared.fold
import com.samliothek.shared.ids.LoanId
import com.samliothek.shared.ids.MemberId
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/loans")
internal class LoanController(
    private val checkOutCopy: CheckOutCopyUseCase,
    private val returnCopy: ReturnCopyUseCase,
    private val listLoans: ListLoansUseCase,
    private val advice: LendingExceptionAdvice,
) {
    @PostMapping
    fun checkOut(
        @Valid @RequestBody request: CheckOutCopyRequest,
    ): ResponseEntity<*> =
        checkOutCopy
            .checkOut(
                CheckOutCopyCommand(
                    memberId = MemberId(request.memberId),
                    barcode = Barcode(request.barcode.trim()),
                ),
            ).fold(
                onFailure = { advice.toProblem(it) },
                onSuccess = { ResponseEntity.status(HttpStatus.CREATED).body(it.toResponse()) },
            )

    @PostMapping("/{loanId}/return")
    fun returnCopy(
        @PathVariable loanId: UUID,
    ): ResponseEntity<*> =
        returnCopy.returnCopy(LoanId(loanId)).fold(
            onFailure = { advice.toProblem(it) },
            onSuccess = { ResponseEntity.ok(it.toResponse()) },
        )

    @GetMapping
    fun list(
        @RequestParam(required = false) memberId: UUID?,
        @RequestParam(required = false, defaultValue = "true") activeOnly: Boolean,
        @RequestParam(required = false, defaultValue = "1") page: Int,
        @RequestParam(required = false, defaultValue = "20") size: Int,
    ): ResponseEntity<*> {
        val query =
            when (
                val parsed =
                    ListLoansQuery.of(
                        memberId = memberId?.let(::MemberId),
                        activeOnly = activeOnly,
                        page = page,
                        size = size,
                    )
            ) {
                is Outcome.Failure -> return advice.validationProblem(parsed.error)
                is Outcome.Success -> parsed.value
            }
        val result = listLoans.list(query)
        return ResponseEntity.ok(result.items.toPageResponse(result.page, result.size))
    }
}
