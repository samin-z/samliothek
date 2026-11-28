package com.samliothek.lending.application.port.out

import com.samliothek.lending.domain.LendingError
import com.samliothek.shared.Barcode
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.CopyId

internal interface CopyRegistry {
    fun reserveForLoan(barcode: Barcode): Outcome<LendingError, CopyId>

    fun release(copyId: CopyId)
}
