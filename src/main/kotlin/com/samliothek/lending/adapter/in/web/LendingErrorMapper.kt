package com.samliothek.lending.adapter.`in`.web

import com.samliothek.lending.domain.LendingError
import com.samliothek.shared.problem.problemResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity

internal fun interface LendingErrorMapper {
    fun map(
        error: LendingError,
        instance: String,
    ): ResponseEntity<ProblemDetail>
}

internal class LendingErrorProblemMapper : LendingErrorMapper {
    override fun map(
        error: LendingError,
        instance: String,
    ): ResponseEntity<ProblemDetail> {
        val spec = specFor(error)
        return problemResponse(spec.status, spec.typeSlug, spec.title, spec.detail, instance)
    }

    @Suppress("LongMethod")
    private fun specFor(error: LendingError): ProblemSpec =
        when (error) {
            is LendingError.CopyNotFound ->
                ProblemSpec(
                    HttpStatus.NOT_FOUND,
                    "copy-not-found",
                    "Copy not found",
                    "No copy with barcode ${error.barcode.value}",
                )
            is LendingError.CopyNotAvailable ->
                ProblemSpec(
                    HttpStatus.CONFLICT,
                    "copy-not-available",
                    "Copy not available",
                    "Copy ${error.barcode.value} is not available",
                )
            is LendingError.MemberNotFound ->
                ProblemSpec(
                    HttpStatus.NOT_FOUND,
                    "member-not-found",
                    "Member not found",
                    "No member with id ${error.id.value}",
                )
            is LendingError.LoanLimitReached ->
                ProblemSpec(
                    HttpStatus.CONFLICT,
                    "loan-limit-reached",
                    "Loan limit reached",
                    "Member may hold at most ${error.limit} loans",
                )
            is LendingError.HasOverdueLoans ->
                ProblemSpec(
                    HttpStatus.CONFLICT,
                    "has-overdue-loans",
                    "Has overdue loans",
                    "Member has overdue loans and may not borrow",
                )
            is LendingError.LoanNotFound ->
                ProblemSpec(
                    HttpStatus.NOT_FOUND,
                    "loan-not-found",
                    "Loan not found",
                    "No loan with id ${error.id.value}",
                )
            is LendingError.AlreadyReturned ->
                ProblemSpec(
                    HttpStatus.CONFLICT,
                    "already-returned",
                    "Already returned",
                    "Loan ${error.id.value} was already returned",
                )
        }

    private data class ProblemSpec(
        val status: HttpStatus,
        val typeSlug: String,
        val title: String,
        val detail: String,
    )
}
