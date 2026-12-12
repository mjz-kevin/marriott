package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailStretchMessageUtils
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

class NightsDetailStretchMessageUtilsTest : MarriottBaseTest() {
    val contentResolver: MRTContentResolver = mockk(relaxed = true)

    @Test
    fun `given user is ambassador with 200 nights and 1000 total spend when creating stretch message then renewal stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_PAGE_RENEW_AMBASSADOR,
                    0,
                    22000
            )
        } returns "Ambassador Renewal Message"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_CONTINUE_AS_LABEL,
                    "Ambassador Elite"
            )
        } returns "Continue as Ambassador Elite"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 0,
                currentLevelTypeDescription = "Ambassador Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 22000,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 0,
                currentLevelTypeDescription = "Ambassador Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 22000,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 0,
                currentLevelTypeDescription = "Ambassador Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 22000,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // then
        stretchMessage isEqualTo "Ambassador Renewal Message"
        stretchLabel isEqualTo "Continue as Ambassador Elite"
        stretchIcon isEqualTo R.drawable.ic_next_level_renew_10
    }

    @Test
    fun `given user is ambassador with 80 nights and 25000 total spend when creating stretch message then renewal stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_PAGE_RENEW_AMBASSADOR,
                    20,
                    25000
            )
        } returns "Ambassador Renewal Message"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_CONTINUE_AS_LABEL,
                    "Ambassador Elite"
            )
        } returns "Continue as Ambassador Elite"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 20,
                nightsToAchieveNextLevel = 0,
                currentLevelTypeDescription = "Ambassador Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 25000,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 20,
                nightsToAchieveNextLevel = 0,
                currentLevelTypeDescription = "Ambassador Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 25000,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 20,
                nightsToAchieveNextLevel = 0,
                currentLevelTypeDescription = "Ambassador Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 25000,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // then
        stretchMessage isEqualTo "Ambassador Renewal Message"
        stretchLabel isEqualTo "Continue as Ambassador Elite"
        stretchIcon isEqualTo R.drawable.ic_next_level_renew_10
    }

   @Test
   fun `given user is Titanium with 100 nights and 500 spend when building stretch message then achiever stretch message icon and label are correct`() {
       // given
       every {
           contentResolver.getString(
                   R.string.AMBASSADOR_NIGHTS_AND_DOLLARS_TO,
                   0,
                   22500
           )
       } returns "Ambassador Achiever Message"

       every {
           contentResolver.getString(
                   R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
           )
       } returns "Unlock more benefits"

       // when
       val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
               nightsToRenewCurrentLevel = 0,
               nightsToAchieveNextLevel = 0,
               currentLevelTypeDescription = "Titanium Elite",
               currentLevelCode = LevelType.TITANIUM_ACHIEVER_MEMBER,
               nextLevelTypeDescription = "Ambassador Elite",
               customerRevenueToAmbassador = 22500,
               eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
               contentResolver = contentResolver
       )
       val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
               nightsToRenewCurrentLevel = 0,
               nightsToAchieveNextLevel = 0,
               currentLevelTypeDescription = "Titanium Elite",
               currentLevelCode = LevelType.TITANIUM_ACHIEVER_MEMBER,
               nextLevelTypeDescription = "Ambassador Elite",
               customerRevenueToAmbassador = 22500,
               eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
               contentResolver = contentResolver
       )
       val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
               nightsToRenewCurrentLevel = 0,
               nightsToAchieveNextLevel = 0,
               currentLevelTypeDescription = "Titanium Elite",
               currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
               nextLevelTypeDescription = "Ambassador Elite",
               customerRevenueToAmbassador = 22500,
               eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
       )

       // then
       stretchMessage isEqualTo "Ambassador Achiever Message"
       stretchLabel isEqualTo "Unlock more benefits"
       stretchIcon isEqualTo R.drawable.ic_next_level_generic_10

   }

    @Test
    fun `given user is Titanium with 80 nights and 25000 spend when building stretch message then achiever stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.AMBASSADOR_NIGHTS_AND_DOLLARS_TO,
                    20,
                     0
            )
        } returns "Ambassador Achiever Message"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
            )
        } returns "Unlock more benefits"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = "Titanium Elite",
                currentLevelCode = LevelType.TITANIUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Ambassador Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = "Titanium Elite",
                currentLevelCode = LevelType.TITANIUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Ambassador Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = "Titanium Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Ambassador Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // then
        stretchMessage isEqualTo "Ambassador Achiever Message"
        stretchLabel isEqualTo "Unlock more benefits"
        stretchIcon isEqualTo R.drawable.ic_next_level_generic_10
    }

    @Test
    fun `given user is Titanium with 60 nights and 500 spend when building stretch message then renewal stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_RENEW_CURRENT_LEVEL,
                    15,
                    "Titanium Elite"
            )
        } returns "15 more nights to renew Titanium Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_CONTINUE_AS_LABEL,
                    "Titanium Elite"
            )
        } returns "Continue as Titanium Elite"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 15,
                nightsToAchieveNextLevel = 40,
                currentLevelTypeDescription = "Titanium Elite",
                currentLevelCode = LevelType.TITANIUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 15,
                nightsToAchieveNextLevel = 40,
                currentLevelTypeDescription = "Titanium Elite",
                currentLevelCode = LevelType.TITANIUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 15,
                nightsToAchieveNextLevel = 45,
                currentLevelTypeDescription = "Titanium Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // then
        stretchMessage isEqualTo "15 more nights to renew Titanium Elite"
        stretchLabel isEqualTo "Continue as Titanium Elite"
        stretchIcon isEqualTo R.drawable.ic_next_level_renew_10
    }

    @Test
    fun `given user is Platinum with 60 nights when building stretch message then achiever stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_NEXT_LEVEL,
                    15,
                    "Titanium Elite"
            )
        } returns "15 more nights to achieve Titanium Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
            )
        } returns "Unlock more benefits"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 15,
                currentLevelTypeDescription = "Platinum Elite",
                currentLevelCode = LevelType.PLATINUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Titanium Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 15,
                currentLevelTypeDescription = "Platinum Elite",
                currentLevelCode = LevelType.PLATINUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Titanium Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 15,
                currentLevelTypeDescription = "Platinum Elite",
                currentLevelCode = LevelType.PLATINUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Titanium Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // then
        stretchMessage isEqualTo "15 more nights to achieve Titanium Elite"
        stretchLabel isEqualTo "Unlock more benefits"
        stretchIcon isEqualTo R.drawable.ic_next_level_generic_10
    }

    @Test
    fun `given user is Platinum with 45 nights when building stretch message then renewal stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_RENEW_CURRENT_LEVEL,
                    5,
                    "Platinum Elite"
            )
        } returns "5 more nights to renew Platinum Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_CONTINUE_AS_LABEL,
                    "Platinum Elite"
            )
        } returns "Continue as Platinum Elite"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 30,
                currentLevelTypeDescription = "Platinum Elite",
                currentLevelCode = LevelType.PLATINUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Titanium Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 30,
                currentLevelTypeDescription = "Platinum Elite",
                currentLevelCode = LevelType.PLATINUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Titanium Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 30,
                currentLevelTypeDescription = "Platinum Elite",
                currentLevelCode = LevelType.PLATINUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Titanium Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // then
        stretchMessage isEqualTo "5 more nights to renew Platinum Elite"
        stretchLabel isEqualTo "Continue as Platinum Elite"
        stretchIcon isEqualTo R.drawable.ic_next_level_renew_10
    }

    @Test
    fun `given user is Gold with 45 nights when building stretch message then achiever stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_NEXT_LEVEL,
                    5,
                    "Platinum Elite"
            )
        } returns "5 more nights to achieve Platinum Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
            )
        } returns "Unlock more benefits"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Gold Elite",
                currentLevelCode = LevelType.GOLD_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Platinum Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Gold Elite",
                currentLevelCode = LevelType.GOLD_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Platinum Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Gold Elite",
                currentLevelCode = LevelType.GOLD_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Platinum Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = ""
        )

        // then
        stretchMessage isEqualTo "5 more nights to achieve Platinum Elite"
        stretchLabel isEqualTo "Unlock more benefits"
        stretchIcon isEqualTo R.drawable.ic_next_level_generic_10
    }

    @Test
    fun `given user is Gold with 20 nights when building stretch message then renewal stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_RENEW_CURRENT_LEVEL,
                    5,
                    "Gold Elite"
            )
        } returns "5 more nights to renew Gold Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_CONTINUE_AS_LABEL,
                    "Gold Elite"
            )
        } returns "Continue as Gold Elite"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 30,
                currentLevelTypeDescription = "Gold Elite",
                currentLevelCode = LevelType.GOLD_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Platinum Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 30,
                currentLevelTypeDescription = "Gold Elite",
                currentLevelCode = LevelType.GOLD_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Platinum Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 30,
                currentLevelTypeDescription = "Gold Elite",
                currentLevelCode = LevelType.GOLD_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Platinum Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = ""
        )

        // then
        stretchMessage isEqualTo "5 more nights to renew Gold Elite"
        stretchLabel isEqualTo "Continue as Gold Elite"
        stretchIcon isEqualTo R.drawable.ic_next_level_renew_10
    }

    @Test
    fun `given user is Silver with 20 nights when building stretch message then achiever stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_NEXT_LEVEL,
                    5,
                    "Gold Elite"
            )
        } returns "5 more nights to achieve Gold Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
            )
        } returns "Unlock more benefits"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = ""
        )

        // then
        stretchMessage isEqualTo "5 more nights to achieve Gold Elite"
        stretchLabel isEqualTo "Unlock more benefits"
        stretchIcon isEqualTo R.drawable.ic_next_level_generic_10
    }

    @Test
    fun `given user is Silver with 5 nights when building stretch message then renewal stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_RENEW_CURRENT_LEVEL,
                    5,
                    "Silver Elite"
            )
        } returns "5 more nights to renew Silver Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_CONTINUE_AS_LABEL,
                    "Silver Elite"
            )
        } returns "Continue as Silver Elite"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = ""
        )

        // then
        stretchMessage isEqualTo "5 more nights to renew Silver Elite"
        stretchLabel isEqualTo "Continue as Silver Elite"
        stretchIcon isEqualTo R.drawable.ic_next_level_renew_10
    }

    @Test
    fun `given user is Basic 5 nights when building stretch message then achiever stretch message icon and label are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_NEXT_LEVEL,
                    5,
                    "Silver Elite"
            )
        } returns "5 more nights to achieve Silver Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
            )
        } returns "Unlock more benefits"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Basic",
                currentLevelCode = LevelType.BASIC_MRD_MEMBER,
                nextLevelTypeDescription = "Silver Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Basic",
                currentLevelCode = LevelType.BASIC_MRD_MEMBER,
                nextLevelTypeDescription = "Silver Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 5,
                currentLevelTypeDescription = "Basic",
                currentLevelCode = LevelType.BASIC_MGD_MEMBER,
                nextLevelTypeDescription = "Silver Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = ""
        )

        // then
        stretchMessage isEqualTo "5 more nights to achieve Silver Elite"
        stretchLabel isEqualTo "Unlock more benefits"
        stretchIcon isEqualTo R.drawable.ic_next_level_generic_10
    }

    @Test
    fun `given user is lifetime silver with 5 nights and current level silver when building stretch message then achiever stretch message label and icon is correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_NEXT_LEVEL,
                    20,
                    "Gold Elite"
            )
        } returns "20 more nights to achieve Gold Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
            )
        } returns "Unlock more benefits"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = RewardLevelTypes.LevelDescription.SILVER,
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = RewardLevelTypes.LevelDescription.SILVER,
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER,
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = RewardLevelTypes.LevelDescription.SILVER,
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER
        )

        // then
        stretchMessage isEqualTo "20 more nights to achieve Gold Elite"
        stretchLabel isEqualTo "Unlock more benefits"
        stretchIcon isEqualTo R.drawable.ic_next_level_generic_10
    }

    @Test
    fun `given user is silver with 24 nights when building stretch message then achiever stretch message label and icon are correct`() {
        // given
        every {
            contentResolver.getString(
                    R.string.REWARDS_NIGHTS_TO_NEXT_LEVEL_ONE,
                    "Gold Elite"
            )
        } returns "1 more night to achieve Gold Elite"

        every {
            contentResolver.getString(
                    R.string.NIGHTS_DETAIL_UNLOCK_MORE_BENEFITS_LABEL
            )
        } returns "Unlock more benefits"

        // when
        val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 1,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 1,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = "",
                contentResolver = contentResolver
        )
        val stretchIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 1,
                currentLevelTypeDescription = "Silver Elite",
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                eliteLifetimeCode = ""
        )

        // then
        stretchMessage isEqualTo "1 more night to achieve Gold Elite"
        stretchLabel isEqualTo "Unlock more benefits"
        stretchIcon isEqualTo R.drawable.ic_next_level_generic_10
    }

    @Test
    fun `given user is silver with 5 nights when getting benefits navigation level code then it's the silver level code`() {
        // when
        val navigationCode = NightsDetailStretchMessageUtils.getBenefitsPageNavigationCode(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 20,
                currentLevelTypeDescription = RewardLevelTypes.LevelDescription.SILVER,
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                nextLevelTypeCode = LevelType.GOLD_ACHIEVER_MEMBER,
                eliteLifetimeCode = ""
        )

        // then
        navigationCode isEqualTo LevelType.SILVER_ACHIEVER_MEMBER
    }

    @Test
    fun `given user is silver with 24 nights when getting benefits navigation code then the code is gold`() {
        val navigationCode = NightsDetailStretchMessageUtils.getBenefitsPageNavigationCode(
                nightsToRenewCurrentLevel = 0,
                nightsToAchieveNextLevel = 1,
                currentLevelTypeDescription = RewardLevelTypes.LevelDescription.SILVER,
                currentLevelCode = LevelType.SILVER_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Gold Elite",
                customerRevenueToAmbassador = 0,
                nextLevelTypeCode = LevelType.GOLD_ACHIEVER_MEMBER,
                eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER
        )

        // then
        navigationCode isEqualTo LevelType.GOLD_ACHIEVER_MEMBER
    }

    @Test
    fun `given user is ambassador with 80 nights and 25000 total spend when building navigation code then the code is ambassador`() {
        // when
        val navigationCode = NightsDetailStretchMessageUtils.getBenefitsPageNavigationCode(
                nightsToRenewCurrentLevel = 20,
                nightsToAchieveNextLevel = 0,
                currentLevelTypeDescription = "Ambassador Elite",
                currentLevelCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "",
                customerRevenueToAmbassador = 25000,
                nextLevelTypeCode = "",
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER,
        )

        // then
        navigationCode isEqualTo LevelType.AMBASSADOR_ACHIEVER_MEMBER
    }

    @Test
    fun `given user is Titanium with 70 nights and 25000 spend when navigation code then the code is titanium`() {
        // when
        val navigationCode = NightsDetailStretchMessageUtils.getBenefitsPageNavigationCode(
                nightsToRenewCurrentLevel = 5,
                nightsToAchieveNextLevel = 25,
                currentLevelTypeDescription = "Titanium Elite",
                currentLevelCode = LevelType.TITANIUM_ACHIEVER_MEMBER,
                nextLevelTypeDescription = "Ambassador Elite",
                customerRevenueToAmbassador = 0,
                nextLevelTypeCode = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // then
        navigationCode isEqualTo LevelType.TITANIUM_ACHIEVER_MEMBER
    }
}
