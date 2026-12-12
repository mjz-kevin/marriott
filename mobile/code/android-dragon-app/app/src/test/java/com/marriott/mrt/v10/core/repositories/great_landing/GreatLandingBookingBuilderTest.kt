package com.marriott.mrt.v10.core.repositories.great_landing

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.network.v3.services.first_copy.FirstCopyService
import com.marriott.mrt.core.network.v3.services.first_copy.response.FirstCopyResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.FirstCopyAnalytics
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.utils.mockCustomerModelStateError
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.text.SimpleDateFormat

class GreatLandingBookingBuilderTest : MarriottBaseBuilderTest<GreatLandingBookingBuilder>() {

    private val authManager = mockk<AuthManager>(relaxed = true)
    private val contentResolver = mockk<MRTContentResolver>()
    private val dateResolver = mockk<MRTDateResolver>()
    private val userRepository = mockk<UserRepository>()
    private val featureFlagRepository = mockk<FeatureFlagRepository>()
    private val copyAnalytics = mockk<FirstCopyAnalytics>(relaxed = true)
    private val endpoint = mockk<RetrofitEndpoint>()
    private val glService = mockk<FirstCopyService>()

    override fun builderProvider() = GreatLandingBookingBuilder(
            authManager = authManager,
            userRepository = userRepository,
            mrtDateResolver = dateResolver,
            mrtContentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
            firstCopyAnalytics = copyAnalytics,
            glEndpoint = endpoint
    )

    override fun setupBuilder() {
        every {
            dateResolver.getDateFormatter(
                    R.string.API_DEFAULT_FORMAT
            )
        } returns SimpleDateFormat("yyyy-MM-dd")
        super.setupBuilder()
    }

    @Test
    fun `given feature flag is disabled and locale is CN then return success immediately`() {
        setupEligibility(featureFlagEnabled = false)
        setupBuilder()

        runTest {
            val result = builder.build(
                    booking = buildBookingModel(),
                    userPaymentMethodModel = defaultData()
            )

            result.verifySuccess()

            coVerify(exactly = 0) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    @Test
    fun `given feature flag is enabled but locale is not CN then return success immediately`() {
        setupEligibility(cnLocale = false)
        setupBuilder()

        runTest {
            val result = builder.build(
                    booking = buildBookingModel(),
                    userPaymentMethodModel = defaultData()
            )

            result.verifySuccess()

            coVerify(exactly = 0) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    @Test
    fun `given great landing eligible when user model returned then return success`() {
        setupEligibility()
        setupBuilder()
        setupApiResponse()
        every { authManager.customerIdOrEmpty } returns "id"
        every { userRepository.userInfo } returns mockCustomerModelStateSuccess(getUserInfoModel())

        runTest {
            val result = builder.build(
                    booking = buildBookingModel(),
                    userPaymentMethodModel = defaultData()
            )

            result.verifySuccess()

            coVerify(exactly = 1) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 1) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }

        }
    }

    @Test
    fun `given great landing eligible when temp guest info provided returned then return success`() {
        setupEligibility()
        setupBuilder()
        setupApiResponse()

        runTest {
            val result = builder.build(
                    booking = buildBookingModel(withTemp = true, withPoints = true),
                    userPaymentMethodModel = defaultData()
            )

            result.verifySuccess()

            coVerify(exactly = 1) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 1) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }

        }
    }

    @Test
    fun `given great landing eligible and user model fails then return failure`() {
        setupEligibility()
        setupBuilder()
        setupApiResponse()
        every { authManager.customerIdOrEmpty } returns "id"
        every { contentResolver.getString(any()) } returns "error message"
        every { userRepository.userInfo } returns mockCustomerModelStateError()

        runTest {
            val result = builder.build(
                    booking = buildBookingModel(),
                    userPaymentMethodModel = defaultData()
            )

            result.verifyFailure()

            coVerify(exactly = 0) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
            }

            verify(exactly = 1) {
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    @Test
    fun `given great landing, user is not signed in, and no temp provided then return failure`() {
        setupEligibility()
        setupBuilder()
        setupApiResponse()
        every { authManager.customerIdOrEmpty } returns StringConstants.EMPTY_STRING
        every { contentResolver.getString(any()) } returns "error message"

        runTest {
            val result = builder.build(
                    booking = buildBookingModel(),
                    userPaymentMethodModel = defaultData()
            )

            result.verifyFailure()

            coVerify(exactly = 0) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
            }

            verify(exactly = 1) {
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    @Test
    fun `given great landing eligible when user model is successful but great landing fails then return failure`() {
        setupEligibility()
        setupBuilder()
        setupApiResponse(success = false)
        every { authManager.customerIdOrEmpty } returns "id"
        every { contentResolver.getString(any()) } returns "error message"
        every { userRepository.userInfo } returns mockCustomerModelStateSuccess(getUserInfoModel())

        runTest {
            val result = builder.build(
                    booking = buildBookingModel(),
                    userPaymentMethodModel = defaultData()
            )

            result.verifyFailure()

            coVerify(exactly = 1) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
            }

            verify(exactly = 1) {
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    private fun setupEligibility(
            featureFlagEnabled: Boolean = true,
            cnLocale: Boolean = true
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.CHINA_FIRST_COPY_BOOKING
            )
        } returns featureFlagEnabled

        mockkObject(LocaleUtils)
        every { LocaleUtils.isMainlandChinaLocale() } returns cnLocale
    }

    private fun setupApiResponse(success: Boolean = true) {
        coEvery { endpoint.service<FirstCopyService>() } returns glService
        if (success) {
            coEvery { glService.postFirstCopyReservation(any()) } returns FirstCopyResponse(
                    documentId = "someid"
            )
        } else {
            coEvery { glService.postFirstCopyReservation(any()) } throws HttpException(
                    Response.error<FirstCopyResponse>(400, mockk<ResponseBody>(relaxed = true))
            )
        }

    }

    private fun buildBookingModel(
            withTemp: Boolean = false,
            withPoints: Boolean = false
    ): BookingModel {
        return BookingModel().run {
            val reservationCopy = if (withTemp) {
                reservation.copy(
                        temporaryGuestInfo = TemporaryGuestInfo(
                                firstName = "first",
                                lastName = "last",
                                phoneNumber = "17036080904",
                                emailAddress = "email@email.com",
                                postalCode = "22152",
                                country = "CN",
                                city = "some city",
                                addressLine1 = "address line 1",
                                addressLine2 = "address line 2",
                                stateProvince = "state",
                                countryCode = "CN",
                                shouldSave = true,
                                addressTypeCode = "P"
                        )
                )
            } else {
                reservation
            }

            val searchCopy = if (withPoints) {
                search.copy(rateNameCodes = listOf(Pair(CODE_POINTS, CODE_POINTS)))
            } else {
                search
            }

            val roomRateCopy = if (withPoints) {
                roomRate.copy(
                        selectedRate = defaultData<RoomProductModel>().copy(
                                productRates = listOf(defaultData<RateProduct>().copy(rateCategoryCode = CODE_POINTS))
                        )
                )
            } else {
                roomRate
            }

            copy(
                    reservation = reservationCopy,
                    search = searchCopy,
                    roomRate = roomRateCopy
            )
        }
    }

    private fun getUserInfoModel(): UserInfoModel {
        val userAddress = defaultData<UserAddressModel>()
        return defaultData<UserInfoModel>().copy(
                givenName = "first",
                lastName = "last",
                phones = listOf(
                        UserPhoneModel(
                                phoneNumber = "7039090330",
                            countryCode = "1",
                                phoneTypeDescription = "type",
                            phoneCode = "1"
                        )
                ),
                emails = listOf(UserEmailModel(emailAddress = "email@email.com", isPrimary = true)),
                addresses = listOf(userAddress)

        )
    }
}
