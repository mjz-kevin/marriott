package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AccountScreen
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_NONE
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_NOW
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.services.CustomizeDemContentService
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.QuickAccessItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.MyAccountSignedOutAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.RedeemEarnContent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutEvents.NavigateToBenefitDetail
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutEvents.NavigateToCreateAccount
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutEvents.NavigateToSignIn
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutEvents.OnQuickAccessItemClicked
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutEvents.SwitchAppearanceLightStatusBars
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MyAccountSignedOutViewModel @Inject constructor(
    private val configRepository: ConfigRepository,
    private val contentResolver: MRTContentResolver,
    private val authManager: AuthManager,
    private val customizeDemContentService: CustomizeDemContentService,
    private val analytics: MyAccountSignedOutAnalytics,
) : MarriottBaseComposeViewModel<MyAccountSignedOutState, MyAccountSignedOutEvents, MyAccountSignedOutIntent>(
    baseAnalytics = analytics,
) {

    override fun buildInitialState() = MyAccountSignedOutState()

    init {
        initData()
        observeSignInStatus()
        loadPointsContent()
    }

    override fun processIntent(intent: MyAccountSignedOutIntent) {
        when (intent) {
            is MyAccountSignedOutIntent.NavigateToBenefitDetail ->
                onBenefitDetailClicked(intent.levelType)

            MyAccountSignedOutIntent.NavigateToJoin ->
                onJoinButtonClicked()

            MyAccountSignedOutIntent.NavigateToSignIn ->
                onSignInButtonClicked()

            is MyAccountSignedOutIntent.SwitchAppearanceLightStatusBars ->
                sendEvent(SwitchAppearanceLightStatusBars(intent.isAppearanceLightStatusBars))

            is MyAccountSignedOutIntent.OnQuickAccessItemClicked ->
                onQuickAccessItemClicked(intent.type)

            is MyAccountSignedOutIntent.OnMerchandisingClick ->
                onMerchandisingClick(
                    index = intent.index,
                    brandContent = intent.item,
                    mbox = intent.mbox,
                )

            is MyAccountSignedOutIntent.OnMerchandisingImpression ->
                onMerchandisingImpression(
                    index = intent.index,
                    brandContent = intent.item,
                    mbox = intent.mbox,
                )
        }
    }

    private fun loadPointsContent() = viewModelScope.launch(Dispatchers.IO) {
        /** DEFAULT EXPIRY POLICY  **/
        val targetExpiryPolicy: ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_NOW) }

        val targetRefreshPolicy: ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_NONE) }

        val redeemsDeferred = async {
            customizeDemContentService.fetchCustomizeSourceContent<RedeemEarnContent>(
                mbox = TargetMbox.AccountSignout.REDEEM.mbox,
                localResourceId = TargetMbox.AccountSignout.REDEEM.localResourceId,
                transactionTag = AccountScreen.TRANSACTION,
                hasExpired = targetExpiryPolicy,
                shouldRefresh = targetRefreshPolicy,
            )
        }
        val earnsDeferred = async {
            customizeDemContentService.fetchCustomizeSourceContent<RedeemEarnContent>(
                mbox = TargetMbox.AccountSignout.EARN.mbox,
                localResourceId = TargetMbox.AccountSignout.EARN.localResourceId,
                transactionTag = AccountScreen.TRANSACTION,
                hasExpired = targetExpiryPolicy,
                shouldRefresh = targetRefreshPolicy,
            )
        }

        val redeems = redeemsDeferred.await()
        val earns = earnsDeferred.await()
        updateState {
            copy(
                redeemEarnItems = redeemEarnItems.copy(
                    redeems = redeems,
                    earns = earns,
                ),
            )
        }
    }

    fun onMerchandisingClick(
        index: Int,
        brandContent: RedeemEarnContent,
        mbox: String,
    ) {
        analytics.trackDEMTileClick(
            baseAdobeTargetKey = mbox,
            tracking = brandContent.tracking,
            position = index + 1
        )
        sendNavigatingToWebEvent(brandContent.destinationURL.orEmpty(), brandContent.headlineText.orEmpty())
    }

    fun onMerchandisingImpression(
        index: Int,
        brandContent: RedeemEarnContent,
        mbox: String,
    ) {
        analytics.trackDEMTileImpression(
            baseAdobeTargetKey = mbox,
            tracking = brandContent.tracking,
            position = index + 1
        )
    }

    private fun sendNavigatingToWebEvent(url: String, title: String = "") {
        url.nullIfEmpty()?.let {
            val decodedUrl = DeepLinkUtils.decodeUrl(it).trim()
            sendEvent(
                MyAccountSignedOutEvents.NavigateToWeb(
                    url = decodedUrl,
                    title = title
                )
            )
        }
    }

    private fun initData() {
        viewModelScope.launch {
            val configModel = configRepository.config().first()
            updateState {
                copy(
                    memberBenefitItems = memberBenefitItems.copy(
                        benefitsCardItems = initSignedOutMemberLevelItems(
                            ambassadorRevenueLimitsToBeSpent = RewardLevelTypes.getTotalQualifiedSpendAmount(
                                revenueLimitsToBeSpent = configModel.rewardsAccountRequiredLevelRevenue,
                                rewardsLevel = RewardsLevels.AMBASSADOR,
                            ) ?: AMBASSADOR_REVENUE_LIMITS_TO_BE_SPENT_DEFAULT,
                        ),
                    ),
                )
            }
        }
    }

    private fun observeSignInStatus() {
        viewModelScope.launch {
            authManager.signInStatusFlow.collect {
                when (it) {
                    AuthStatus.UserSignedIn -> sendEvent(MyAccountSignedOutEvents.UserSignedIn)
                    AuthStatus.UserNotSignedIn -> sendEvent(MyAccountSignedOutEvents.UserNotSignedIn)
                    else -> Unit
                }
            }
        }
    }

    private fun onJoinButtonClicked() {
        analytics.trackJoinClicked()
        sendEvent(NavigateToCreateAccount)
    }

    private fun onSignInButtonClicked() {
        analytics.trackLoginClicked()
        sendEvent(NavigateToSignIn)
    }

    private fun onBenefitDetailClicked(levelType: RewardsLevels) {
        analytics.trackBenefitClicked()
        sendEvent(NavigateToBenefitDetail(levelType))
    }

    private fun onQuickAccessItemClicked(type: QuickAccessItem.Type) {
        when (type) {
            QuickAccessItem.Type.ACCOUNT_ACTIVITY -> analytics.trackAccountActivityClicked()
            QuickAccessItem.Type.MY_REWARDS -> analytics.trackMyRewardsClicked()
            QuickAccessItem.Type.MY_TRIPS -> analytics.trackTripsClicked()
            QuickAccessItem.Type.WISHLIST -> analytics.trackWishlistClicked()
            QuickAccessItem.Type.CUSTOMER_SUPPORT -> analytics.trackCustomerSupportClicked()
        }

        sendEvent(OnQuickAccessItemClicked(type))
    }

    fun getSupportPhoneNumber(callback: (String) -> Unit) {
        viewModelScope.launch {
            configRepository.config().first().let {
                val phoneNumber = if (LocaleUtils.isCNLocale()) {
                    it.getGenericMobileNativeAppPhoneNumbers(
                        key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                        contentResolver = contentResolver,
                    )
                } else {
                    val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country
                    it.getGenericMobileNativeAppPhoneNumbers(
                        key = currentLocale,
                        contentResolver = contentResolver,
                    )
                }
                callback.invoke(phoneNumber)
            }
        }
    }
}
