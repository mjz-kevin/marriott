package com.marriott.mrt.v10.features.trips.common.util.trip_utils

import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelCode
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.clearAllMocks
import io.mockk.unmockkAll
import org.junit.Test

/**
 * Unit testing for elite benefits welcome gift logic.
 */
class TripUtilsWelcomeGiftTest : MarriottBaseTest() {

    private lateinit var tripDetails: TripDetailsModel
    private lateinit var userRewards: UserRewardsModel
    private lateinit var propertyInfo: PropertyInfoModel
    private lateinit var configModel: ConfigModel

    companion object {
        private const val PROPERTY_CODE = "WASBD"
        private const val BRAND_CODE = BrandConstants.BRAND_MC
    }

    override fun setup() {
        super.setup()

        propertyInfo = FakeModels.propertyInfoModel(
                brandCode = BRAND_CODE,
                propertyCode = PROPERTY_CODE,
                participatesInRewardsProgram = true
        )

        userRewards = FakeModels.userRewardsModel(currentLevelCode = LevelCode.PLATINUM)

        tripDetails = FakeModels.tripDetailsMock(isOTA = false)

        configModel = FakeModels.configModel(
                noWelcomeGiftBrands = listOf("AR", "AC", "BG", "BR"),
                noRewardsParticipationProperties = listOf("ASERA,STTRS,SFORF,RNORT"),
                noEliteGiftUpgradeProperties = listOf("ASERA,STTRS,SFORF,RNORT")
        )
    }

    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()

    }

    /**
     * Unit tests for [TripUtils.isWelcomeGiftEligible]
     */

    @Test
    fun `Given current level code is basic, then guest is NOT eligible for welcome gift`() {
        userRewards = userRewards.copy(currentLevelCode = LevelCode.BASIC)

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo false
    }

    @Test
    fun `Given current level code is silver, then guest is NOT eligible for welcome gift`() {
        userRewards = userRewards.copy(currentLevelCode = LevelCode.SILVER)

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo false
    }

    @Test
    fun `Given reservation is OTA, then guest is NOT eligible for welcome gift`() {
        tripDetails = tripDetails.copy(isOTA = true)

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo false
    }

    @Test
    fun `Given property does not participate in rewards program, then guest is NOT eligible for welcome gift`() {
        propertyInfo = propertyInfo.copy(participatesInRewardsProgram = false)

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo false
    }

    @Test
    fun `Given brand is excluded from welcome gift elite benefit, then guest is NOT eligible for welcome gift`() {
        configModel = configModel.copy(noWelcomeGiftBrands = listOf(BRAND_CODE))

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo false
    }

    @Test
    fun `Given property is excluded from elite gift upgrades, then guest is NOT eligible for welcome gift`() {
        configModel = configModel.copy(noEliteGiftUpgradeProperties = listOf(PROPERTY_CODE))

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo false
    }

    @Test
    fun `Given property is excluded from rewards participation, then guest is NOT eligible for welcome gift`() {
        configModel = configModel.copy(noRewardsParticipationProperties = listOf(PROPERTY_CODE))

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo false
    }

    @Test
    fun `Given all welcome gift conditions are met for gold member, then guest is eligible for welcome gift`() {
        userRewards = userRewards.copy(currentLevelCode = LevelCode.GOLD)

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo true
    }

    @Test
    fun `Given all welcome gift conditions are met for platinum member, then guest is eligible for welcome gift`() {
        userRewards = userRewards.copy(currentLevelCode = LevelCode.PLATINUM)

        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
        result isEqualTo true
    }
}
