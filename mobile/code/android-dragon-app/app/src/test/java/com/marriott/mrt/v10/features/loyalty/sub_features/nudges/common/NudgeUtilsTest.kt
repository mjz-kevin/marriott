package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common

import android.content.SharedPreferences
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.ProfileRefreshNudgePrefs.Keys.getIntervalInDaysForShowingProfileRefreshNudgeKey
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.ProfileRefreshNudgePrefs.Keys.getLastProfilePromotionNudgeForUserInMills
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.Test
import java.util.Calendar

class NudgeUtilsTest : MarriottBaseTest() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val promotionSharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val nudgeUtilsProvider =
            NudgeUtils(authManager, promotionSharedPrefs)

    companion object {
        const val CONFIRMATION_NUMBER = "123456"
    }

    override fun setup() {
        super.setup()
        every { promotionSharedPrefs.edit() } returns mockk(relaxed = true)
        mockkObject(TripUtils)
        registerDefaultValue(TripStatus::class, TripStatus.ACTIVE)

    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(TripUtils)
    }

    @Test
    fun `Given last time seen nudge is 50 days ago and interval days is 45 when check if elapsed to today then return true`() {
        //Given
        every { authManager.customerIdOrEmpty } returns "customerId"
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -50)
        every { promotionSharedPrefs.getLong(any(), 0L) } returns calendar.timeInMillis
        every { promotionSharedPrefs.getInt(any(), 45) } returns 45

        //when
        val result = nudgeUtilsProvider.hasLastSeenProfileRefreshNudgeElapsed()

        //Then
        result isEqualTo true
    }

    @Test
    fun `Given profile refresh nudge shown when reset profile refresh time then called putLong function`() {
        every { authManager.customerIdOrEmpty } returns "customerId"
        every {
            promotionSharedPrefs.edit()
                    .putLong(getLastProfilePromotionNudgeForUserInMills("customerId"), any())
        } returns mockk(relaxed = true)

        //when
        nudgeUtilsProvider.resetProfileRefreshTime()

        //then
        verify {
            promotionSharedPrefs.edit()
                    .putLong(getLastProfilePromotionNudgeForUserInMills("customerId"), any())
        }
    }

    @Test
    fun `Given is updated profile when reset interval days for displaying profile nudges then putInt will be called`() {
        //Given
        every { authManager.customerIdOrEmpty } returns "customerId"
        every {
            promotionSharedPrefs.edit()
                    .putLong(getLastProfilePromotionNudgeForUserInMills("customerId"), any())
        } returns mockk(relaxed = true)

        //when
        nudgeUtilsProvider.resetIntervalDaysOfDisplayProfileRefreshNudge(true)

        //Then
        verify {
            promotionSharedPrefs.edit().putInt(
                    getIntervalInDaysForShowingProfileRefreshNudgeKey("customerId"),
                    any()
            )
        }
    }

    @Test
    fun `Given is not updated profile when reset interval days for displaying profile nudges then putInt will be called`() {
        //Given
        every { authManager.customerIdOrEmpty } returns "customerId"
        every {
            promotionSharedPrefs.edit()
                    .putLong(getLastProfilePromotionNudgeForUserInMills("customerId"), any())
        } returns mockk(relaxed = true)

        //when
        nudgeUtilsProvider.resetIntervalDaysOfDisplayProfileRefreshNudge(false)

        //Then
        verify {
            promotionSharedPrefs.edit().putInt(
                    getIntervalInDaysForShowingProfileRefreshNudgeKey("customerId"),
                    any()
            )
        }
    }

    @Test
    fun `Given the default interval is 45 when set default profile nudge asked days then putInt will be called`() {
        //Given
        every { authManager.customerIdOrEmpty } returns "customerId"
        every {
            promotionSharedPrefs.edit()
                    .putLong(getLastProfilePromotionNudgeForUserInMills("customerId"), any())
        } returns mockk(relaxed = true)

        //when
        nudgeUtilsProvider.setDefaultProfileRefreshNudgeAskDays(45)

        //Then
        verify {
            promotionSharedPrefs.edit().putInt(
                    getIntervalInDaysForShowingProfileRefreshNudgeKey("customerId"),
                    any()
            )
        }
    }

    @Test
    fun `given Dual nudge FF enabled, stay notification not consented when getNudgeViewType called then DUAL_NUDGE Nudge View Type returned`() {
        //given
        val userInfoModel = DataDefaults.defaultData<UserInfoModel>().copy(
                isNotificationSubscribed = false
        )

        every { authManager.customerIdOrEmpty } returns "customerId"
        every { promotionSharedPrefs.getLong(any(), 0) } returns 0

        //when
        val result = nudgeUtilsProvider.getNudgeViewType(
                userInfo = userInfoModel,
                isDualNudgeEnabled = true,
                isMarketingNudgeEnabled = false
        )

        //then
        result isInstanceOf NudgeViewType.DUAL_NUDGE::class.java
    }

    @Test
    fun `given Dual and Market nudge FF disabled when getNudgeViewType called then NONE Nudge View Type returned`() {
        //given
        val userInfoModel = DataDefaults.defaultData<UserInfoModel>().copy(
                isNotificationSubscribed = false,
                isSubscribedForOffer = false
        )

        every { authManager.customerIdOrEmpty } returns "customerId"
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        every { promotionSharedPrefs.getLong(any(), 0) } returns calendar.timeInMillis

        //when
        val result = nudgeUtilsProvider.getNudgeViewType(
                userInfo = userInfoModel,
                isDualNudgeEnabled = false,
                isMarketingNudgeEnabled = false
        )

        //then
        result isInstanceOf NudgeViewType.NONE::class.java
    }

    @Test
    fun `given Marketing nudge FF enabled, stay notification consented, Marketing not consented when getNudgeViewType called and there are no active trips then MARKETING_NUDGE Nudge View Type returned`() {
        //given
        val userInfoModel = DataDefaults.defaultData<UserInfoModel>().copy(
                isNotificationSubscribed = true,
                isSubscribedForOffer = false
        )
        every { authManager.customerIdOrEmpty } returns "customerId"

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        every { promotionSharedPrefs.getLong(any(), 0) } returns calendar.timeInMillis
        //when
        val result = nudgeUtilsProvider.getNudgeViewType(
                userInfo = userInfoModel,
                isDualNudgeEnabled = false,
                isMarketingNudgeEnabled = true,
                anyActiveTrips = false
        )

        //then
        result isInstanceOf NudgeViewType.MARKETING_NUDGE::class.java
    }

    @Test
    fun `given Marketing nudge FF enabled, stay notification consented, Marketing not consented when getNudgeViewType called and there are active trips then NONE Nudge View Type returned`() {
        //given
        val userInfoModel = DataDefaults.defaultData<UserInfoModel>().copy(
                isNotificationSubscribed = true,
                isSubscribedForOffer = false
        )
        every { authManager.customerIdOrEmpty } returns "customerId"

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        every { promotionSharedPrefs.getLong(any(), 0) } returns calendar.timeInMillis
        //when
        val result = nudgeUtilsProvider.getNudgeViewType(
                userInfo = userInfoModel,
                isDualNudgeEnabled = false,
                isMarketingNudgeEnabled = true,
                anyActiveTrips = true
        )

        //then
        result isInstanceOf NudgeViewType.NONE::class.java
    }

}
