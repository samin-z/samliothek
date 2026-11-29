package com.samliothek.member.api

import com.samliothek.shared.MembershipTier
import com.samliothek.shared.ids.MemberId

interface MemberApi {
    fun findById(id: MemberId): MemberView?
}

data class MemberView(
    val id: MemberId,
    val tier: MembershipTier,
)
