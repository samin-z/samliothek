package com.samliothek.member.adapter.`in`.web

import com.samliothek.member.domain.MemberError
import com.samliothek.shared.ValidationError
import com.samliothek.shared.problem.currentRequestPath
import com.samliothek.shared.problem.toProblemResponse
import com.samliothek.shared.problem.toValidationError
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice(basePackages = ["com.samliothek.member.adapter.in.web"])
internal class MemberExceptionAdvice {
    private val memberErrors: MemberErrorMapper = MemberErrorProblemMapper()

    fun toProblem(
        error: MemberError,
        instance: String = currentRequestPath(),
    ): ResponseEntity<ProblemDetail> = memberErrors.map(error, instance)

    fun validationProblem(
        error: ValidationError,
        instance: String = currentRequestPath(),
    ): ResponseEntity<ProblemDetail> = error.toProblemResponse(instance)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ProblemDetail> = validationProblem(ex.toValidationError())
}
