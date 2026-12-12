package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view

/**
 * This class is a wrapper class of PasswordRulesTileListItem.
 * In app/src/main/res/layout/password_rules_layout_10.xml, this class is used as a parameter.
 * Earlier a viewModel was used while implementing Join Screen.
 * This has caused a issue in reuse of that code while integrating with Activate Account screen.
 * Basically we need a List. But declaring a List as variable inside
 * app/src/main/res/layout/password_rules_layout_10.xml was challenging.
 * So wrapped it into a class and used it.
 *
 * @param passwordRulesList - List of Password Rules fetched from ConfigRepository
 */

data class PasswordRulesListWrapper(
        var passwordRulesList: List<PasswordRulesTileListItem> = emptyList()
)
