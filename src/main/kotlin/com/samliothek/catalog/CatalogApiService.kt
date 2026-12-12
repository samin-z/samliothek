package com.samliothek.catalog

import com.samliothek.catalog.api.CatalogApi
import com.samliothek.catalog.api.CatalogCopyError
import com.samliothek.catalog.application.port.out.CopyCatalog
import com.samliothek.shared.Barcode
import com.samliothek.shared.Outcome
import com.samliothek.shared.Outcome.Failure
import com.samliothek.shared.Outcome.Success
import com.samliothek.shared.fold
import com.samliothek.shared.ids.CopyId
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
internal class CatalogApiService(
    private val copies: CopyCatalog,
) : CatalogApi {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    override fun reserveForLoan(barcode: Barcode): Outcome<CatalogCopyError, CopyId> {
        val copy = copies.findByBarcode(barcode) ?: return Failure(CatalogCopyError.NotFound(barcode))
        return copy.markOnLoan().fold(
            onFailure = { Failure(CatalogCopyError.NotAvailable(barcode)) },
            onSuccess = { reserved ->
                copies.save(reserved)
                Success(reserved.id)
            },
        )
    }

    @Transactional
    override fun release(copyId: CopyId) {
        val copy = copies.findById(copyId)
        if (copy == null) {
            log.warn(
                "release requested for unknown copyId={} — loan may be returned while copy stays ON_LOAN",
                copyId.value,
            )
            return
        }
        copies.save(copy.markAvailable())
    }
}
