package com.samliothek.lending.adapter.`in`.web.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.util.UUID

internal data class CheckOutCopyRequest(
    @field:NotNull val memberId: UUID,
    @field:NotBlank val barcode: String,
)

internal data class LoanResponse(
    val id: String,
    val copyId: String,
    val memberId: String,
    val checkedOutAt: String,
    val dueOn: String,
    val returnedAt: String?,
)

internal data class LoanPageResponse(
    val items: List<LoanResponse>,
    val page: Int,
    val size: Int,
)

internal data class BorrowingHistoryEntryResponse(
    val loanId: String,
    val copyId: String,
    val checkedOutAt: String,
    val dueOn: String,
    val returnedAt: String?,
    val wasOverdue: Boolean,
)

internal data class BorrowingHistoryPageResponse(
    val items: List<BorrowingHistoryEntryResponse>,
    val page: Int,
    val size: Int,
)
