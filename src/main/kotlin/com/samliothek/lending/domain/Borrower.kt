package com.samliothek.lending.domain

import com.samliothek.shared.Email
import com.samliothek.shared.MembershipTier
import com.samliothek.shared.ids.MemberId

/** Lending's own view of a member — does not import `member.domain.Member`. */
data class Borrower(
    val id: MemberId,
    val email: Email,
    val tier: MembershipTier,
)
