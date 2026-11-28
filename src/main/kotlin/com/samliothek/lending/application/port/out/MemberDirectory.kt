package com.samliothek.lending.application.port.out

import com.samliothek.lending.domain.Borrower
import com.samliothek.shared.ids.MemberId

internal interface MemberDirectory {
    fun findById(id: MemberId): Borrower?
}
