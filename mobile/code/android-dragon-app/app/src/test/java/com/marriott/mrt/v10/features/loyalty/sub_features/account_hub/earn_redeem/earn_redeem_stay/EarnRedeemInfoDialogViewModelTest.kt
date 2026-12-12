package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.earn_redeem.earn_redeem_stay

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.model.EarnRedeemInfoType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model.EarnRedeemInfoDialogEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model.EarnRedeemInfoDialogState
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model.EarnRedeemInfoDialogViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model.adapter_model.EarnRedeemHowtoBookTileItem
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class EarnRedeemInfoDialogViewModelTest :
    MarriottBaseViewModelTest<EarnRedeemInfoDialogState, EarnRedeemInfoDialogEvents, EarnRedeemInfoDialogViewModel>() {
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)

    override fun viewModelProvider() =
            EarnRedeemInfoDialogViewModel(
                    contentResolver = contentResolver,
                    configRepository = configRepository
            )

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `Given viewModel is initialized When setStayEarnRedeemPointsType is called Then verify earnRedeemInfoType is CASH_POINTS`() {
        //given
        setupViewModel()

        //when
        viewModel.setStayEarnRedeemPointsType("cashAndPoints")

        //then
        currentState.earnRedeemInfoType isEqualTo EarnRedeemInfoType.CASH_POINTS
    }

    @Test
    fun `Given viewModel is initialized When onCloseClicked is called Then verify OnCloseClicked event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onCloseClicked()

        //then
        verifyEvents(EarnRedeemInfoDialogEvents.OnCloseClicked)
    }

    @Test
    fun `Given viewModel is initialized When onTermsConditionsClicked is called Then verify NavigateToWeb event is triggered`() {
        //given
        val configModel = defaultData<ConfigModel>().copy(
                primaryKey = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL
        )
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        every { configModel.getFullMobileNativeAppLink(any(), any()) } returns "https://Marriott"
        setupViewModel()

        //when
        viewModel.onTermsConditionsClicked()

        //then
        verifyEvents(EarnRedeemInfoDialogEvents.NavigateToWeb("https://Marriott"))
    }

    @Test
    fun `Given EarnRedeemInfoDialog viewModel initialized When building initial state Then current state is correct`() {
        //given
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState isEqualTo EarnRedeemInfoDialogState(
                EarnRedeemInfoType.CASH_POINTS
        )
    }

    @Test
    fun `Given EarnRedeemInfoDialog viewModel initialized When setStayEarnRedeemPointsType with PointSavers called Then verify current state value`() {
        //given
        setupViewModel()
        //when
        viewModel.setStayEarnRedeemPointsType("pointSavers")
        //then
        currentState.earnRedeemInfoType isEqualTo EarnRedeemInfoType.POINT_SAVERS
        currentState.earnRedeemInfoType.offerTag isEqualTo "pointSavers"
        currentState.earnRedeemInfoType.title isEqualTo R.string.EARN_STAY_POINT_SAVERS_TITLE
        val item = currentState.earnRedeemInfoType.howToBookItems[0] as EarnRedeemHowtoBookTileItem
        item.textRes isEqualTo R.string.EARN_STAY_CASH_POINTS_HOW_TO_BOOK_OPTION_ONE
    }

    @Test
    fun `Given EarnRedeemInfoDialog viewModel initialized When setStayEarnRedeemPointsType with stayMorePayLess called Then verify current state value`() {
        //given
        setupViewModel()
        //when
        viewModel.setStayEarnRedeemPointsType("stayMorePayLess")
        //then
        currentState.earnRedeemInfoType isEqualTo EarnRedeemInfoType.STAY_MORE_PAY_LESS
        currentState.earnRedeemInfoType.offerTag isEqualTo "stayMorePayLess"
        currentState.earnRedeemInfoType.title isEqualTo R.string.EARN_STAY_STAY_MORE_PAY_LESS_TITLE
        val item = currentState.earnRedeemInfoType.howToBookItems[0] as EarnRedeemHowtoBookTileItem
        item.textRes isEqualTo R.string.EARN_STAY_STAY_MORE_PAY_LESS_HOW_TO_BOOK_OPTION

    }
}
