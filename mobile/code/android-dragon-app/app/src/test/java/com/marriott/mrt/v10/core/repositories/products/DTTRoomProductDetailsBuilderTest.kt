package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdRoomDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidLookup
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRoomDetails
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.UUID

class DTTRoomProductDetailsBuilderTest : MarriottBaseBuilderTest<DTTRoomProductDetailsBuilder>() {

    private val bookingGQLService: BookingGQLService = mockk()

    override fun builderProvider(): DTTRoomProductDetailsBuilder = DTTRoomProductDetailsBuilder(
            bookingGQLService = bookingGQLService
    )

    @Test
    fun `GIVEN productId input is valid AND exists WHEN buildRoomProductDetails() is executed AND returns room details THEN return roomProductDetails model`() {
        // Given
        val productId = UUID.randomUUID().toString()
        val descriptions = listOf("abc", "def", "ghi")
        val mockRoomDetailsResponse = createRoomDetailsMock(descriptions)
        val expectedRoomDetails = RoomProductDetailsModel(
                productId = productId,
                roomDescriptionList = descriptions.map { RoomFeature(it, descriptions) }
        )

        coEvery {
            bookingGQLService.getProductByIdRoomDetails(productId)
        } returns EitherUtils.buildGQLSuccessEither(mockRoomDetailsResponse)

        setupBuilder()

        runTest {
            //When
            val result = builder.buildRoomProductDetails(productId)

            //Then
            result.verifySuccess {
                this isEqualTo expectedRoomDetails
            }
        }
    }

    @Test
    fun `GIVEN productId input is valid AND error fetching RoomDetails WHEN buildRoomProductDetails() is executed AND returns GQLError THEN return failure with error message`() {
        //Given
        val productId = UUID.randomUUID().toString()
        val error = "GQL Error"
        val errorMock = EitherUtils.buildGQLFailureError(errorMessage = error)

        coEvery {
            bookingGQLService.getProductByIdRoomDetails(productId)
        } returns errorMock

        setupBuilder()

        runTest {
            //When
            val result = builder.buildRoomProductDetails(productId)

            //Then
            result.verifyError(
                    message = error
            )
        }
    }

    @Test
    fun `GIVEN productId input is NOT valid OR does NOT exist WHEN buildRoomProductDetails() is executed AND return empty room details THEN return empty roomDescriptionList within roomProductDetails model`() {
        //Given
        val productId = UUID.randomUUID().toString()
        val expectedRoomDetails = RoomProductDetailsModel(
                productId = productId,
                roomDescriptionList = emptyList()
        )

        coEvery {
            bookingGQLService.getProductByIdRoomDetails(productId)
        } returns EitherUtils.buildGQLSuccessEither(createRoomDetailsMock(emptyList()))

        setupBuilder()

        runTest {
            //When
            val result = builder.buildRoomProductDetails(productId)

            //Then
            result.verifySuccess {
                this isEqualTo expectedRoomDetails
            }
        }
    }

    private fun createRoomDetailsMock(
        description: List<String>
    ): AndroidProductByIdRoomDetailsQuery.Data {
        val descriptions = description.map {
            AndroidRoomDetails.Detail(
                descriptions = description,
                type = defaultData<AndroidRoomDetails.Type>().copy(
                    __typename = "Lookup",
                    androidLookup = defaultData<AndroidLookup>().copy(
                        code = it,
                        description = it
                    )
                )

            )
        }

        return AndroidProductByIdRoomDetailsQuery.Data(
                AndroidProductByIdRoomDetailsQuery.Commerce(
                        AndroidProductByIdRoomDetailsQuery.Product(
                                AndroidProductByIdRoomDetailsQuery.ProductById(
                                        __typename = "HotelRoom",
                                        androidRoomDetails = AndroidRoomDetails(
                                                descriptions = defaultData<AndroidRoomDetails.Descriptions>().copy(
                                                        details = descriptions
                                                )
                                        ),
                                        androidDttResponseStatus = null
                                )
                        )
                )
        )
    }
}
