package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.benefits

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.benefits.AccountHubBenefitsRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsBuilder
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.FilteredBenefitItem
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Test

class AccountHubBenefitsRepositoryTest : MarriottBaseTest() {

    private val builder: AccountHubBenefitsBuilder = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    // Must be lateinit to allow for builder.getBenefits() to be mocked before initialization
    private lateinit var repository: AccountHubBenefitsRepository

    private val basic = "Basic"
    private val silver = "Silver"
    private val gold = "Gold"
    private val platinum = "Platinum"
    private val titanium = "Titanium"
    private val ambassador = "Ambassador"
    private val isActive = "Yes"

    override fun setup() {
        super.setup()
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_LOYALTY_DIDI_FEATURE_ENABLED
            )
        } returns false
        every {
            builder.getBenefits()
        } returns getTestBenefits()

        repository = AccountHubBenefitsRepository(
                builder,
                featureFlagRepository,
                applicationScope
        )

    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given elite level is silver when get benefits expect benefits for silver`() {
        // given
        val eliteLevel = silver

        // when
        val res = repository.getBenefits(eliteLevel)

        // then
        res.isNotNull()
        res.all { it.tier == silver }.isTrue()
        res.size isEqualTo 7
    }

    @Test
    fun `given elite level is platinum when get benefits expect benefits for platinum`() {
        // given
        val eliteLevel = platinum

        // when
        val res = repository.getBenefits(eliteLevel)

        // then
        res.isNotNull()
        res.all { it.tier == platinum }.isTrue()
        res.size isEqualTo 3
    }

    @Test
    fun `given elite level is silver when get benefits for landing expect shortened benefits for silver`() {
        // given
        val eliteLevel = silver

        // when
        val res = repository.getBenefitsForLanding(eliteLevel)

        // then
        res.isNotNull()
        res.all { it.tier == silver }.isTrue()
        res.all { it.active == isActive }.isTrue()
        res.size isEqualTo 4
    }

    @Test
    fun `given elite level is platinum when get benefits for landing expect shortened benefits for platinum`() {
        // given
        val eliteLevel = platinum

        // when
        val res = repository.getBenefitsForLanding(eliteLevel)

        // then
        res.isNotNull()
        res.all { it.tier == platinum }.isTrue()
        res.all { it.active == isActive }.isTrue()
        res.size isEqualTo 1
    }

    @Test
    fun `given Didi benefit and feature flag off when get benefits expect Didi filtered out`() {
        every { builder.getBenefits() } returns getDidiTestBenefits()
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_LOYALTY_DIDI_FEATURE_ENABLED
            )
        } returns false
        repository = AccountHubBenefitsRepository(
                builder,
                featureFlagRepository,
                applicationScope
        )

        val res = repository.getBenefits(basic)

        res.isNotNull()
        res.isEmpty().isTrue()
    }

    @Test
    fun `given Didi benefit and feature flag on when get benefits expect Didi included`() {
        every { builder.getBenefits() } returns getDidiTestBenefits()
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_LOYALTY_DIDI_FEATURE_ENABLED
            )
        } returns true
        repository = AccountHubBenefitsRepository(
                builder,
                featureFlagRepository,
                applicationScope
        )

        val res = repository.getBenefits(basic)

        res.isNotNull()
        res.size isEqualTo 1
        res.first().fullTextKey isEqualTo R.string.BENEFITS_FULLTEXT_DIDI
    }

    @Test
    fun `given a benefits item is active when grabbing the tooltip then empty string is returned`() {
        // given
        val filteredBenefitItem = defaultData<FilteredBenefitItem>().copy(active = isActive)

        // when
        val tooltip = repository.getBenefitsTooltip(filteredBenefitItem, contentResolver)

        // then
        tooltip isEqualTo ""
    }

    @Test
    fun `given a benefits item is eligible for silver when grabbing the tooltip then correct tooltip is returned`() {
        // given
        val filteredBenefitItem = defaultData<FilteredBenefitItem>().copy(tier = basic, fullTextKey = 1)
        mockkObject(RewardLevelTypes)
        every {
            builder.getBenefits()
        } returns getTooltipTestBenefits()
        repository = AccountHubBenefitsRepository(
                builder,
                featureFlagRepository,
                applicationScope
        )
        every {
            RewardLevelTypes.getNameForCurrentRewardsLevel(
                    contentResolver,
                    any()
            )
        } returns silver
        every {
            contentResolver.getString(R.string.BENEFITS_MEMBER_LEVEL_AND_ABOVE, silver)
        } returns "Test Silver Tooltip"

        // when
        val tooltip = repository.getBenefitsTooltip(filteredBenefitItem, contentResolver)

        // then
        tooltip isEqualTo "Test Silver Tooltip"
    }

    private fun getTestBenefits(): List<FilteredBenefitItem> = listOf(
            defaultData<FilteredBenefitItem>().copy(active = isActive, tier = silver),
            defaultData<FilteredBenefitItem>().copy(active = isActive, tier = silver),
            defaultData<FilteredBenefitItem>().copy(active = isActive, tier = silver),
            defaultData<FilteredBenefitItem>().copy(active = isActive, tier = silver),
            defaultData<FilteredBenefitItem>().copy(tier = silver),
            defaultData<FilteredBenefitItem>().copy(tier = silver),
            defaultData<FilteredBenefitItem>().copy(tier = silver),
            defaultData<FilteredBenefitItem>().copy(active = isActive, tier = platinum),
            defaultData<FilteredBenefitItem>().copy(tier = platinum),
            defaultData<FilteredBenefitItem>().copy(tier = platinum)
    )

    private fun getDidiTestBenefits(): List<FilteredBenefitItem> = listOf(
            defaultData<FilteredBenefitItem>().copy(
                    active = isActive,
                    tier = basic,
                    fullTextKey = R.string.BENEFITS_FULLTEXT_DIDI
            )
    )

    private fun getTooltipTestBenefits(): List<FilteredBenefitItem> = listOf(
        defaultData<FilteredBenefitItem>().copy(tier = silver, fullTextKey = 1, active = isActive),
        defaultData<FilteredBenefitItem>().copy(tier = gold, fullTextKey = 1, active = isActive),
        defaultData<FilteredBenefitItem>().copy(tier = platinum, fullTextKey = 1, active = isActive),
        defaultData<FilteredBenefitItem>().copy(tier = titanium, fullTextKey = 1, active = isActive),
        defaultData<FilteredBenefitItem>().copy(tier = ambassador, fullTextKey = 1, active = isActive),
    )
}
