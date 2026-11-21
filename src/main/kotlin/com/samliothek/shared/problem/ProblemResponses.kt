package com.samliothek.shared.problem

import com.samliothek.shared.ValidationError
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

fun ValidationError.toProblemResponse(instance: String = currentRequestPath()): ResponseEntity<ProblemDetail> =
    problemResponse(
        status = HttpStatus.BAD_REQUEST,
        typeSlug = "validation",
        title = "Validation failed",
        detail = message,
        instance = instance,
    )

fun MethodArgumentNotValidException.toValidationError(): ValidationError {
    val detail =
        bindingResult.fieldErrors
            .joinToString("; ") { "${it.field}: ${it.defaultMessage}" }
            .ifBlank { "Request validation failed" }
    return ValidationError(detail)
}

fun problemResponse(
    status: HttpStatus,
    typeSlug: String,
    title: String,
    detail: String,
    instance: String,
): ResponseEntity<ProblemDetail> =
    ResponseEntity
        .status(status)
        .body(Problems.of(status.value(), typeSlug, title, detail, instance))

fun currentRequestPath(): String = ServletUriComponentsBuilder.fromCurrentRequest().build().path ?: "/"
