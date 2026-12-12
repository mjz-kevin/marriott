package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateStayServiceRequestMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateStayServiceRequestMutation.Item
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateStayServiceRequestMutation.OnHotelOpsCreateStayServiceRequest
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateStayServiceRequestMutation.Status
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsServiceRequestStatusSummary
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayServiceCategoryType
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptions
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CreateServiceRequestBuilderTest : MarriottBaseBuilderTest<CreateServiceRequestBuilder>() {

    private val tripsService: TripsService = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)

    override fun builderProvider(): CreateServiceRequestBuilder =
            CreateServiceRequestBuilder(
                    tripsService = tripsService,
                    mrtDateResolver = mrtDateResolver,
            )

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `validate happy path for creating a service request`() = runTest {
        registerDefaultValue(
                OnHotelOpsCreateStayServiceRequest::class,
                defaultData<OnHotelOpsCreateStayServiceRequest>().copy(
                        status = HotelOpsServiceRequestStatusSummary.SUCCESS,
                        items = listOf(
                                Item(id = "serviceRequestId", status = null)
                        )
                )
        )

        coEvery {
            tripsService.createServiceRequests(params = any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateStayServiceRequestMutation.Data>()
        )

        val result = builder.createServiceRequest(
                params = buildParams()
        )

        result.verifySuccess()
    }

    @Test
    fun `validate gql succeeds but response contained an error`() = runTest {
        coEvery {
            tripsService.createServiceRequests(params = any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateStayServiceRequestMutation.Data>()
        )

        val result = builder.createServiceRequest(
                params = buildParams()
        )

        result.verifyFailure()
    }

    @Test
    fun `validate tripsService returns a failure`() = runTest {
        coEvery {
            tripsService.createServiceRequests(params = any())
        } returns EitherUtils.buildGQLFailureError()

        val result = builder.createServiceRequest(
                params = buildParams()
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure on success but gql response has error`() = runTest {
        coEvery {
            tripsService.createServiceRequests(params = any())
        } returns buildGQLSuccessWithError()

        val result = builder.createServiceRequest(
                params = buildParams()
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure on success but response is empty`() = runTest {
        coEvery {
            tripsService.createServiceRequests(params = any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateStayServiceRequestMutation.Data>()
        )

        val result = builder.createServiceRequest(
                params = buildParams()
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure on success but summary status is failed`() = runTest {
        registerDefaultValue(
                OnHotelOpsCreateStayServiceRequest::class,
                defaultData<OnHotelOpsCreateStayServiceRequest>().copy(
                        status = HotelOpsServiceRequestStatusSummary.FAILED
                )
        )

        coEvery {
            tripsService.createServiceRequests(params = any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateStayServiceRequestMutation.Data>()
        )

        val result = builder.createServiceRequest(
                params = buildParams()
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure on success but summary status is partial`() = runTest {
        registerDefaultValue(
                OnHotelOpsCreateStayServiceRequest::class,
                defaultData<OnHotelOpsCreateStayServiceRequest>().copy(
                        status = HotelOpsServiceRequestStatusSummary.PARTIAL
                )
        )

        coEvery {
            tripsService.createServiceRequests(params = any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateStayServiceRequestMutation.Data>()
        )

        val result = builder.createServiceRequest(
                params = buildParams()
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure on success but response has item error`() = runTest {
        registerDefaultValue(
                OnHotelOpsCreateStayServiceRequest::class,
                defaultData<OnHotelOpsCreateStayServiceRequest>().copy(
                        status = HotelOpsServiceRequestStatusSummary.SUCCESS,
                        items = listOf(
                                buildItemWithError()
                        )
                )
        )

        coEvery {
            tripsService.createServiceRequests(params = any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateStayServiceRequestMutation.Data>()
        )

        val result = builder.createServiceRequest(
                params = buildParams()
        )

        result.verifyFailure()
    }

    @Test
    @Suppress("LongMethod")
    fun `validate service requests category type request mappings`() = runTest {
        ServiceRequestCategoryType.TOWELS_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.TOWELS
        ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BATH_TOWEL
        ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.HAND_TOWEL
        ServiceRequestCategoryType.WASH_CLOTH_TOWEL_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.WASHCLOTH
        ServiceRequestCategoryType.BATH_MAT_TOWEL_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BATH_MAT
        ServiceRequestCategoryType.ROBE_TOWEL_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.ROBE
        ServiceRequestCategoryType.BEDDING_AND_PILLOW_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BEDDING_AND_PILLOWS
        ServiceRequestCategoryType.FEATHER_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.FEATHER_PILLOW
        ServiceRequestCategoryType.FOAM_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.FOAM_PILLOW
        ServiceRequestCategoryType.BLANKET_BEDDING_AND_PILLOW_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BLANKET
        ServiceRequestCategoryType.SHEET_SET_BEDDING_AND_PILLOW_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SHEET_SET
        ServiceRequestCategoryType.BATH_AMENITIES_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BATH_AMENITIES
        ServiceRequestCategoryType.BATH_SALT_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BATH_SALT
        ServiceRequestCategoryType.BODY_LOTION_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BODY_LOTION
        ServiceRequestCategoryType.BODY_WASH_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BODY_WASH
        ServiceRequestCategoryType.COMB_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.COMB
        ServiceRequestCategoryType.CONDITIONER_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.CONDITIONER
        ServiceRequestCategoryType.COTTON_ROUNDS_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.COTTON_ROUNDS
        ServiceRequestCategoryType.COTTON_SWABS_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.COTTON_SWABS
        ServiceRequestCategoryType.DENTAL_KIT_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.DENTAL_KIT
        ServiceRequestCategoryType.EMERY_BOARD_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.EMERY_BOARD
        ServiceRequestCategoryType.FACE_WASH_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.FACIAL_CLEANSER
        ServiceRequestCategoryType.HAIR_GEL_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.HAIR_GEL
        ServiceRequestCategoryType.HAIRBRUSH_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.HAIRBRUSH
        ServiceRequestCategoryType.LOOFAH_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.LOOFAH
        ServiceRequestCategoryType.MAKEUP_REMOVER_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.MAKEUP_REMOVER_WIPE
        ServiceRequestCategoryType.MOUTHWASH_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.MOUTHWASH
        ServiceRequestCategoryType.NAIL_POLISH_REMOVER_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.NAIL_POLISH_REMOVER
        ServiceRequestCategoryType.RAZOR_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.RAZOR
        ServiceRequestCategoryType.SEWING_KIT_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SEWING_KIT
        ServiceRequestCategoryType.SHAMPOO_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SHAMPOO
        ServiceRequestCategoryType.SHAVING_CREAM_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SHAVE_CREAM
        ServiceRequestCategoryType.SHAVING_KIT_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SHAVING_KIT
        ServiceRequestCategoryType.SHOE_SHINE_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SHOE_POLISHER
        ServiceRequestCategoryType.SHOWER_CAP_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SHOWER_CAP
        ServiceRequestCategoryType.SOAP_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SOAP
        ServiceRequestCategoryType.STAIN_REMOVER_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.STAIN_REMOVER
        ServiceRequestCategoryType.TOOTHBRUSH_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.TOOTHBRUSH
        ServiceRequestCategoryType.TOOTHPASTE_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.TOOTHPASTE
        ServiceRequestCategoryType.VANITY_BATH_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.VANITY_KIT
        ServiceRequestCategoryType.ROOM_AMENITIES_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.ROOM_AMENITIES
        ServiceRequestCategoryType.POWER_ADAPTER_SET_ROOM_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.POWER_ADAPTER
        ServiceRequestCategoryType.MINIBAR_REFILL_ROOM_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.MINIBAR_REFILL
        ServiceRequestCategoryType.TEA_COFFEE_REPLENISHMENT_ROOM_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.TEA_COFFEE_REPLENISHMENT
        ServiceRequestCategoryType.HANGERS_ROOM_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.EXTRA_HANGERS
        ServiceRequestCategoryType.SLIPPERS_ROOM_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SLIPPERS
        ServiceRequestCategoryType.BATHROBE_ROOM_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BATHROBE
        ServiceRequestCategoryType.HYPERICE_KIT_ROOM_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.HYPERICE_KIT
        ServiceRequestCategoryType.BALA_KIT_ROOM_AMENITIES_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.BALA_KIT
        ServiceRequestCategoryType.HOUSEKEEPING_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.EXTRA_HOUSEKEEPING
        ServiceRequestCategoryType.VALET_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.VALET
        ServiceRequestCategoryType.LUGGAGE_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.LUGGAGE_ASSISTANCE
        ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY.toHotelOpsStayServiceCategoryType()
        ServiceRequestCategoryType.SET_TIME_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SET_TIME
        ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_CATEGORY.toHotelOpsStayServiceCategoryType()
        ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.LAUNDRY_DRY_CLEANING
        ServiceRequestCategoryType.CRIB_DELIVERY_CATEGORY.toHotelOpsStayServiceCategoryType()
        ServiceRequestCategoryType.CRIB_DELIVERY_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.CRIB_DELIVERY
        ServiceRequestCategoryType.SHOE_SHINE_CATEGORY.toHotelOpsStayServiceCategoryType()
        ServiceRequestCategoryType.SHOE_SHINE_SUB_CATEGORY.toHotelOpsStayServiceCategoryType() isEqualTo HotelOpsStayServiceCategoryType.SHOE_SHINE
    }

    private fun buildGQLSuccessWithError(): Either.Success<GQLResponse<AndroidCreateStayServiceRequestMutation.Data>> {
        return Either.Success(
                GQLResponse(
                        response = defaultData<AndroidCreateStayServiceRequestMutation.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidCreateServiceRequest"
                )
        )
    }

    private fun buildItemWithError(): Item {
        return Item(
                id = null,
                status = listOf(
                        Status(
                                __typename = "Status",
                                androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                        httpStatus = HttpResponseStatus.ERROR_NOT_FOUND
                                )
                        )
                )
        )
    }

    private fun buildParams() = DTTCreateServiceRequestParams(
            orderId = "order-id",
            confirmationNumber = "confirmation-number",
            arrivalDate = "arrival-date",
            departureTime = "departure-time",
            propertyCode = "property-code",
            serviceOptionsList = ServiceRequestCategoryType.entries.map {
                ServiceOptions(
                        categoryType = ServiceRequestCategoryType.TOWELS_CATEGORY,
                        quantity = 1,
                        comment = null,
                        dueDate = null
                )
            },
    )
}
