package com.samliothek.lending.adapter.`in`.web

import com.samliothek.lending.domain.LendingError
import com.samliothek.shared.ValidationError
import com.samliothek.shared.problem.currentRequestPath
import com.samliothek.shared.problem.toProblemResponse
import com.samliothek.shared.problem.toValidationError
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(basePackages = ["com.samliothek.lending.adapter.in.web"])
internal class LendingExceptionAdvice {
    private val lendingErrors: LendingErrorMapper = LendingErrorProblemMapper()

    fun toProblem(
        error: LendingError,
        instance: String = currentRequestPath(),
    ): ResponseEntity<ProblemDetail> = lendingErrors.map(error, instance)

    fun validationProblem(
        error: ValidationError,
        instance: String = currentRequestPath(),
    ): ResponseEntity<ProblemDetail> = error.toProblemResponse(instance)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ProblemDetail> = validationProblem(ex.toValidationError())
}
