package com.samliothek.lending.adapter.out.persistence

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.annotation.Version
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Table("loans")
internal data class LoanRecord(
    @Id val id: UUID,
    @Column("copy_id") val copyId: UUID,
    @Column("member_id") val memberId: UUID,
    @Column("checked_out_at") val checkedOutAt: Instant,
    @Column("due_on") val dueOn: LocalDate,
    @Column("returned_at") val returnedAt: Instant? = null,
    @ReadOnlyProperty
    @Column("created_at")
    val createdAt: Instant? = null,
    /** Null marks a new aggregate so client-assigned UUIDs still INSERT. */
    @Version val version: Long? = null,
)
