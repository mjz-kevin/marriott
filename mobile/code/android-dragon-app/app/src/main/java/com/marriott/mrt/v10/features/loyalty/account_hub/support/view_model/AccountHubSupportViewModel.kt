package com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.AmbassadorConciergeAgentSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.common.EliteSupportPhoneDetails
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSupportInfo
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.view_model.SettingAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AccountHubSupportViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository,
        private val configRepository: ConfigRepository,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver,
        private val settingAnalytics: SettingAnalytics,
        analytics: AccountHubSupportAnalytics
) : MarriottBaseViewModel<AccountHubSupportState, AccountHubSupportEvent>(analytics) {

    private var userRewardsModel: UserRewardsModel? = null

    private var ambAgentModel: AmbassadorConciergeAgentModel? = null

    private var visitHelpCenterUrl: String = ""

    private var helpCenterPhoneNumber: String = ""

    private var titaniumSupportNumberTollFree: String = ""

    private var titaniumSupportNumberDirect: String = ""

    private var ambAnytimePhoneNumberTollFree: String = ""

    private var ambAnytimePhoneNumberDirect: String = ""

    private val userRewardsModelState by lazy {
        userRepository.rewards.observeUser()
                .addTransactionTimerProperty(
                        CrashReporter.CrashReporterConstants.AccountScreen.TRANSACTION,
                        CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
                )
                .filterTerminalValues()
                .filterSignedIn(authManager)
    }

    private val ambAgentModelState by lazy {
        ambassadorPreferencesRepository.getAgentInfo().observedAmbassadorService()
                .filterTerminalValues()
                .filterSignedIn(authManager)
    }

    init {
        loadUserInfo()
        loadAmbassadorInfo()
        viewModelScope.launch { onModelChanged(configRepository.config().first()) }
        loadSupportItems(userRewardsModel)
    }

    override fun buildInitialState() = AccountHubSupportState()

    fun onSupportTileItemClicked(tile: AccountHubSupportTileItem) {
        sendEvent(
                AccountHubSupportEvent.SupportTileClicked(
                        tile
                )
        )
    }

    fun makeConciergeAgentSupportRequest(emailOrNumber: String) {
        sendEvent(
                AccountHubSupportEvent.MakeAmbSupportRequest(
                        emailOrNumber
                )
        )
    }

    fun onBackButtonClicked() {
        sendEvent(
                AccountHubSupportEvent.OnBackClicked
        )
    }

    fun getHelpCenterUrl(): String {
        return visitHelpCenterUrl
    }

    private fun onModelChanged(model: ConfigModel) {
        visitHelpCenterUrl = model.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                contentResolver = contentResolver
        )
        helpCenterPhoneNumber = if (LocaleUtils.isCNLocale()) {
            model.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                    contentResolver = contentResolver
            )
        } else {
            val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country
            model.getGenericMobileNativeAppPhoneNumbers(
                    key = currentLocale,
                    contentResolver = contentResolver
            )
        }
        titaniumSupportNumberTollFree = model.getGenericMobileNativeAppLink(
                key = ConfigModelKeys.KEY_REWARDS_TITANIUM_TOLL_FREE_NUMBER,
                contentResolver = contentResolver
        )
        titaniumSupportNumberDirect = if (LocaleUtils.isCNLocale()) {
            model.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.KEY_REWARDS_TITANIUM_DIRECT_NUMBER,
                    contentResolver = contentResolver
            )
        } else {
            val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country
            model.getGenericMobileNativeAppPhoneNumbers(
                    key = currentLocale,
                    contentResolver = contentResolver
            )
        }
        addAmbNumbers(model)
    }

    private fun addAmbNumbers(model: ConfigModel) {
        if (Locale.getDefault().country.equals(Locale.US.country, true)) {
            ambAnytimePhoneNumberTollFree = model.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.KEY_REWARDS_AMBASSADOR_TOLL_FREE_NUMBER,
                    contentResolver = contentResolver
            )
            ambAnytimePhoneNumberDirect = model.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.KEY_REWARDS_AMBASSADOR_DIRECT_NUMBER,
                    contentResolver = contentResolver
            )
        } else {
            ambAnytimePhoneNumberTollFree = model.getGenericMobileNativeAppPhoneNumbers(
                    key = "${ConfigModelKeys.KEY_REWARDS_AMBASSADOR_TOLL_FREE_NUMBER}_${Locale.getDefault().country}",
                    contentResolver = contentResolver
            )
            ambAnytimePhoneNumberDirect = model.getGenericMobileNativeAppPhoneNumbers(
                    key = "${ConfigModelKeys.KEY_REWARDS_AMBASSADOR_DIRECT_NUMBER}_${Locale.getDefault().country}",
                    contentResolver = contentResolver
            )
        }
    }

    private fun isNorthAmerica(countryCode: String) =
            countryCode == Locale.US.country || countryCode == Locale.CANADA.country

    private fun loadUserInfo() = viewModelScope.launch {
        userRewardsModelState.collect {
            userRewardsModel = it.value()
        }
    }

    private fun loadAmbassadorInfo() = viewModelScope.launch {
        ambAgentModelState.collect {
            ambAgentModel = it.value()
        }
    }

    private fun loadSupportItems(userRewardsModel: UserRewardsModel?) {
        val supportTileItems: MutableList<AccountHubSupportTileItem> = mutableListOf()
        val ambassadorSupportInfo = if (RewardLevelTypes.isAmbassador(userRewardsModel?.currentLevelType)) {
            createAmbassadorComponent()
        } else null

        supportTileItems.add(
            AccountHubSupportTileItem(
                    tileType = AccountHubSupportTileItemTypes.VISIT_HELP_CENTER,
                    tileText = R.string.VISIT_HELP_CENTER_TEXT
            )
        )

        if (RewardLevelTypes.isTitanium(userRewardsModel?.currentLevelType) && isNorthAmerica(Locale.getDefault().country)) {
            supportTileItems.add(createTitaniumSupportTileItem())
        }

        updateState {
            copy(ambassadorSupportInfo = ambassadorSupportInfo,
                 supportItems = supportTileItems)
        }
    }

    private fun createAmbassadorComponent(): AmbassadorSupportInfo {
        val ambPhoneNumbers = EliteSupportPhoneDetails(
            ambAnytimePhoneNumberTollFree,
                    ambAnytimePhoneNumberDirect
        )

        val ambPhoneNumberToDisplay = ambPhoneNumbers.getPhoneNumberToDisplay()

        val isAmbassadorAgentEmpty = ambAgentModel?.agentEmail.isNullOrBlank() ||
                ambAgentModel?.agentNumber.isNullOrBlank() ||
                ambAgentModel?.agentName.isNullOrBlank()

        val agentInfo = if (!isAmbassadorAgentEmpty) {
            ambAgentModel?.let {
                AmbassadorConciergeAgentSupportHubItem(
                        title = it.agentName,
                        numberForAgentName = contentResolver.getString(
                            R.string.CALL_AMBASSADOR_CONCIERGE_AGENT_BODY,
                            it.agentName
                        ),
                        emailForAgentName = contentResolver.getString(
                            R.string.EMAIL_AMBASSADOR_CONCIERGE_AGENT_BODY,
                            it.agentName
                        ),
                        subtitle1 = contentResolver.getString(
                            R.string.AMBASSADOR_CONCIERGE_HEADER_BODY
                        ),
                        subtitle2 = it.agentSupportTime,
                        numberToCallAgent = it.agentNumber,
                        emailToAgent = it.agentEmail,
                        showDetailsByDefault = false
                )
            }
        } else null

        val anyTimeInfo = AmbassadorConciergeAgentSupportHubItem(
                title = contentResolver.getString(R.string.AMBASSADOR_ANYTIME_TEAM_TITLE),
                numberForAgentName = contentResolver.getString(R.string.CALL_AMBASSADOR_SUPPORT_TITLE),
                emailForAgentName = contentResolver.getString(R.string.EMAIL_AMBASSADOR_SUPPORT_TITLE),
                subtitle1 = contentResolver.getString(
                        R.string.AMBASSADOR_ANYTIME_SUPPORT_TITLE_BODY
                ),
                subtitle2 = null,
                numberToCallAgent = ambPhoneNumberToDisplay,
                emailToAgent = contentResolver.getString(R.string.ambassador_support_email),
                showDetailsByDefault = isAmbassadorAgentEmpty
        )
        return AmbassadorSupportInfo(
                anyTimeInfo,
                agentInfo,
        )
    }

    private fun createTitaniumSupportTileItem(): AccountHubSupportTileItem {
        return AccountHubSupportTileItem(
                tileType = AccountHubSupportTileItemTypes.TITANIUM_SUPPORT,
                tileText = R.string.TITANIUM_SERVICE,
                endIcon = R.drawable.ic_call_10,
                bodyPhoneNumber = if (titaniumSupportNumberTollFree.isBlank().not()) {
                    titaniumSupportNumberTollFree
                } else {
                    titaniumSupportNumberDirect
                }
        )
    }
}
