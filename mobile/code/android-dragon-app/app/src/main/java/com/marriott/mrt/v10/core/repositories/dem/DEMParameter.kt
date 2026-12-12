package com.marriott.mrt.v10.core.repositories.dem

import androidx.annotation.RawRes
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.getNewPromotions
import com.marriott.mrt.v10.core.persistence.models.user.getRegisteredPromotions
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_POINT_RANGE
import com.marriott.mrt.v10.core.util.RewardLevelTypes

/**
 * This class intended to create Mbox request for each adobe call..
 */
class DEMParameter private constructor(
        val targetName: String,
        @RawRes val defaultContentFileId: Int = 0,
        val position: Int = 0,
        val adobeParams: Map<String, String>,
        val loadFromUXL: Boolean,
        val adobeSourceParameters: Map<String?, Any?>,
        val loadCustomizeSourceContent: Boolean = false
) {
    class Builder {
        private val map = mutableMapOf<String, String>()
        private lateinit var mBox: String
        private var position: Int = -1
        private var loadFromUXL: Boolean = false
        private var adobeSourceParameters: Map<String?, Any?> = emptyMap()
        private var loadCustomizeSourceContent: Boolean = false

        @RawRes
        private var defaultFileId: Int = 0

        private fun setMbox(mbox: String, @RawRes defaultFile: Int, pos: Int = 0): Builder {
            this.mBox = mbox
            this.defaultFileId = defaultFile
            this.position = pos
            return this
        }

        fun setMbox(mbox: TargetMbox.Home): Builder {
            return setMbox(mbox.mbox, mbox.localResourceId, mbox.position)
        }

        fun setMbox(mbox: TargetMbox.Booking): Builder {
            return setMbox(mbox.mbox, mbox.localResourceId, mbox.position)
        }

        fun setMbox(mbox: TargetMbox.Trips): Builder {
            return setMbox(mbox.mbox, mbox.localResourceId)
        }

        fun setMbox(mbox: TargetMbox.MyAccount): Builder {
            return setMbox(mbox.mbox, mbox.localResourceId, mbox.position)
        }

        fun setMbox(mbox: TargetMbox.SelectPaymentInfo): Builder {
            return setMbox(mbox.mbox, 0)
        }

        fun setMbox(mbox: TargetMbox.ReservationConfirmation): Builder {
            return setMbox(mbox.mbox, 0)
        }

        fun setMbox(mbox: TargetMbox.HotelDetails): Builder {
            return setMbox(mbox.mbox, 0)
        }

        fun setMbox(mbox: TargetMbox.Cobrand): Builder {
            return setMbox(mbox.mbox, mbox.localResourceId, mbox.position)
        }

        fun setMbox(mbox: TargetMbox.Onboarding): Builder {
            return setMbox(mbox.mbox, 0)
        }

        fun setMbox(mbox: TargetMbox.Benefits): Builder {
            return setMbox(mbox.mbox, 0)
        }

        fun setMbox(mbox: TargetMbox.LaunchAds): Builder {
            return setMbox(mbox.mbox, 0)
        }

        fun setMbox(mbox: TargetMbox.Discover): Builder {
            return setMbox(mbox.mbox, 0)
        }

        // TODO Change function signature to take in TargetMbox enum class when we get keys from dme
        fun setMbox(mbox: String): Builder {
            return setMbox(mbox, 0)
        }

        // Add property to MBox
        fun addTargetProperty(propertyName: String, propertyValue: String): Builder {
            map.apply {
                put(propertyName, propertyValue)
            }
            return this
        }

        fun addTargetProperty(propertyName: String, propertyValue: Int): Builder {
            map.apply {
                if (propertyName == KEY_MRT_MEMBER_POINT_RANGE) {
                    put(propertyName, pointRange(propertyValue.toLong()))
                } else {
                    put(propertyName, propertyValue.toString())
                }
            }
            return this
        }

        fun addTargetProperty(propertyName: String, propertyValue: Double): Builder {
            map.apply {
                put(propertyName, propertyValue.toString())
            }
            return this
        }

        fun addTargetParams(
                daysSinceJoining: Int?,
                userRewards: UserRewardsModel?,
                promotionId: String?
        ): Builder {
            userRewards?.let { rewards ->
                daysSinceJoining?.let {
                    addTargetProperty(
                            Companion.Onboarding.DAYS_SINCE_JOINING,
                            it
                    )
                }
                addTargetProperty(
                        KEY_MRT_MEMBER_POINT_RANGE,
                        rewards.availablePoints
                )
                addTargetProperty(
                        Consumer.KEY_MRT_MEMBER_LEVEL,
                        RewardLevelTypes.getRewardsLevel(rewards.currentLevelType).name
                )
                addTargetProperty(
                        Consumer.KEY_MRT_MEMBER_POINT_BALANCE,
                        rewards.availablePoints.getOrDefault()
                )
                addTargetProperty(
                        Consumer.KEY_MRT_MEMBER_NIGHTS_NEXT_LEVEL,
                        rewards.eliteNightsToAchieveNext.getOrDefault()
                )
                addTargetProperty(
                        Consumer.KEY_MRT_MEMBER_LIFE_TIME_STAY,
                        rewards.totalLifeTimeNights.getOrDefault()
                )
                addTargetProperty(
                        Consumer.KEY_MRT_MEMBER_LEVEL_CODE,
                        rewards.currentLevelDescription.getOrDefault()
                )
                addTargetProperty(
                        Consumer.KEY_A_APP_ID,
                        BuildConfig.VERSION_NAME
                )
            }
            addTargetProperty(
                    Consumer.KEY_MRT_MEMBER_REGISTERED_PROMO,
                    promotionId.getOrDefault()
            )
            return this
        }

        /**
         * This function adds DEM params related to Promotions
         */
        fun addPromotionsParams(userPromotionsModel: UserPromotionsModel?): Builder {
            return apply {
                userPromotionsModel?.let {
                    userPromotionsModel.promotions.getNewPromotions()
                            .getPromotionsTargetValue().takeIf { it.isNotEmpty() }?.let {
                                addTargetProperty(Consumer.KEY_MRT_ELIGIBLE_PROMOTIONS, it)
                            }

                    userPromotionsModel.promotions.getRegisteredPromotions()
                            .getPromotionsTargetValue().takeIf { it.isNotEmpty() }?.let {
                                addTargetProperty(Consumer.KEY_MRT_REGISTERED_PROMOTIONS, it)
                            }
                }
            }
        }

        fun addAddressProperty(userInfo: UserInfoModel?): Builder {
            userInfo?.addresses?.takeIf { it.isNotEmpty() }?.first()?.let { address ->
                addTargetProperty(Consumer.KEY_MRT_MEMBER_CITY, address.city)
                addTargetProperty(Consumer.KEY_MRT_MEMBER_COUNTRY, address.country)
            }
            return this
        }

        fun addWishlistCreatedProperty(value: String): Builder {
            addTargetProperty(Consumer.KEY_MRT_WISHLIST_CREATED, value)
            return this
        }

        fun addUserMarketConsentProperty(value: String): Builder {
            addTargetProperty(Consumer.KEY_MRT_MARKETING_CONSENT_PROVIDED, value)
            return this
        }

        fun addRecentlyViewedProperty(value: String): Builder {
            value.takeIf { it.isNotEmpty() }?.let {
                addTargetProperty(Consumer.KEY_MRT_LAST_RECENTLY_VIEWED, it)
            }
            return this
        }

        fun addGPCPreferenceProperty(value: String): Builder {
            addTargetProperty(Consumer.KEY_MRT_GPC8_PREFERENCE_CAPTURED, value)
            return this
        }

        fun addLastPointActivityProperty(value: String): Builder {
            value.takeIf { it.isNotEmpty() }?.let {
                addTargetProperty(Consumer.KEY_MRT_LAST_POINT_ACTIVITY, value)
            }
            return this
        }

        fun addActivePromotionsProperty(value: String): Builder {
            value.takeIf { it.isNotEmpty() }?.let {
                addTargetProperty(Consumer.KEY_MRT_ACTIVE_PROMOTIONS, value)
            }
            return this
        }

        fun addLastPointAccountActivity(activity: UserAccountActivityModel?): Builder {
            if (activity == null) return this
            addLastPointActivityProperty(
                    activity.getFormattedAccountActivitySignal()
            )
            return this
        }

        /**
         * Ability to override the load from uxl parameter. Defaults to false.
         */
        fun loadFromUXL(loadFromUXL: Boolean): Builder {
            this.loadFromUXL = loadFromUXL

            return this
        }

        /**
         * Provide sourceParameters that come from the Adobe Target lineup item. These can provide
         * parameters that need to be passed forward to the DCA/UXL request.
         */
        fun adobeSourceParameters(adobeSourceParams: Map<String?, Any?>): Builder {
            this.adobeSourceParameters = adobeSourceParams
            return this
        }

        private fun addCommonTargetProperties() = with(map) {
            putAll(AdobeUtils.mRequestDictionary)
            put(
                    Application.KEY_MRT_APP_LOCALE,
                    LocaleManager.INSTANCE.getApplicationLocale().toString().replace("_", "-")
            )
        }

        fun loadCustomizeSourceContent(loadCustomizeSourceContent: Boolean): Builder {
            this.loadCustomizeSourceContent = loadCustomizeSourceContent
            return this
        }

        fun build(): DEMParameter {
            //Add required params
            addCommonTargetProperties()
            return DEMParameter(
                    targetName = mBox,
                    defaultContentFileId = defaultFileId,
                    position = position,
                    adobeParams = map,
                    loadFromUXL = loadFromUXL,
                    adobeSourceParameters = adobeSourceParameters,
                    loadCustomizeSourceContent = loadCustomizeSourceContent
            )
        }

        /**
         * We need to send the point range to Target. This method returns the point range user falls into
         */
        private fun pointRange(totalPoints: Long): String = when {
            totalPoints <= 15999 -> "Points Range A"
            totalPoints <= 24999 -> "Points Range B"
            totalPoints <= 49999 -> "Points Range C"
            totalPoints <= 119999 -> "Points Range D"
            totalPoints <= 179999 -> "Points Range E"
            totalPoints <= 299999 -> "Points Range F"
            totalPoints <= 1000000 -> "Points Range G"
            else -> "Points Range H"
        }

        private fun List<PromotionsModel>.getPromotionsTargetValue(): String {
            return joinToString(";") {
                "${it.promotionId}-${it.promotionState}"
            }
        }
    }

    /**
     * Returns the AdobeParams set by the various screens/activities
     * but modifies the response based on overrides within the DebugMenu
     */
    fun getOverriddenAdobeParams(debugRepository: DebugRepository): Map<String, String> {
        return if (!debugRepository.isDebugMenuEnabled.value) {
            adobeParams
        } else {
            adobeParams.replaceWithCustomSelection(debugRepository)
        }
    }

    /**
     * checks to see if the preference is set for the provided parameter. If so, it swaps the
     * default one with the one provided from the debug menu.
     */
    private fun Map<String, String>.replaceWithCustomSelection(
            debugRepository: DebugRepository
    ): Map<String, String> {
        return toMutableMap().mapValues {
            val preferenceValue = debugRepository.getDEMParameterPreference(it.key)
            if (preferenceValue.isNullOrEmpty().not()) {
                preferenceValue ?: it.value
            } else {
                it.value
            }
        }
    }

    override fun toString(): String {
        return targetName
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DEMParameter

        if (targetName != other.targetName) return false
        if (defaultContentFileId != other.defaultContentFileId) return false
        if (adobeParams != other.adobeParams) return false

        return true
    }

    override fun hashCode(): Int {
        var result = targetName.hashCode()
        result = 31 * result + defaultContentFileId
        result = 31 * result + adobeParams.hashCode()
        return result
    }

    companion object {
        // Used in all mboxes
        object Application {
            const val KEY_MRT_APP_LOCALE: String = "mrt.appLocale"
            const val KEY_TRACKING_CONTENT_POSITION: String = "trackingContentPosition"
            const val KEY_TRACKING_DISPLAY_CODE: String = "trackingDisplayCode"
        }

        // Should pass
        object Consumer {
            const val KEY_A_APP_ID: String = "a.AppID"
            const val KEY_MRT_MEMBER_CITY: String = "mrt.memberCity"
            const val KEY_MRT_MEMBER_COUNTRY: String = "mrt.memberCountry"
            const val KEY_MRT_MEMBER_LEVEL: String = "mrt.memberLevel"
            const val KEY_MRT_MEMBER_LEVEL_CODE: String = "mrt.memberLevelCode"
            const val KEY_MRT_MEMBER_POINT_RANGE: String = "mrt.memberPointsRange"
            const val KEY_MRT_MEMBER_POINT_BALANCE: String = "mrt.memberPointsBalance"
            const val KEY_MRT_MEMBER_NIGHTS_NEXT_LEVEL: String = "mrt.memberNightsNextLevel"
            const val KEY_MRT_MEMBER_REGISTERED_PROMO: String = "mrt.memberRegisteredPromo"
            const val KEY_MRT_MEMBER_LIFE_TIME_STAY: String = "mrt.memberLifetimeStays"
            const val KEY_MRT_WISHLIST_CREATED: String = "mrt.wlCreated"
            const val KEY_MRT_MARKETING_CONSENT_PROVIDED: String = "mrt.marketingConsentProvided"
            const val KEY_MRT_LAST_RECENTLY_VIEWED: String = "mrt.lastRecentlyViewedProperty"
            const val KEY_MRT_GPC8_PREFERENCE_CAPTURED: String = "mrt.gpc8PreferenceCapture"
            const val KEY_MRT_LAST_POINT_ACTIVITY: String = "mrt.latestPointActivity"
            const val KEY_MRT_ACTIVE_PROMOTIONS: String = "mrt.activePromoStatus"
            const val KEY_MRT_ELIGIBLE_PROMOTIONS = "mrt.eligiblepromotions"
            const val KEY_MRT_REGISTERED_PROMOTIONS = "mrt.registeredpromotions"
        }

        object Reservation {
            const val KEY_MARSHA_CODE: String = "marsha"
            const val KEY_MRT_BRAND_CODE: String = "mrt.brandCode"
            const val KEY_MRT_END_DATE: String = "mrt.endDate"
            const val KEY_MRT_PROPERTY_CITY: String = "mrt.propertyCity"
            const val KEY_MRT_PROPERTY_COUNTRY: String = "mrt.propertyCountry"
            const val KEY_MRT_IS_SMB_MBOX: String = "mrt.isSMB"
            const val KEY_MRT_PROPERTY_CODE: String = "mrt.propertyCode"
            const val KEY_MRT_DAYS_TO_CHECK_IN: String = "mrt.daysToCheckin"
            const val KEY_MRT_STAY_STATUS: String = "mrt.tripStatus"
        }

        object Cobrand {
            const val KEY_ALT_CUST_ID = "altcustID"
            const val KEY_RPC_CODE = "rpcCode"
            const val KEY_OFFER_CODE = "offerCode"
            const val KEY_SPECIAL_MESSAGES = "specialMessage"
            const val KEY_MVP_MIGRATION = "isMVPMigrationContent"
            const val KEY_ECID = "ECID"
            const val KEY_CURRENCY_CODE: String = "currencyCode"
            const val KEY_CHASE_DAO_SUPPORTED = "isChaseDAOSupported"
            const val KEY_REQUEST_DCA = "isDCAEnabled"
            const val KEY_FEATURE_ENABLED = "featureEnabled"
            const val KEY_SPOTLIGHT_EXPANDABLE_READY = "expandableReady"
            const val KEY_SPOTLIGHT_SMALL_BANNER_EXPANDABLE = "smallBannerExpandable"
            const val KEY_PHOENIX_URL_SUPPORTED = "phoenix"
            const val KEY_TRIP_ID = "tripId"
        }

        object SourceSystems {
            const val SOURCE_SYSTEM_ADOBE = "InlineMarketingContent"
            const val SOURCE_SYSTEM_COBRAND = "CoBrandDigitalServices"
            const val SOURCE_SYSTEM_COBRAND_DCA = "DCACobrandDigitalServices"
        }

        object SourceParameters {
            const val KEY_CELL = "cell"
        }

        object Onboarding {
            const val DAYS_SINCE_JOINING = "mrt.daysSinceJoining"
        }
    }
}
