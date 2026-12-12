package com.marriott.mrt.v10.features.booking.sub_features.guest_info

import android.widget.CompoundButton
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.guest.GuestRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoState
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.launch
import org.junit.Test

class GuestInfoViewModelTest : MarriottBaseTest() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val guestRepository: GuestRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)
    private val countryDialingCodeModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val countryNameModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val addressTypesModelState: MRTModelState<LookupModel> = mockk(relaxed = true)
    private val stateNamesModelState: MRTModelState<LookupModel> = mockk(relaxed = true)

    private val compoundButton: CompoundButton = mockk(relaxed = true)

    private val initialViewState = GuestInfoState(zipCodeHintLabel = R.string.EDIT_GUEST_INFO_ZIPCODE_OPTIONAL_TITLE)
    private val defaultRateId = "rateId"
    private val defaultStartDate = System.currentTimeMillis()
    private val defaultSelectedProperty = SelectedPropertyModel(
            propertyCode = "NYCXR",
        propertyName = "The St. Regis New York"
    )

    private fun viewModelProvider(): GuestInfoViewModel = GuestInfoViewModel(
            userRepository,
            lookupsRepository,
            bookingRepository,
            guestRepository,
            contentResolver,
            authManager
    )

    @Test
    fun `processIntent OnBackClicked sends NavigateBack event`() {
        val viewModel = viewModelProvider()
        val eventObserver: (GuestInfoEvents) -> Unit = mockk(relaxed = true)
        testScope.launch { viewModel.observeEvents(this, eventObserver) }

        viewModel.processIntent(GuestInfoIntent.OnBackClicked)

        verify { eventObserver.invoke(GuestInfoEvents.NavigateBack) }
    }

    @Test
    fun `processIntent OnEmailChanged updates state`() {
        val viewModel = viewModelProvider()
        val email = "john@example.com"

        viewModel.processIntent(GuestInfoIntent.OnEmailChanged(email))

        email isEqualTo viewModel.currentState.emailAddress
        viewModel.currentState.emailAddressErrorMsg.isNull()
    }

    @Test
    fun `china locale sets optional address hint labels after init`() {
        mockkObject(LocaleUtils)
        every { LocaleUtils.isChinaMarketCustomer() } returns true

        val viewModel = viewModelProvider()

        R.string.EDIT_GUEST_INFO_STREET_ADDRESS_OPTIONAL_TITLE isEqualTo viewModel.currentState.addressLine1HintLabel
        R.string.EDIT_GUEST_INFO_CITY_OPTIONAL_TITLE isEqualTo viewModel.currentState.cityHintLabel

        unmockkObject(LocaleUtils)
    }

}
