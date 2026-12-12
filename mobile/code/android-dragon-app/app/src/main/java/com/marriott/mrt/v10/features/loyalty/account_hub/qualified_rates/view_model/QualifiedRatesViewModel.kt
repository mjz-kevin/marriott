package com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model

import androidx.lifecycle.viewModelScope
import com.apollographql.apollo3.api.http.DefaultHttpRequestComposer.Companion.appendQueryParameters
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.UserRelationshipRepository
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.observeUserRelationships
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.web.seamless_auth.QRV_PORTAL_IS_BOOKING_QUERY_PARAM
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QualifiedRatesViewModel @Inject constructor(
    private val userRelationshipRepository: UserRelationshipRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val configRepository: ConfigRepository,
    private val contentResolver: MRTContentResolver,
    private val qualifiedRateAnalytics: QualifiedRateAnalytics
) : MarriottBaseComposeViewModel<QualifiedRatesState, QualifiedRatesEvent, QualifiedRatesIntent>(
    qualifiedRateAnalytics
) {

    private var isQrvCorporateEnabled =
        FeatureFlagEntry.MRT_LOYALTY_CORPORATE_QUALIFIED_RATE_VALIDATION.defaultValueAsBoolean

    init {
        loadFeatureFlags()
        loadUserRelationships()
    }

    override fun buildInitialState() = QualifiedRatesState()

    override fun processIntent(intent: QualifiedRatesIntent) {
        when (intent) {
            is QualifiedRatesIntent.NavigateToWeb -> {
                qualifiedRateAnalytics.trackManageRateClick()
                intent.configKey.processUrl()
            }

            is QualifiedRatesIntent.NavigateBack -> {
                sendEvent(QualifiedRatesEvent.NavigateBack)
            }
        }
    }

    private fun loadFeatureFlags() = viewModelScope.launch {
        isQrvCorporateEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_LOYALTY_CORPORATE_QUALIFIED_RATE_VALIDATION
        )
    }

    private fun loadUserRelationships() = viewModelScope.launch {
        val userRelationshipModel =
            userRelationshipRepository
                .getUserRelationships(isQrvCorporateEnabled)
                .observeUserRelationships()
                .filterTerminalValues()
                .first()
                .value()

        if (userRelationshipModel != null) {
            updateState {
                copy(
                    qualifiedRates = userRelationshipModel.rates.map {
                        QualifiedRateData(
                            rateName = it.description,
                            manageRateConfigKey = it.manageRateUrlConfigKey
                        )
                    }
                )
            }
        } else {
            // handle error state?
        }
    }

    private fun String.processUrl() = viewModelScope.launch {
        val configModel = configRepository.config().firstOrNull()
        configModel?.getFullMobileNativeAppLink(
            key = this@processUrl,
            contentResolver = contentResolver
        )?.let {
            sendEvent(
                QualifiedRatesEvent.NavigateToWeb(
                    if (this@processUrl == ConfigModelKeys.KEY_QRV_PORTAL_CORPORATE_URL) {
                        // Required to append isBooking query parameter for qrv portal front end logic
                        it.appendQueryParameters(
                            mapOf(
                                Pair(
                                    QRV_PORTAL_IS_BOOKING_QUERY_PARAM,
                                    false.toString()
                                )
                            )
                        )
                    } else {
                        it
                    }
                )
            )
        }
    }
}
