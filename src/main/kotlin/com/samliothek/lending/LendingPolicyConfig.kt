package com.samliothek.lending

import com.samliothek.lending.domain.policy.BorrowingRule
import com.samliothek.lending.domain.policy.LendingPolicies
import com.samliothek.lending.domain.policy.LoanPeriodPolicy
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
internal class LendingPolicyConfig {
    @Bean
    fun borrowingRules(): List<BorrowingRule> = LendingPolicies.defaultRules()

    @Bean
    fun loanPeriodPolicy(): LoanPeriodPolicy = LendingPolicies.defaultPeriodPolicy()
}
