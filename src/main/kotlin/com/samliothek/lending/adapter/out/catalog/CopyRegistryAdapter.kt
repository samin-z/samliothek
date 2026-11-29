package com.samliothek.lending.adapter.out.catalog

import com.samliothek.catalog.api.CatalogApi
import com.samliothek.catalog.api.CatalogCopyError
import com.samliothek.lending.application.port.out.CopyRegistry
import com.samliothek.lending.domain.LendingError
import com.samliothek.shared.Barcode
import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success
import com.samliothek.shared.fold
import com.samliothek.shared.ids.CopyId
import org.springframework.stereotype.Component

@Component
internal class CopyRegistryAdapter(
    private val catalog: CatalogApi,
) : CopyRegistry {
    override fun reserveForLoan(barcode: Barcode): Outcome<LendingError, CopyId> =
        catalog.reserveForLoan(barcode).fold(
            onFailure = { Failure(it.toLendingError()) },
            onSuccess = { Success(it) },
        )

    override fun release(copyId: CopyId) {
        catalog.release(copyId)
    }

    private fun CatalogCopyError.toLendingError(): LendingError =
        when (this) {
            is CatalogCopyError.NotFound -> LendingError.CopyNotFound(barcode)
            is CatalogCopyError.NotAvailable -> LendingError.CopyNotAvailable(barcode)
        }
}
