package com.samliothek.lending.application.port.`in`

import com.samliothek.lending.domain.LendingError
import com.samliothek.lending.domain.Loan
import com.samliothek.shared.Barcode
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.MemberId

data class CheckOutCopyCommand(
    val memberId: MemberId,
    val barcode: Barcode,
)

fun interface CheckOutCopyUseCase {
    fun checkOut(command: CheckOutCopyCommand): Outcome<LendingError, Loan>
}
