package com.samliothek.catalog.api

import com.samliothek.shared.Barcode
import com.samliothek.shared.Outcome
import com.samliothek.shared.ids.CopyId

interface CatalogApi {
    fun reserveForLoan(barcode: Barcode): Outcome<CatalogCopyError, CopyId>

    fun release(copyId: CopyId)
}

sealed interface CatalogCopyError {
    data class NotFound(
        val barcode: Barcode,
    ) : CatalogCopyError

    data class NotAvailable(
        val barcode: Barcode,
    ) : CatalogCopyError
}
