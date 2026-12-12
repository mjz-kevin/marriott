package com.marriott.mrt.v10.features.loyalty.sub_features.member_card

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model.HotelOwnerTooltipBottomSheetViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model.HotelOwnerTooltipEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model.HotelOwnerTooltipViewState
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Before
import org.junit.Test

class HotelOwnerTooltipBottomSheetViewModelTest :
        MarriottBaseViewModelTest<HotelOwnerTooltipViewState, HotelOwnerTooltipEvents, HotelOwnerTooltipBottomSheetViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    override fun viewModelProvider() = HotelOwnerTooltipBottomSheetViewModel(
            userRepository,
            contentResolver
    )

    @Before
    fun setUp() {
        mockkObject(RewardLevelTypes)
        setupInitialMocks()
    }

    @After
    override fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `given viewmodel is initialized when building initial state then initial state is built correctly`() {
        // given
        setupViewModel()

        // when
        val hotelHotelOwnerTooltipViewState = viewModel.buildInitialState()

        //then
        hotelHotelOwnerTooltipViewState.bodyText isEqualTo ""
        hotelHotelOwnerTooltipViewState.isLoading isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized when clicks on cross icon then expect DismissHotelOwnerTooltipBottomSheet event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onClickCrossIcon()

        //then
        verifyEvent(HotelOwnerTooltipEvents.DismissHotelOwnerTooltipBottomSheet)
    }

    @Test
    fun `given current user level type is ambassador when checking the current user state then body text is updated with Ambassador elite HOTEL_OWNER_BENEFITS_MESSAGE_BODY_AMBASSADOR_TITANIUM`() {
        //given
        every {
            RewardLevelTypes.isAmbassador(any())
        } returns true

        every {
            contentResolver.getString(
                    R.string.HOTEL_OWNER_BENEFITS_MESSAGE_BODY_AMBASSADOR_TITANIUM,
                    contentResolver.getString(
                            R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
                    )
            )
        } returns "Ambassador elite with benefits tooltip text"

        //when
        setupViewModel()

        // then
        currentState.bodyText isEqualTo "Ambassador elite with benefits tooltip text"
    }

    @Test
    fun `given current user level type is titanium when checking the current user state then body text is updated with Titanium elite HOTEL_OWNER_BENEFITS_MESSAGE_BODY_AMBASSADOR_TITANIUM`() {
        //given
        every {
            RewardLevelTypes.isTitanium(any())
        } returns true

        every {
            contentResolver.getString(
                    R.string.HOTEL_OWNER_BENEFITS_MESSAGE_BODY_AMBASSADOR_TITANIUM,
                    contentResolver.getString(
                            R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
                    )
            )
        } returns "Titanium elite with benefits tooltip text"

        //when
        setupViewModel()

        // then
        currentState.bodyText isEqualTo "Titanium elite with benefits tooltip text"
    }

    @Test
    fun `given current level type is other than ambassador or titanium when checking the current user state then body text is updated with HOTEL_OWNER_BENEFITS_MESSAGE_BODY`() {
        //given
        every {
            RewardLevelTypes.isTitanium(any()) || RewardLevelTypes.isAmbassador(any())
        } returns false

        every {
            contentResolver.getString(R.string.HOTEL_OWNER_BENEFITS_MESSAGE_BODY)
        } returns "Hotel owner benefits tooltip text"

        //when
        setupViewModel()

        // then
        currentState.bodyText isEqualTo "Hotel owner benefits tooltip text"
    }

    private fun setupInitialMocks() {
        every {
            userRepository.rewards
        } returns mockCustomerModelStateSuccess(defaultData<UserRewardsModel>())
    }
}
