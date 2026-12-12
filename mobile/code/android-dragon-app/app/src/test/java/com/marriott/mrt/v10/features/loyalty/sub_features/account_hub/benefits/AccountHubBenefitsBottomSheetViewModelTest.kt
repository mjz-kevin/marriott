package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.benefits

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitBottomSheetViewEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsBottomSheetState
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsBottomSheetViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.BenefitDetail
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

class AccountHubBenefitsBottomSheetViewModelTest :
    MarriottBaseViewModelTest<
            AccountHubBenefitsBottomSheetState,
            AccountHubBenefitBottomSheetViewEvent,
            AccountHubBenefitsBottomSheetViewModel
            >() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    override fun viewModelProvider(): AccountHubBenefitsBottomSheetViewModel {
        return AccountHubBenefitsBottomSheetViewModel(
                contentResolver = contentResolver
        )
    }

    @Test
    fun `Given viewmodel is init When building init Then init state is correct`() {
        // Given
        setupViewModel()

        // When
        val state = viewModel.buildInitialState()

        // Then
        state.title isEqualTo null
        state.item isEqualTo null
    }

    @Test
    fun `Given viewmodel When close clicked Then expect dismiss event`() {
        // Given
        setupViewModel()

        // When
        viewModel.onCloseClicked()

        // Then
        verifyEvents(AccountHubBenefitBottomSheetViewEvent.DismissBottomSheet)
    }

    @Test
    fun `Given bottom sheet is opened When user clicks cta Then navigate to web view event is sent`() {
        // Given
        setupViewModel()

        viewModel.updatePartnerBenefitDetails(
                AccountHubBenefitsTileItem(
                        title = "",
                        subTitle = "",
                        tooltip = "",
                        ctaText = "",
                        ctaLink = "link",
                        tier = "Silver",
                        details = emptyList(),
                        isActive = false,
                        isSecondaryIconVisible = true
                )
        )

        // When
        viewModel.onCtaClicked()

        // Then
        verifyEvents(AccountHubBenefitBottomSheetViewEvent.OnCtaClicked("link"))
    }

    @Test
    fun `Given partner benefit details are updated When updating state Then state is correct`() {
        // Given
        every {
            contentResolver.getString(
                    R.string.BENEFITS_LATE_CHECKOUT_DISCLAIMER_TITLE
            )
        } returns "*Based on availability"
        setupViewModel()

        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = emptyList(),
                disclaimerCopy = "*Based on availability"
        )

        // When
        viewModel.updatePartnerBenefitDetails(benefitTileItem)

        // Then
        currentState.title isEqualTo "title"
        currentState.item isEqualTo benefitTileItem
    }

    @Test
    fun `Given subtitle is benefits full text When grabbing title Then correct title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "bonus points subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_BONUS_POINTS)
        } returns "bonus points subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_BONUS_POINTS_TIER_TITLE)
        } returns "bonus points title"

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "bonus points title"
    }

    @Test
    fun `Given subtitle is emirates full text When grabbing title Then correct title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "emirates subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_EMIRATES)
        } returns "emirates subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_TITLE_EMIRATES)
        } returns "emirates title"

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "emirates title"
    }

    @Test
    fun `Given subtitle is late checkout full text When grabbing title Then corresponding disclaimer is shown`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "late checkout title",
                subTitle = "late checkout subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>()),
                disclaimerCopy = "late checkout disclaimer"
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT)
        } returns "late checkout subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_LATE_CHECKOUT_DISCLAIMER_TITLE)
        } returns "late checkout disclaimer"

        // When
        viewModel.updatePartnerBenefitDetails(benefitTileItem)

        // then
        currentState.item?.disclaimerCopy isEqualTo "late checkout disclaimer"
    }

    @Test
    fun `Given your24 details are updated When updating state Then state is correct`() {
        // Given
        every {
            contentResolver.getString(R.string.BENEFITS_TITLE_YOUR24)
        } returns "title"
        every {
            contentResolver.getString(R.string.BENEFITS_YOUR24_DISCLAIMER_TITLE)
        } returns "Your24 disclaimer"
        setupViewModel()

        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                details = emptyList(),
                tier = "Silver",
                disclaimerCopy = "Your24 disclaimer"
        )

        // When
        viewModel.updatePartnerBenefitDetails(benefitTileItem)

        // Then
        currentState.title isEqualTo "title"
        currentState.item?.subTitle isEqualTo "subtitle"
        currentState.item?.details isEqualTo emptyList<BenefitDetail>()
        currentState.item?.ctaLink isEqualTo "ctaLink"
        currentState.item?.ctaText isEqualTo "ctaText"
        currentState.item?.tooltip isEqualTo "tooltip"
        currentState.item?.isActive isEqualTo true
        currentState.item?.disclaimerCopy isEqualTo "Your24 disclaimer"
    }

    @Test
    fun `Given subtitle is room upgrade full text When grabbing title Then correct title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "room upgrade title",
                subTitle = "room upgrade subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_ROOM_UPGRADE)
        } returns "room upgrade subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_ROOM_UPGRADE_TIER_TITLE)
        } returns "room upgrade title"

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "room upgrade title"
    }

    @Test
    fun `Given subtitle is welcome gift full text When grabbing title Then correct title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "welcome gift subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_WELCOME_GIFT)
        } returns "welcome gift subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_WELCOME_GIFT_TIER_TITLE)
        } returns "welcome gift title"

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "welcome gift title"
    }

    @Test
    fun `Given subtitle is hertz presidents full text When grabbing title Then correct title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "hertz presidents subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_HERTZ_PRESIDENTS_CIRCLE)
        } returns "hertz presidents subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_HERTZ_TIER_TITLE)
        } returns "hertz title"

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "hertz title"
    }

    @Test
    fun `Given subtitle is hertz fast track full text When grabbing title Then correct title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "hertz fast track subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_HERTZ_FAST_TRACK)
        } returns "hertz fast track subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_HERTZ_TIER_TITLE)
        } returns "hertz title"

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "hertz title"
    }

    @Test
    fun `Given subtitle is hertz five star full text When grabbing title Then correct title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "hertz five star subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_HERTZ_FIVE_STAR)
        } returns "hertz five star subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_HERTZ_TIER_TITLE)
        } returns "hertz title"

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "hertz title"
    }

    @Test
    fun `Given subtitle is annual choice benefit full text When grabbing title Then correct title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                subTitle = "annual choice benefit subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        every {
            contentResolver.getString(R.string.BENEFITS_FULLTEXT_ANNUAL_CHOICE_BENEFIT)
        } returns "annual choice benefit subtitle"

        every {
            contentResolver.getString(R.string.BENEFITS_ANNUAL_CHOICE_BENEFIT_TIER_TITLE)
        } returns "annual choice benefit title"

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "annual choice benefit title"
    }

    @Test
    fun `Given subtitle is full text that is not covered in the When statement When grabbing title Then original title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "generic title",
                subTitle = "generic subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = listOf(DataDefaults.defaultData<BenefitDetail>())
        )

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "generic title"
    }

    @Test
    fun `Given benefit details is empty When grabbing title Then original title is returned`() {
        // Given
        setupViewModel()
        val benefitTileItem = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "empty details title",
                subTitle = "generic subtitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = emptyList()
        )

        // When
        val title = viewModel.getTitle(benefitTileItem)

        // Then
        title isEqualTo "empty details title"
    }
}
