package com.marriott.mrt.v10.core.repositories.great_landing

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.v3.services.first_copy.FirstCopyService
import com.marriott.mrt.core.network.v3.services.first_copy.request.FirstCopyReservationRequest
import com.marriott.mrt.core.network.v3.services.first_copy.response.FirstCopyResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.FirstCopyAnalytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

/**
 * Builder class used to Make First Copy API for Booking Flow - Great Landing.
 */
class GreatLandingBookingBuilder @Inject constructor(
        private val authManager: AuthManager,
        private val userRepository: UserRepository,
        private val mrtDateResolver: MRTDateResolver,
        private val mrtContentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val firstCopyAnalytics: FirstCopyAnalytics,
        @Named(NetworkEndpointModule.GREAT_LANDING_ENDPOINT)
        val glEndpoint: RetrofitEndpoint
) {
    private val TAG by lazy { GreatLandingBookingBuilder::class.simpleName }

    companion object {
        private const val PAGE_NAME = "Booking Path|Review Reservation"
    }

    private val selectedDateFormatter by lazy {
        mrtDateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }

    suspend fun build(
            booking: BookingModel,
            userPaymentMethodModel: UserPaymentMethodModel?
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val greatLandingEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CHINA_FIRST_COPY_BOOKING)

        // Great Landing: Call First Copy Booking flow API, if device locale is CN and if FF is ON.
        // Call Enrollment once First Copy API call is success else return error.
        if (LocaleUtils.isMainlandChinaLocale() && greatLandingEnabled) {
            val firstCopyResponse = postFirstCopyReservation(booking, userPaymentMethodModel)

            if (firstCopyResponse.isSuccess) {
                // Call Analytics
                firstCopyAnalytics.trackFirstCopyAPISuccess(PAGE_NAME)
            } else {
                (firstCopyResponse as? Either.Failure)?.reason?.let {
                    firstCopyAnalytics.trackFirstCopyAPIError(
                            PAGE_NAME,
                            AppConfig.FIRST_COPY_BASE_URL,
                            it.code.orEmpty(),
                            it.apiErrorMessage?.messages?.firstOrNull()?.message
                                    ?: it.message.orEmpty()
                    )
                }

                // Return Error to UI
                return@withContext Either.Failure(
                        ApiError(mrtContentResolver.getString(R.string.CHINA_FIRST_COPY_ERROR))
                )
            }
        }

        // great landing was not needed OR if it was, it was successful
        return@withContext Either.Success(Unit)
    }

    /**
     * Makes the FirstCopy API call for Booking Flow - Great Landing
     */
    private suspend fun postFirstCopyReservation(
            booking: BookingModel,
            selectedPayment: UserPaymentMethodModel?
    ): Either<FirstCopyResponse, ApiError> {
        val userInfoData = populateUserInfo(booking)
        val certificates = if (booking.reservation.appliedCertificates.isNotEmpty()) {
            booking.reservation.appliedCertificates.map { it.certificateNumber }.joinToString()
        } else {
            ""
        }

        if (userInfoData == null) {
            return Either.Failure(ApiError(message = null))
        }

        val timeStamp = DateUtils.getCurrentDateTimeInChineseTimezone().orEmpty()

        val productRate = booking.roomRate.selectedRate?.productRates?.firstOrNull()
        val request = FirstCopyReservationRequest(
                firstName = userInfoData.firstName,
                lastName = userInfoData.lastName,
                phone = userInfoData.phone,
                email = userInfoData.email,
                postalCode = userInfoData.postalCode,
                country = userInfoData.country,
                city = userInfoData.city,
                addressLine1 = userInfoData.addressLine1,
                addressLine2 = userInfoData.addressLine2,
                stateProvince = userInfoData.stateProvince,
                other = StringConstants.EMPTY_STRING,
                isRedemption = booking.isBookingWithPoints().toString(),
                propertyCode = booking.search.area.property?.propertyCode.orEmpty(),
                arrivalDate = selectedDateFormatter.formatMs(booking.search.startDate),
                departureDate = selectedDateFormatter.formatMs(booking.search.endDate),
                altCustID = authManager.customerId.orEmpty(),
                marketCode = productRate?.rateSegments?.firstOrNull()?.marketCode.orEmpty(),
                currencyCode = productRate?.grandTotalRate?.originCurrency.orEmpty(),
                grossRevenue = productRate?.grandTotalRate?.originValue.toString(),
                cardHolderName = selectedPayment?.cardNickName.orEmpty(),
                lastFourDigitsCC = selectedPayment?.last4DigitCardNumber.orEmpty(),
                paymentIssuerType = selectedPayment?.issuerType.orEmpty(),
                ratePlanCode = productRate?.rateSegments?.firstOrNull()?.planTypeCode.orEmpty(),
                roomPoolCode = booking.roomRate.selectedRate?.roomTypeId.orEmpty(),
                totalCashUsed = productRate?.grandTotalRate?.originValue.toString(),
                totalPointUsed = productRate?.grandTotalPointsRate?.points?.toString()
                        .orEmpty(),
                certificateUsed = certificates,
                termConditionTimestamp = timeStamp,
                crossBorderTimestamp = timeStamp,
                bookingTimestamp = timeStamp
        )

        return executeModelProviderRequest {
            glEndpoint.service<FirstCopyService>().postFirstCopyReservation(request)
        }
    }

    /**
     * Populates user information from BookingModel either from TempGuestInfo or from userRepo
     */
    private suspend fun populateUserInfo(booking: BookingModel): UserInfoData? {
        if (booking.reservation.temporaryGuestInfo != null) {
            booking.reservation.temporaryGuestInfo.let {
                return UserInfoData(
                        firstName = it.firstName,
                        lastName = it.lastName,
                        phone = it.phoneNumber,
                        email = it.emailAddress,
                        postalCode = it.postalCode.orEmpty(),
                        country = it.countryCode,
                        city = it.city,
                        addressLine1 = it.addressLine1,
                        addressLine2 = it.addressLine2.orEmpty(),
                        stateProvince = it.stateProvince
                )
            }
        } else if (authManager.customerIdOrEmpty.isNotEmpty()) {
            val userInfoModel = userRepository.userInfo
                    .observeUser()
                    .filterTerminalValues()
                    .first()
                    .value()

            userInfoModel?.run {
                val firstAddress = addresses.firstOrNull()
                return UserInfoData(
                        firstName = givenName,
                        lastName = lastName,
                        phone = phones.firstOrNull()?.phoneNumber.orEmpty(),
                        email = emails.firstOrNull()?.emailAddress.orEmpty(),
                        postalCode = firstAddress?.postalCode.orEmpty(),
                        country = firstAddress?.countryCode.orEmpty(),
                        city = firstAddress?.city.orEmpty(),
                        addressLine1 = firstAddress?.addressLine1.orEmpty(),
                        addressLine2 = firstAddress?.addressLine2.orEmpty(),
                        stateProvince = firstAddress?.state.orEmpty()
                )
            } ?: TLogger.e(TAG, "UserInfoModel missing some data: $userInfoModel")
        }
        TLogger.e(TAG, "Failed to generate user info")
        return null
    }

    /**
     * A data class to carry the user information for First Copy API
     */
    private data class UserInfoData(
            val firstName: String,
            val lastName: String,
            val phone: String,
            val email: String,
            val postalCode: String,
            val country: String,
            val city: String,
            val addressLine1: String,
            val addressLine2: String,
            val stateProvince: String
    )
}
