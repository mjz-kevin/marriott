package com.marriott.mrt.v10.core.util.upsell

import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.common.StretchMessageUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.common.StretchMessageUtils.getStretchMessagingType
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.Test

class StretchMessageUtilsTest : MarriottBaseTest() {

    override fun setup() {
        super.setup()
        mockkObject(StretchMessageUtils)
    }

    override fun tearDown() {
        unmockkObject(StretchMessageUtils)
        super.tearDown()
    }

    @Test
    fun `given ambassador user when nights is at nights for next level then expect stretch message is type NONE`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NONE
        val user = getAmbassadorUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 3,
                eliteNightsToRenewCurrentLevel = 3,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given ambassador user when nights is above nights for next level then expect stretch message is type NONE`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NONE
        val user = getAmbassadorUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 10,
                eliteNightsToRenewCurrentLevel = 3,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given stretch message FF is false then expect stretch message is type NONE`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NONE
        val user = getAmbassadorUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 5,
                eliteNightsToRenewCurrentLevel = 5,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = false
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given titanium user when nights is at nights for next level then expect stretch message is type RENEWAL STRETCH`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.RENEWAL
        val user = getTitaniumUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 5,
                eliteNightsToRenewCurrentLevel = 5,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given titanium user when nights is above nights for next level then expect stretch message is type NONE`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NONE
        val user = getTitaniumUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 10,
                eliteNightsToRenewCurrentLevel = 10,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given silver user when nights is above nights for next level then expect stretch message is type NONE`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NONE
        val user = getSilverUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 10,
                eliteNightsToRenewCurrentLevel = 10,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given silver user when nights is at nights for next level then expect stretch message is type RENEWAL STRETCH`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.RENEWAL
        val user = getSilverUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 5,
                eliteNightsToRenewCurrentLevel = 5,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given silver member AND silver lifetime when next level nights AND renew nights is within stretch then expect NEXT_LEVEL`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NEXT_LEVEL
        val user = getSilverLevelAndSilverLifetimeUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 5,
                eliteNightsToRenewCurrentLevel = 5,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given silver member AND silver lifetime when next level nights is within stretch AND renew nights is NOT within stretch then expect NEXT_LEVEL`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NEXT_LEVEL
        val user = getSilverLevelAndSilverLifetimeUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 5,
                eliteNightsToRenewCurrentLevel = 10,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given silver member AND silver lifetime when next level nights AND renew nights is NOT within stretch then expect NONE`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NONE
        val user = getSilverLevelAndSilverLifetimeUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 10,
                eliteNightsToRenewCurrentLevel = 10,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    @Test
    fun `given silver member AND silver lifetime when next level nights is NOT within stretch AND renew nights is within stretch then expect NONE`() {
        // given
        val expected = StretchMessageUtils.StretchMessageType.NONE
        val user = getSilverLevelAndSilverLifetimeUserRewards()

        // when
        val result = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = 10,
                eliteNightsToRenewCurrentLevel = 5,
                currentLevel = user.currentLevelType,
                eliteLifetimeLevel = user.eliteLifeTimeLevelCode ?: "",
                isStretchMessageEnabled = true
        )

        // then
        result isEqualTo expected
    }

    private fun getAmbassadorUserRewards(): UserRewardsModel = defaultData<UserRewardsModel>().copy(
            currentLevelType = "PFS"
    )

    private fun getTitaniumUserRewards(): UserRewardsModel = defaultData<UserRewardsModel>().copy(
            currentLevelType = "PPC"
    )

    private fun getSilverUserRewards(): UserRewardsModel = defaultData<UserRewardsModel>().copy(
            currentLevelType = "SAC"
    )

    private fun getSilverLevelAndSilverLifetimeUserRewards(): UserRewardsModel =
            defaultData<UserRewardsModel>().copy(
                    currentLevelType = "SAC",
                    eliteLifeTimeLevelCode = "SLR"
            )
}
