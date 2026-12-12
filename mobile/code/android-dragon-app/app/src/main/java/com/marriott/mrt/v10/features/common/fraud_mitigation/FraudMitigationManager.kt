package com.marriott.mrt.v10.features.common.fraud_mitigation

import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry

/**
 * This manager is used to compile together FraudScenarios and provide methods to evaluate fraud risk.
 * To use you will want to create a FraudMitigationManager and register your scenarios using registerFraudScenarios.
 * After you have registered your scenarios you can use isFraudRisk to test if given the scenarios you provided fraud risk has been detected.
 * If you want to ignore featureFlags you can set the optional parameter ignoreFeatureFlags to true.
 * Similarly in the case of analytics where you want to ignore any feature flags you can call isFraudRiskForAnalytics instead.
 */
interface FraudMitigationManager {
    val fraudScenarios: MutableMap<String, FraudScenario>

    fun registerFraudScenarios(vararg fraudScenarios: FraudScenario)

    /**
     * Given the registered scenarios this returns true when those scenarios present a risk of fraud.
     */
    suspend fun isFraudRisk(ignoreFeatureFlags: Boolean = false): Boolean

    /**
     * An abstract that defines the structure of a FraudScenario, should be extended when you want to create a new scenario.
     *
     * @param name a unique name to this Scenario
     * @param featureFlag an optional FeatureFlagEntry for this scenario.
     */
    abstract class FraudScenario(
            val name: String,
            val featureFlag: FeatureFlagEntry?,
    ) {
        abstract fun calculateFraudRisk(): Boolean
    }
}
