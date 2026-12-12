package com.marriott.mrt.v10.features.common.fraud_mitigation

import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository

/**
 * The Default FraudMitigationManager implementation. Used as described by the FraudMitigationManager, this should be created and used in places where you want to manage multiple fraud mitigation scenarios.
 */
class DefaultFraudMitigationManager(
        private val featureFlagRepository: FeatureFlagRepository,
) : FraudMitigationManager {

    override val fraudScenarios: MutableMap<String, FraudMitigationManager.FraudScenario> = HashMap()

    override fun registerFraudScenarios(vararg fraudScenarios: FraudMitigationManager.FraudScenario) {
        fraudScenarios.forEach {
            this.fraudScenarios[it.name] = it
        }
    }

    override suspend fun isFraudRisk(
            ignoreFeatureFlags: Boolean,
    ): Boolean {
        if (fraudScenarios.isEmpty()) {
            TLogger.e("DefaultFraudMitigationManager", "No FraudScenarios registered when calling isFraudRisk!")
        }

        return fraudScenarios.values.any {
            // check if the feature flag is enabled, if flag is null it defaults to true
            val scenarioEnabled = it.featureFlag?.let { featureFlag ->
                featureFlagRepository.isFlagEnabled(featureFlag)
            } ?: true || ignoreFeatureFlags // allow ignoring of feature flags

            scenarioEnabled && it.calculateFraudRisk()
        }
    }
}
