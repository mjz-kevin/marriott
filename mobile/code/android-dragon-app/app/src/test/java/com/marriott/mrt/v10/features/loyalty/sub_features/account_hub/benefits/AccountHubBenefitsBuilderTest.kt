package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.benefits

import android.content.Context
import android.content.res.Resources
import com.google.gson.Gson
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.util.ResourceUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsBuilder
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.FilteredBenefitItem
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.unmockkObject
import org.junit.Test

class AccountHubBenefitsBuilderTest : MarriottBaseBuilderTest<AccountHubBenefitsBuilder>() {

    private val context: Context = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    override fun builderProvider(): AccountHubBenefitsBuilder {
        return AccountHubBenefitsBuilder(context)
    }

    override fun setup() {
        super.setup()
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        mockkObject(ResourceUtils)
    }

    override fun tearDown() {
        unmockkAll()
        unmockkObject(MainApplication)
        unmockkObject(ResourceUtils)
        super.tearDown()
    }

    @Test
    fun `Given benefits When get benefits expect benefits returned`() {
        val context: Context = mockk(relaxed = true)
        every { mainApplication.applicationContext } returns context

        every {
            ResourceUtils.readJsonResourceFile(any(), mockk(), AccountHubBenefitsModel::class.java)
        } returns responseObj

        // When
        setupBuilder()
        val res = builder.getBenefits()

        // Then
        res.isNotNull()
    }

    @Test
    fun `Given active benefit When show tooltip expect false`() {
        // Given
        val benefit = getBasicActiveBenefit()

        // When
        val shouldShowTooltip = benefit.shouldShowTooltip()

        // Then
        shouldShowTooltip.isFalse()
    }

    @Test
    fun `Given inactive benefit When show tooltip expect true`() {
        // Given
        val benefit = getBasicInactiveBenefit()

        // When
        val shouldShowTooltip = benefit.shouldShowTooltip()

        // Then
        shouldShowTooltip.isTrue()
    }

    @Test
    fun `Given benefit with details When show tooltip expect false`() {
        // Given
        val benefit = getBasicActiveBenefitWithDetails()

        // When
        val shouldShowTooltip = benefit.shouldShowTooltip()

        // Then
        shouldShowTooltip.isFalse()
    }

    @Test
    fun `Given ambassador inactive benefit When show tooltip expect false`() {
        // Given
        val benefit = getAmbassadorInactiveBenefit()

        // When
        val shouldShowTooltip = benefit.shouldShowTooltip()

        // Then
        shouldShowTooltip.isFalse()
    }

    @Test
    fun `Given list of detailed benefits When get benefit details expect details`() {
        // Given
        val keys = setOf(
                R.string.BENEFITS_FULLTEXT_BONUS_POINTS,
                R.string.BENEFITS_FULLTEXT_EMIRATES,
                R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT,
                R.string.BENEFITS_FULLTEXT_ROOM_UPGRADE,
                R.string.BENEFITS_FULLTEXT_WELCOME_GIFT,
                R.string.BENEFITS_FULLTEXT_HERTZ_PRESIDENTS_CIRCLE,
                R.string.BENEFITS_FULLTEXT_HERTZ_FAST_TRACK,
                R.string.BENEFITS_FULLTEXT_HERTZ_FIVE_STAR
        )

        // When
        keys.forEach { key ->
            val benefit = defaultData<FilteredBenefitItem>().copy(
                    tier = RewardLevelTypes.LevelDescription.BASIC,
                    fullTextKey = key
            )
            val eliteLevel = RewardLevelTypes.LevelDescription.BASIC

            val result = benefit.getBenefitDetails(eliteLevel)

            // Then
            result.isNotNull()
            result.isNotEmpty().isTrue()
            result.all { it.isCompleted }.isFalse()
        }
    }

    @Test
    fun `Given list of benefits with no details When get benefit details expect empty`() {
        // Given
        val keys = setOf(
                R.string.BENEFITS_FULLTEXT_COMPLIMENTARY_WIFI,
                R.string.BENEFITS_FULLTEXT_RESERVATION_GUARANTEE
        )

        // When
        keys.forEach { key ->
            val benefit = defaultData<FilteredBenefitItem>().copy(
                    tier = RewardLevelTypes.LevelDescription.BASIC,
                    fullTextKey = key
            )
            val eliteLevel = RewardLevelTypes.LevelDescription.BASIC

            val result = benefit.getBenefitDetails(eliteLevel)

            // Then
            result.isNotNull()
            result.isEmpty().isTrue()
        }
    }

    @Test
    fun `Given benefit with details When show Late Checkout disclaimer expect true`() {
        // Given
        val benefit = getBasicActiveLateCheckoutBenefitWithDetails()

        // When
        val disclaimerResId = benefit.getDisclaimerTextResId()

        // Then
        disclaimerResId isEqualTo R.string.BENEFITS_LATE_CHECKOUT_DISCLAIMER_TITLE
    }

    @Test
    fun `Given benefit with details When show Late Checkout disclaimer expect false`() {
        // Given
        val benefit = getBasicActiveLateCheckoutBenefitWithDetails(
                fullTextKey = R.string.BENEFITS_FULLTEXT_ROOM_UPGRADE
        )

        // When
        val disclaimerResId = benefit.getDisclaimerTextResId()

        // Then
        disclaimerResId isEqualTo Resources.ID_NULL
    }

    private fun getBasicActiveBenefit(): FilteredBenefitItem {
        return defaultData<FilteredBenefitItem>().copy(
                tier = RewardLevelTypes.LevelDescription.BASIC,
                active = "Yes"
        )
    }

    private fun getBasicInactiveBenefit(): FilteredBenefitItem {
        return defaultData<FilteredBenefitItem>().copy(
                tier = RewardLevelTypes.LevelDescription.BASIC,
                active = "No"
        )
    }

    private fun getBasicActiveBenefitWithDetails(): FilteredBenefitItem {
        return defaultData<FilteredBenefitItem>().copy(
                tier = RewardLevelTypes.LevelDescription.BASIC,
                active = "No",
                fullTextKey = R.string.BENEFITS_FULLTEXT_BONUS_POINTS
        )
    }

    private fun getBasicActiveLateCheckoutBenefitWithDetails(
            fullTextKey: Int = R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT
    ): FilteredBenefitItem {
        return defaultData<FilteredBenefitItem>().copy(
                tier = RewardLevelTypes.LevelDescription.BASIC,
                active = "No",
                fullTextKey = fullTextKey
        )
    }

    private fun getAmbassadorInactiveBenefit(): FilteredBenefitItem {
        return defaultData<FilteredBenefitItem>().copy(
                tier = RewardLevelTypes.LevelDescription.AMBASSADOR,
                active = "No"
        )
    }

    private val gson = Gson()
    private val responseData =
            "{\"AccountHubBenefitsList\":[{\"active\":\"Yes\",\"tier\":\"Ambassador\",\"modalType\":\"Plain\",\"hasCustomContent\":\"No\",\"customComponentKey\":\"\",\"icon\":\"ic_ultimate_reservation_guarantee_10\",\"title\":\"UltimateReservationGuarantee\",\"titleKey\":\"BENEFITS_TITLE_RESERVATION_GUARANTEE\",\"fullText\":\"Ifwecan’thonoryourreservation,we’llpayforyoutostaynearbyandcompensateyoufortheinconvenience.\",\"fullTextKey\":\"BENEFITS_FULLTEXT_RESERVATION_GUARANTEE\",\"ctaCopy\":\"\",\"ctaKey\":\"\",\"ctaLink\":\"\",\"isPartner\":\"\",\"order\":1}]}"
    private val responseObj = gson.fromJson(responseData, AccountHubBenefitsModel::class.java)
}
