package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery.AdditionalAccessInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery.DigitalKeys
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery.Key
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery.OnHotelOpsDigitalKeyDetail
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery.SharedKey
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRecipientSharedMobileKey
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRecipientSharedMobileKey.Recipient
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayReservationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayStatusType
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ReservationMobileKeyInfoBuilderTest :
    MarriottBaseBuilderTest<ReservationMobileKeyInfoBuilder>() {

    private val tripsService: TripsService = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "conf456"
        private const val DEVICE_ID = "device789"
        private const val ARRIVAL_DATE = "2025-08-20"
        private const val PROPERTY_CODE = "PROP001"
    }

    override fun builderProvider(): ReservationMobileKeyInfoBuilder =
        ReservationMobileKeyInfoBuilder(
            tripsAPIService = tripsService,
            dateResolver = dateResolver
        )

    @Before
    fun setupTest() {
        setupBuilder()
        registerDefaultValue(
            HotelOpsSharedDigitalKeyStatus::class,
            HotelOpsSharedDigitalKeyStatus.ACCEPTED
        )
    }

    @Test
    fun `given build is invoked with valid confirmation number then validate response is set to ReservationStayInfo`() =
        runTest {
            coEvery {
                tripsService.fetchReservationMobileKeyInfo(input = any())
            } returns buildReservationMobileKeyInfoData()

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE
            )

            result.verifySuccess {
                this.tripId isEqualTo CONFIRMATION_NUMBER
                this.mobileKeyStatus isEqualTo MobileKeyStatus.KEY_READY
                this.nonRoomAccessInformation isEqualTo listOf("parking")
                this.isKeyShareEligible isEqualTo true
                this.isKeyLinkedToMPG isEqualTo true
                this.sharedKeyTokenExpirationPeriod isEqualTo "1 month"
            }
        }

    @Test
    fun `given build is invoked and fetchReservationMobileKeyInfo returns failure then return failure with APIError`() =
        runTest {
            coEvery {
                tripsService.fetchReservationMobileKeyInfo(any())
            } returns EitherUtils.buildGQLFailureError()

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE
            )

            result.verifyFailure()
        }

    @Test
    fun `given fetchReservationMobileKeyInfo is invoked and with successful response but onHotelOpsDigitalKeyDetail is null then return failure`() =
        runTest {
            val mockReservationMobileKeyInfo =
                defaultData<AndroidDttReservationMobileKeyInfoQuery.Data>().copy(
                    hotelOperations = AndroidDttReservationMobileKeyInfoQuery.HotelOperations(
                        guestServices = AndroidDttReservationMobileKeyInfoQuery.GuestServices(
                            digitalKeys = defaultData<DigitalKeys>().copy(
                                onHotelOpsDigitalKeyDetail = null
                            )
                        )
                    )

                )

            coEvery {
                tripsService.fetchReservationMobileKeyInfo(any())
            } returns EitherUtils.buildGQLSuccessEither(
                data = mockReservationMobileKeyInfo
            )

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE
            )

            result.verifyFailure()
        }

    private fun buildReservationMobileKeyInfoData(): Either.Success<GQLResponse<AndroidDttReservationMobileKeyInfoQuery.Data>> {
        registerDefaultValue(
            HotelOpsStayStatusType::class,
            HotelOpsStayStatusType.NONE
        )
        registerDefaultValue(
            HotelOpsStayReservationStatus::class,
            HotelOpsStayReservationStatus.CHECKED_OUT
        )

        val guestServices =
            defaultData<AndroidDttReservationMobileKeyInfoQuery.GuestServices>().copy(
                digitalKeys = defaultData<DigitalKeys>().copy(
                    onHotelOpsDigitalKeyDetail = defaultData<OnHotelOpsDigitalKeyDetail>().copy(
                        key = defaultData<Key>().copy(
                            status = HotelOpsDigitalKeyStatus.READY,
                            additionalAccessInformation = listOf(
                                defaultData<AdditionalAccessInformation>().copy(
                                    name = "parking"
                                )
                            ),
                            isEligibleForKeyShare = true,
                            isKeyLinkedToDevice = true,
                            keyShareTokenValidityPeriod = "1 month",
                            maxSharedDigitalRoomKeys = 1,
                            issuedAt = "2025-05-12T18:17:12Z"
                        ),
                        sharedKeys = listOf(
                            defaultData<SharedKey>().copy(
                                androidRecipientSharedMobileKey = defaultData<AndroidRecipientSharedMobileKey>().copy(
                                    status = defaultData<HotelOpsSharedDigitalKeyStatus>(),
                                    recipient = defaultData<Recipient>().copy(
                                        givenName = "Test",
                                        nickName = "nickName",
                                        surName = "surName",
                                    ),
                                    token = "token"
                                )
                            )
                        )
                    )
                )
            )

        val hotelOperations =
            defaultData<AndroidDttReservationMobileKeyInfoQuery.HotelOperations>().copy(
                guestServices = guestServices
            )

        val data = AndroidDttReservationMobileKeyInfoQuery.Data(
            hotelOperations = hotelOperations
        )

        return EitherUtils.buildGQLSuccessEither(data, "Reservation Mobile key info")
    }
}
