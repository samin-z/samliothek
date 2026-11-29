package com.samliothek.member

import com.samliothek.member.api.MemberApi
import com.samliothek.member.api.MemberView
import com.samliothek.member.application.port.out.MemberDirectory
import com.samliothek.shared.ids.MemberId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
internal class MemberApiService(
    private val members: MemberDirectory,
) : MemberApi {
    @Transactional(readOnly = true)
    override fun findById(id: MemberId): MemberView? = members.findById(id)?.let { MemberView(id = it.id, tier = it.tier) }
}
