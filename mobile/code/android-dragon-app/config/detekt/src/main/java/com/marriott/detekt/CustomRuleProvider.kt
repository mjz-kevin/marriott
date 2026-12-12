package com.marriott.detekt

import com.marriott.detekt.rules.CustomChainWrappingRule
import com.marriott.detekt.rules.LongComposableMethod
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

class CustomRuleProvider : RuleSetProvider {

    override val ruleSetId = "custom-rules"

    override fun instance(config: Config) =
        RuleSet(
            id = ruleSetId,
            rules = listOf(
                LongComposableMethod(config),
                CustomChainWrappingRule(config),
            )
        )
}
