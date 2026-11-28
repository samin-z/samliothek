package com.samliothek.lending.domain.policy

import com.samliothek.shared.MembershipTier

object LendingPolicies {
    const val STANDARD_LOAN_LIMIT = 3
    const val PREMIUM_LOAN_LIMIT = 10
    const val STANDARD_LOAN_DAYS = 14L
    const val PREMIUM_LOAN_DAYS = 28L

    val defaultLoanLimits: Map<MembershipTier, Int> =
        mapOf(
            MembershipTier.STANDARD to STANDARD_LOAN_LIMIT,
            MembershipTier.PREMIUM to PREMIUM_LOAN_LIMIT,
        )

    val defaultLoanPeriodsDays: Map<MembershipTier, Long> =
        mapOf(
            MembershipTier.STANDARD to STANDARD_LOAN_DAYS,
            MembershipTier.PREMIUM to PREMIUM_LOAN_DAYS,
        )

    fun defaultRules(): List<BorrowingRule> =
        listOf(
            LoanLimitRule(defaultLoanLimits),
            NoOverdueLoansRule(),
        )

    fun defaultPeriodPolicy(): LoanPeriodPolicy = TieredLoanPeriodPolicy(defaultLoanPeriodsDays)
}
