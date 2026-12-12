package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTestV2
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel.AccountActivityMissingStayBillEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel.AccountActivityMissingStayBillIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel.AccountActivityMissingStayBillViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class AccountActivityMissingStayBillViewModelTest :
    MarriottBaseViewModelTestV2<
        Unit,
        AccountActivityMissingStayBillEvents,
        AccountActivityMissingStayBillViewModel
        >() {
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    override fun viewModelProvider(): AccountActivityMissingStayBillViewModel =
        AccountActivityMissingStayBillViewModel(
            configRepository = configRepository,
            contentResolver = mrtContentResolver
        )

    @Test
    fun `Given viewmodel is initialized When user clicks on close Then back event should be triggered`() {
        //given
        setupConfigModelMocks()
        setupViewModel()
        //when
        viewModel.processIntent(AccountActivityMissingStayBillIntent.OnCloseClicked)
        //then
        verifyEvent(AccountActivityMissingStayBillEvents.NavigateBack)
    }

    @Test
    fun `given viewModel initialized with missing past stay URL when ClickMissingStayRequestForm is clicked then verify NavigateToWebView event`() {
        //given
        setupConfigModelMocks(
            ConfigModelKeys.KEY_MISSING_PAST_STAY_URL to "missing past stay url"
        )
        setupViewModel()
        //when
        viewModel.processIntent(AccountActivityMissingStayBillIntent.OnMissingStayRequestFormClicked)
        //then
        verifyEvents(
            AccountActivityMissingStayBillEvents.NavigateToWebView("missing past stay url")
        )
    }

    @Test
    fun `given viewModel initialized with contact us URL when onClickContactUs is clicked then verify NavigateToWebView event`() {
        //given
        setupConfigModelMocks(
            ConfigModelKeys.KEY_LINK_CONTACT_US_URL to "contact us url"
        )
        setupViewModel()
        //when
        viewModel.processIntent(AccountActivityMissingStayBillIntent.OnContactUsClicked)
        //then
        verifyEvents(
            AccountActivityMissingStayBillEvents.NavigateToWebView("contact us url")
        )
    }

    private fun setupConfigModelMocks(vararg links: Pair<String, String>) {
        every { mrtContentResolver.getStringArray(any()) } returns emptyArray()
        every { configRepository.config() } returns flowOf(
            defaultData<ConfigModel>().copy(
                mobileNativeAppLinks = mapOf(*links)
            )
        )
    }
}
