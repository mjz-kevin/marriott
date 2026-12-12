package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.cache.DiskCacheUtils
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.folio.Accommodations
import com.marriott.mrt.v10.core.persistence.models.folio.FolioModel
import com.marriott.mrt.v10.core.persistence.models.folio.TripsBasicInformation
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.folio.FolioRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.PhoneUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view.AccountActivityHotelBillDateSection
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view.AccountActivityHotelBillLineItem
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class AccountActivityHotelBillViewModel @Inject constructor(
        private val userRepository: UserRepository,
        @ApplicationContext private val context: Context,
        private val propertyRepository: PropertyRepository,
        private val folioRepository: FolioRepository,
        private val configRepository: ConfigRepository, private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val hotelBillPDFGenerator: HotelBillPDFGenerator, private val brandInfo: BrandInfo
) : MarriottBaseViewModel<AccountActivityHotelBillViewState, AccountActivityHotelBillEvents>() {

    companion object {
        private val TAG by lazy { AccountActivityHotelBillViewModel::class.java.simpleName }
        private const val REWARDS_NUMBER_NO_OF_CHARS_MASKED = 5
    }

    private val parseDate: (String?) -> Date? = { string ->
        string?.let {
            try {
                dateResolver.genericDateParse(it)
            } catch (e: Exception) {
                TLogger.d(TAG, e.message)
                null
            }
        }
    }

    override fun buildInitialState(): AccountActivityHotelBillViewState =
            AccountActivityHotelBillViewState()

    override fun onCleared() {
        super.onCleared()
        // Clearing all files which ends with .pdf assuming we only have pdf files related to Hotel Bill
        // inside files folder in Internal storage
        val dir = File(
                context.filesDir.toString().plus("/")
                        .plus(HotelBillPDFGenerator.HOTEL_BILLS_CACHED_DIRECTORY)
        )
        if (dir.exists()) {
            DiskCacheUtils.deleteDir(dir)
        }
    }

    fun setAccountActivityHotelBillDetails(
            startDate: String, endDate: String, folioId: String, propertyId: String
    ) {
        viewModelScope.launch {
            propertyRepository.getPropertyInformation(propertyId).observeProperty()
                    .filterSuccessfulValues().collect {
                        updateState {
                            copy(
                                    propertyInfoModel = it,
                                    title = it.propertyName,
                                    address = (it.addressLine1).plus(
                                            StringConstants.COMMA_SPACE_STRING
                                    ).plus(it.addressCity).plus(StringConstants.COMMA_SPACE_STRING)
                                            .plus(it.addressStateProvince)
                                            .plus(StringConstants.COMMA_SPACE_STRING)
                                            .plus(it.addressCountryDescription)
                                            .plus(StringConstants.SPACE_CHAR)
                                            .plus(it.addressPostalCode),
                                    phone = it.phones.firstOrNull().let { phoneNumber ->
                                        PhoneUtils.formatPhoneNumber(phoneNumber).orEmpty()
                                    },
                                    brandCode = it.brandCode.getOrDefault(),
                            )
                        }
                    }
        }
        populateGuestAndRewardsInfo(startDate, endDate, folioId, propertyId)
    }

    fun navigateBack() {
        sendEvent(AccountActivityHotelBillEvents.NavigateBack)
    }

    // function to open Google map with latitude , longitude and label
    fun onLocationClicked() {
        currentState.propertyInfoModel?.let { propertyInfo ->
            sendEvent(
                    AccountActivityHotelBillEvents.OnLocationClicked(
                            propertyInfo.latitude.getOrDefault(),
                            propertyInfo.longitude.getOrDefault(), currentState.title,
                            propertyInfo.fullAddress(), propertyInfo.countryCode.orEmpty()
                    )
            )
        }
    }

    fun onPhoneNumberClicked() {
        sendEvent(
                AccountActivityHotelBillEvents.OnPhoneNumberClicked(
                        currentState.phone.getOrDefault()
                )
        )
    }

    fun onChargesCreditSelected(isReferenceNumber: Boolean) {
        updateState { copy(showReferenceNumber = isReferenceNumber) }
    }

    fun onPrivacyRowClicked() {
        viewModelScope.launch {
            sendEvent(
                    AccountActivityHotelBillEvents.NavigateToWebView(
                            configRepository.config().first().getFullMobileNativeAppLink(
                                    key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                                    contentResolver = contentResolver
                            )
                    )
            )
        }
    }

    fun onShareClicked() {
        viewModelScope.launch {
            currentState.propertyInfoModel?.let {
                val userInfo = userRepository.userInfo.observe().filterSuccessfulValues().first()
                val userRewards = userRepository.rewards.observe().filterSuccessfulValues().first()

                val privacyUrl = configRepository.config().first().getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                        contentResolver = contentResolver
                )

                val address = userInfo.addresses.firstOrNull()
                val tripInfo = currentState.folioModel?.tripsItemBasicInformation?.firstOrNull()

                val jobName = contentResolver.getString(R.string.STAY_FOLIO_TEXT_HOTEL_BILL) +
                                " ${currentState.guestNumber}-${tripInfo?.endDate}"

                val hotelBillDataItem = HotelBillDataItem(
                        brandDrawableId = brandInfo.getBrandLogo(
                                it.brandCode, it.propertyCode, it.hasUniqueLogo
                        ).getOrDefault(), propertyName = it.propertyName,
                        propertyContactNumber = currentState.phone,
                        propertyAddressLine1 = it.addressLine1,
                        propertyAddressLine2 = "${it.addressCity} ${it.addressStateProvince} " +
                                "${it.addressCountryDescription} ${it.addressPostalCode}",
                        guestName = userInfo.lastName + "/" + userInfo.givenName,
                        guestAddressLine1 = address?.addressLine1,
                        guestAddressLine2 = address?.addressLine2,
                        guestAddressLine3 = address?.let {
                            "${it.city} ${it.state} ${it.postalCode}"
                        },
                        guestAddressLine4 = address?.countryCode,
                        maskedMemberNumber = "*".repeat(5) + userRewards.rewardsNumber.drop(5),
                        datesOfStay = tripInfo?.let {
                            "${it.startDate ?: ""} - ${it.endDate ?: ""}"
                        },
                        endDate = tripInfo?.endDate,
                        roomNumber = currentState.roomNumber,
                        guestNumber = currentState.folioModel?.id?.getOrDefault(),
                        groupNumber = tripInfo?.groupNumber?.ifEmpty { null }?.getOrDefault("NA"),
                        jobName = jobName,
                        splitItemsList = currentState.folioModel?.splits ?: emptyList()
                )
                val path = generateAndSharePDFFile(hotelBillDataItem, privacyUrl)
                if (hotelBillDataItem.splitItemsList.isNotEmpty()) {
                    sendEvent(AccountActivityHotelBillEvents.OnShareClicked(path))
                }
            }
        }
    }

    /**
     * Get data and populate Guest and Rewards Information to the hotel bill screen
     *
     * @param startDate - Hotel Stay Account Activity Start Date
     * @param endDate - Hotel Stay Account Activity End Date
     * @param propertyId - Property Id of the Hotel Stay
     */
    private fun populateGuestAndRewardsInfo(
            startDate: String, endDate: String, folioId: String, propertyId: String
    ) {
        viewModelScope.launch {
            val userInfoModel = userRepository.userInfo.observe().filterSuccessfulValues().first()
            val userRewardsModel = userRepository.rewards.observe().filterSuccessfulValues().first()

            userInfoModel.addresses.firstOrNull()?.let {
                updateState {
                    copy(guestAddress = it.let { address ->
                        address.addressLine1 + ", " +
                                (address.addressLine2.ifEmpty { null }?.let { "$it, " } ?: "") +
                                address.city + ", " +
                                address.state + ", " +
                                address.postalCode + ", " +
                                address.countryCode
                    })
                }
            }
            updateState {
                copy(
                        memberNumber = userRewardsModel.rewardsNumber,
                        memberNumberContentDescription = contentResolver.getString(
                                R.string.STAY_FOLIO_TEXT_MEMBER_NUMBER
                        ).plus(userRewardsModel.rewardsNumber)
                )
            }
            fetchFolio(
                    memberNumber = currentState.memberNumber, startDate = startDate,
                    endDate = endDate, folioId = folioId, propertyId = propertyId
            )
        }
    }

    /**
     * Get Folio data from API based on RewardsNumber, start date and end date of Hotel stay Account activity
     *
     * @param memberNumber - Rewards number of user
     * @param startDate - Hotel Stay Account Activity Start Date
     * @param endDate - Hotel Stay Account Activity End Date
     * @param propertyId - Property Id of the Hotel Stay
     */
    private fun fetchFolio(
            memberNumber: String, startDate: String, endDate: String, folioId: String,
            propertyId: String
    ) {
        viewModelScope.launch {
            val foliosModelList = folioRepository.getFolios(
                    memberNumber, startDate, endDate, propertyId
            )

            // TODO: Trips fragment is not sending the folioId yet hence keeping this check, delete it once trips sends folioId
            val folioModel = foliosModelList.value()?.firstOrNull { it.id == folioId }
                    ?: foliosModelList.value()?.firstOrNull()

            updateTripsBasicInformation(folioModel?.tripsItemBasicInformation)
            updateAccommodationsInformation(folioModel?.accommodations)
            val listData = createChargesByDate(folioModel)

            val totalCharges = folioModel?.splits?.firstOrNull()?.totalCharges.let { amount ->
                scaleValueByDecimalPlaces(
                        amount?.originValue.getOrDefault(0.0),
                        amount?.originValueDecimalPoint.getOrDefault(0)
                )
            }
            val totalBalance = folioModel?.splits?.firstOrNull()?.totalCharges.let { amount ->
                scaleValueByDecimalPlaces(
                        amount?.originValue?.minus(
                                folioModel?.splits?.firstOrNull()?.totalCredits?.originValue
                                        ?: 0.0
                        ) ?: 0.0, amount?.originValueDecimalPoint.getOrDefault(0)
                ) + " " + amount?.originCurrency.orEmpty()
            }
            updateState {
                copy(
                        guestNumber = folioModel?.id.orEmpty(),
                        guestNumberContentDescription = contentResolver.getString(
                                R.string.GUEST_NUMBER_ADA
                        ).plus(" ").plus(folioModel?.id.orEmpty()),
                        currencySymbol = folioModel?.splits?.firstOrNull()?.totalCharges?.originCurrency?.getEnumValue<CurrencyType>()?.symbol.orEmpty(),
                        hotelBillList = listData, totalCharges = totalCharges,
                        totalBalance = totalBalance, folioModel = folioModel
                )
            }
        }
    }

    private fun createChargesByDate(
            folioModel: FolioModel?
    ): List<AccountActivityHotelBillDateSection> {
        val currencySymbol: String =
                folioModel?.splits?.firstOrNull()?.totalCharges?.originCurrency?.getEnumValue<CurrencyType>()?.symbol.orEmpty()
        val creditType = "CREDIT"

        return folioModel?.splits?.firstOrNull()?.items.let { items ->
            items?.groupBy { item -> item.transactionDate }?.mapNotNull { map ->
                val date = parseDate(map.key)?.let { date ->
                    dateResolver.dateToString(
                            date, R.string.DATE_DAY_MONTH_DATE_YEAR
                    )
                }.orEmpty()

                val values = map.value
                val lineItems = values.map { value ->
                    val amount = scaleValueByDecimalPlaces(
                            value.amount.originValue, value.amount.originValueDecimalPoint
                    )
                    AccountActivityHotelBillLineItem(
                            value.description, value.reference, amount, value.type == creditType
                    )
                }
                AccountActivityHotelBillDateSection(date, lineItems)
            }
        } ?: emptyList()
    }

    private fun updateAccommodationsInformation(accommodations: List<Accommodations>?) {
        accommodations?.firstOrNull().let { accommodation ->
            updateState {
                copy(
                        roomNumber = accommodation?.roomNumber.orEmpty(),
                        roomNumberContentDescription = contentResolver.getString(
                                R.string.ROOM_NUMBER_ADA
                        ).plus(" ").plus(accommodation?.roomNumber.orEmpty())
                )
            }
        }
    }

    private fun updateTripsBasicInformation(
            tripsBasicInformationList: List<TripsBasicInformation>?
    ) {
        tripsBasicInformationList?.firstOrNull().let { tripsBasicInformation ->
            var checkInDate = tripsBasicInformation?.startDate
            var checkOutDate = tripsBasicInformation?.endDate

            checkInDate = parseDate(checkInDate)?.let { date ->
                dateResolver.dateToString(
                        date, R.string.DATE_DAY_MONTH_DATE_YEAR
                )
            }
            checkOutDate = parseDate(checkOutDate)?.let { date ->
                dateResolver.dateToString(
                        date, R.string.DATE_DAY_MONTH_DATE_YEAR
                )
            }
            var groupNumber = "NA"
            if (!tripsBasicInformation?.groupNumber.isNullOrEmpty()) {
                groupNumber = tripsBasicInformation?.groupNumber.toString()
            }
            updateState {
                copy(
                        checkInDate = checkInDate.orEmpty(), checkOutDate = checkOutDate.orEmpty(),
                        groupNumber = groupNumber,
                        checkInDateContentDescription = contentResolver.getString(
                                R.string.STAY_CHECK_IN_TITLE
                        ).plus(checkInDate),
                        checkOutDateContentDescription = contentResolver.getString(
                                R.string.CHECK_OUT_LABEL
                        ).plus(checkOutDate),
                        groupNumberContentDescription = contentResolver.getString(
                                R.string.GROUP_NUMBER_ADA
                        ).plus(" ").plus(groupNumber)

                )
            }
        }
    }

    private fun scaleValueByDecimalPlaces(originalValue: Double, places: Int): String {
        return Convert.scaleValueByDecimalPlacesWithoutZeroStripping(
                originalValue, places
        )
    }

    private fun generateAndSharePDFFile(
            hotelBillDataItem: HotelBillDataItem, privacyUrl: String
    ): String {
        val pdfFile = hotelBillPDFGenerator.generatePDF(hotelBillDataItem, privacyUrl)
        return pdfFile.absolutePath
    }
}
