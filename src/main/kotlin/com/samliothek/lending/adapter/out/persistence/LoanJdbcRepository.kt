package com.samliothek.lending.adapter.out.persistence

import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import java.util.UUID

internal interface LoanJdbcRepository : CrudRepository<LoanRecord, UUID> {
    @Query(
        """
        SELECT * FROM loans
        WHERE member_id = :memberId AND returned_at IS NULL
        ORDER BY checked_out_at DESC
        """,
    )
    fun findActiveByMemberId(
        @Param("memberId") memberId: UUID,
    ): List<LoanRecord>

    @Query(
        """
        SELECT * FROM loans
        WHERE member_id = :memberId AND returned_at IS NULL
        ORDER BY checked_out_at DESC
        FOR UPDATE
        """,
    )
    fun findActiveByMemberIdForUpdate(
        @Param("memberId") memberId: UUID,
    ): List<LoanRecord>

    @Query(
        """
        SELECT * FROM loans
        WHERE (:memberId IS NULL OR member_id = :memberId)
          AND (:activeOnly = FALSE OR returned_at IS NULL)
        ORDER BY checked_out_at DESC
        LIMIT :limit OFFSET :offset
        """,
    )
    fun findPage(
        @Param("memberId") memberId: UUID?,
        @Param("activeOnly") activeOnly: Boolean,
        @Param("limit") limit: Int,
        @Param("offset") offset: Int,
    ): List<LoanRecord>
}
