package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.folio.FolioModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.folio.FolioRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.PhoneUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
class AccountDetailsViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val propertyRepository: PropertyRepository,
        private val folioRepository: FolioRepository,
        private val dateResolver: MRTDateResolver,
        private val mrtContentResolver: MRTContentResolver,
        private val bookingRepository: BookingRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        analytics: AccountDetailsAnalytics,
        private val wishlistRepository: WishlistRepository,
        private val wishlistAnalytics: AccountDetailWishlistAnalytics
) : MarriottBaseViewModel<AccountDetailsState, AccountDetailsEvents>(analytics),
    WishListInfoActions by WishListInfoActionImpl(
            wishlistRepository,
            userRepository,
            mrtContentResolver,
            featureFlagRepository
    ) {

    companion object {
        private val TAG = AccountDetailsViewModel::class.simpleName
    }

    private val monthDateYearFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_FULL)
    }

    private val parseDate: (String?) -> Date? = { string ->
        string?.let {
            try {
                dateResolver.genericDateParse(string)
            } catch (e: Exception) {
                TLogger.d(TAG, e.message)
                null
            }
        }
    }

    private val pointFormatter = NumberFormat.getInstance(Locale.getDefault())

    override fun buildInitialState(): AccountDetailsState {
        return AccountDetailsState()
    }

    // function to open Google map with latitude , longitude and label
    fun onLocationClicked(item: AccountActivityAddressItem) {
        sendEvent(
                AccountDetailsEvents.OnLocationClicked(
                        item.latitude,
                        item.longitude,
                        item.propertyName ?: "",
                        item.address ?: "",
                        item.propertyCountryCode ?: ""
                )
        )
    }

    fun onPhoneNumberClicked(phoneNumber: String) {
        sendEvent(AccountDetailsEvents.OnPhoneNumberClicked(phoneNumber))
    }

    fun onHotelBillClicked(item: AccountActivityHotelBillItem) {
        sendEvent(AccountDetailsEvents.OnHotelBillClicked(item.id, item.propertyId))
    }

    /**
     * This function pass account activity details data from fragment to viewstate for data binding
     *
     * @param accountActivityItem AccountActivity data passed as args
     */
    fun setAccountActivityDetails(
            accountActivityItem: AccountActivityItem
    ) {
        val date = parseDate(accountActivityItem.startDate)
        viewModelScope.launch {
            val propertyInfo = propertyRepository.getPropertyInformation(
                    accountActivityItem.propertyId
            ).observeProperty()
                    .filterSuccessfulValues().first()

            updateState {
                copy(
                        propertyId = accountActivityItem.propertyId,
                        date = date?.let {
                            monthDateYearFormatter.format(it)
                        }.orEmpty(),
                        title = propertyInfo.propertyName,
                        numberOfNights = parseDate(
                                accountActivityItem.startDate
                        )?.calculateNumberOfNights(
                                parseDate(accountActivityItem.endDate),
                                0
                        ).getOrDefault(),
                        baseEarning = accountActivityItem.base,
                        eliteEarning = accountActivityItem.bonus,
                        extraEarning = "+" + pointFormatter.format(
                                accountActivityItem.extraEarning
                        ),
                        points = abs(accountActivityItem.pointsEarned),
                        // Display extra earning only when points and extra earning values are more than 0
                        isExtraEarningAvailable = (accountActivityItem.pointsEarned > 0 && accountActivityItem.extraEarning > 0),
                        address = mapToAccountActivityAddressItem(propertyInfo)
                )
            }

            val rewardsNumber = userRepository.rewards.observe().filterSuccessfulValues().first().rewardsNumber
            val folioLoadingState = folioRepository.getFolios(
                    rewardsNumber,
                    accountActivityItem.startDate,
                    accountActivityItem.endDate,
                    accountActivityItem.propertyId
            )

            val bills = folioLoadingState.successValue()?.map {
                mapToAccountActivityHotelBillItem(it, accountActivityItem.propertyId)
            }

            updateState { copy(hotelBillList = bills) }
        }

        viewModelScope.launch {
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
                viewModelScope.collectWishListStatus(accountActivityItem.propertyId) {
                    updateHeartIcon(it)
                }
            }
        }
    }

    fun navigateBack() {
        sendEvent(AccountDetailsEvents.NavigateBack)
    }

    fun onStayAgainClicked() = viewModelScope.launch {
        currentState.propertyId?.let {
            bookingRepository.clearBooking()
            sendEvent(AccountDetailsEvents.OnStayAgainClicked(it))
        }
    }

    /**
     * Save a user's changes to this hotel's favorite state in the background
     * that way if they navigate away it will still finish saving.
     *
     * Immediately updates the heart icon to appear more responsive, but if there is a
     * failure to save their favorite, will uncheck the UI to accurately represent state.
     */
    fun onFavoriteClicked() {
        viewModelScope.launch {
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
                wishlistAnalytics.propertyHeartClicked()

                currentState.propertyId?.let { propertyId ->
                    // Update Wishlist with given property
                    addPropertyToWishlist(propertyId).let {
                        when (it) {
                            is WishListActionResult.LaunchBottomSheet -> sendEvent(
                                    AccountDetailsEvents.NavigateToCreateWishList(
                                            propertyId = propertyId
                                    )
                            )

                            is WishListActionResult.Complete -> sendEvent(
                                    AccountDetailsEvents.DisplayConfirmationMessage(
                                            it.message, propertyId
                                    )
                            )
                        }
                    }
                }
            }
        }
    }

    // Adding the address lines only when it is not empty else it will show empty space with comma
    private fun getFormattedAddress(property: PropertyInfoModel): String {
        return listOfNotNull(
                property.addressLine1.nullIfEmpty(), property.addressCity.nullIfEmpty(),
                property.addressStateProvinceCode.nullIfEmpty(),
                property.addressCountryDescription.nullIfEmpty()
        ).joinToString(", ").let { address ->
            property.addressPostalCode.nullIfEmpty()?.let {
                "$address it"
            } ?: address
        }
    }

    private fun updateHeartIcon(isAdding: Boolean) = viewModelScope.launch {
        updateState { copy(propertyIsFavourite = isAdding) }
    }

    private fun mapToAccountActivityAddressItem(propertyInfo: PropertyInfoModel) =
            AccountActivityAddressItem(
                    address = getFormattedAddress(propertyInfo),
                    latitude = propertyInfo.latitude.getOrDefault(),
                    longitude = propertyInfo.longitude.getOrDefault(),
                    propertyName = propertyInfo.propertyName,
                    propertyCountryCode = propertyInfo.countryCode.orEmpty(),
                    phone = propertyInfo.phones.firstOrNull().let {
                        PhoneUtils.formatPhoneNumber(it)
                    }
            )

    private fun mapToAccountActivityHotelBillItem(
            it: FolioModel, propertyId: String
    ): AccountActivityHotelBillItem {
        val currencySymbol: String = (
                it.splits?.firstOrNull()
                        ?.totalCharges?.originCurrency?.getEnumValue()
                        ?: CurrencyType.USD
                ).symbol
        val price = Convert.scaleValueByDecimalPlaces(
                it.splits?.firstOrNull()?.totalCharges?.originValue.getOrDefault(
                        0.00
                ),
                it.splits?.firstOrNull()?.totalCharges?.originValueDecimalPoint
        )
        return AccountActivityHotelBillItem(
                id = it.id,
                amount = mrtContentResolver.getString(
                        R.string.FLEXIBLE_DATES_RATE_FORMAT,
                        currencySymbol,
                        price
                ),
                confirmationNumber = it.tripsItemBasicInformation.firstOrNull()?.confirmationNumber.getOrDefault(),
                propertyId = propertyId
        )
    }
}
