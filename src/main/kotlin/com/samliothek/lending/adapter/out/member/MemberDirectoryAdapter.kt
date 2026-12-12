package com.samliothek.lending.adapter.out.member

import com.samliothek.lending.application.port.out.MemberDirectory
import com.samliothek.lending.domain.Borrower
import com.samliothek.member.api.MemberApi
import com.samliothek.shared.ids.MemberId
import org.springframework.stereotype.Component

@Component
internal class MemberDirectoryAdapter(
    private val members: MemberApi,
) : MemberDirectory {
    override fun findById(id: MemberId): Borrower? {
        val member = members.findById(id) ?: return null
        return Borrower(id = member.id, email = member.email, tier = member.tier)
    }
}
