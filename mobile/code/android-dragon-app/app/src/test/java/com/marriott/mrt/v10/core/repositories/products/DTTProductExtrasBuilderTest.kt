package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdProductExtrasQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAcceptedPaymentMethod
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAcceptedPaymentMethod.AcceptedPaymentMethod
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAcceptedPaymentMethod.CreditCard
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidLookup
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidProductExtra
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidProductExtra.AcceptedPaymentMethods
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentMethodTypeEnum
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.booking.ProductPaymentMethods
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.util.UUID

class DTTProductExtrasBuilderTest : MarriottBaseBuilderTest<DTTProductExtrasBuilder>() {

    private val bookingGQLService: BookingGQLService = mockk()
    private val propertyRepository: PropertyRepository = mockk()
    private val propertyInfoModelState: MRTModelState<PropertyInfoModel> = mockk()
    private val propertyPoliciesModelState: MRTModelState<PropertyPoliciesModel> = mockk()

    companion object {
        private const val DEFAULT_ANY = "default"
    }

    private val propertyId = "WASSV"

    private val acceptedCardTypes = listOf(
            CreditCardType.AMERICAN_EXPRESS
    )
    private val paymentMethods = listOf(
            ProductPaymentMethods(
                    id = "CreditCard",
                    asGuarantee = true,
                    asPayment = false
            )
    )

    override fun builderProvider(): DTTProductExtrasBuilder = DTTProductExtrasBuilder(
            propertyRepository = propertyRepository,
            bookingGQLService = bookingGQLService
    )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)

        coEvery {
            propertyRepository.getPropertyInformation(propertyId)
        } returns propertyInfoModelState

        every {
            propertyInfoModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(defaultData<PropertyInfoModel>().copy(isMaxHotel = false))
        )

        coEvery {
            propertyRepository.getPolicyInformation(propertyId)
        } returns propertyPoliciesModelState

        every {
            propertyPoliciesModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(defaultData<PropertyPoliciesModel>().copy(petsAllowed = false))
        )
    }

    @Test
    fun `GIVEN valid product id AND valid property id AND successful service call WHEN buildProductExtras() is called THEN a product extras model is returned`() {
        // GIVEN
        val productId = UUID.randomUUID().toString()
        val expectedProductExtras = defaultData<ProductExtrasModel>().copy(
                productId = productId,
                paymentInfo = PaymentInfoModel(
                        acceptedCardTypes = acceptedCardTypes,
                        paymentMethods = paymentMethods
                )
        )
        val mockProductExtrasResponse = createProductExtrasMock()

        coEvery {
            bookingGQLService.getProductByIdProductExtras(
                    productId = productId
            )
        } returns EitherUtils.buildGQLSuccessEither(mockProductExtrasResponse)

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.buildProductExtras(
                    productId = productId,
                    propertyId = propertyId
            )

            //THEN
            result.verifySuccess {
                this isEqualTo expectedProductExtras
            }
        }
    }

    @Test
    fun `GIVEN valid product id AND valid property id AND there is an error fetching product extras from service WHEN buildProductExtras() is called THEN an api error is returned`() {
        //GIVEN
        val productId = UUID.randomUUID().toString()
        val expectedError = "Server Error"

        coEvery {
            bookingGQLService.getProductByIdProductExtras(
                    productId = productId
            )
        } returns EitherUtils.buildGQLFailureError(expectedError)

        setupBuilder()
        runTest {
            //WHEN
            val result = builder.buildProductExtras(
                    productId = productId,
                    propertyId = propertyId
            )

            //THEN
            result.verifyFailure {
                this.message isEqualTo expectedError
            }
        }
    }

    private fun createProductExtrasMock(): AndroidProductByIdProductExtrasQuery.Data =
            AndroidProductByIdProductExtrasQuery.Data(
                    commerce = AndroidProductByIdProductExtrasQuery.Commerce(
                            product = AndroidProductByIdProductExtrasQuery.Product(
                                    productById = defaultData<AndroidProductByIdProductExtrasQuery.ProductById>().copy(
                                            androidProductExtra = defaultData<AndroidProductExtra>().copy(
                                                    acceptedPaymentMethods = defaultData<AcceptedPaymentMethods>().copy(
                                                            androidHotelRoomAcceptedPaymentMethod = defaultData<AndroidHotelRoomAcceptedPaymentMethod>().copy(
                                                                    acceptedPaymentMethods = listOf(
                                                                        defaultData<AcceptedPaymentMethod>().copy(
                                                                                asGuarantee = true,
                                                                                asPayment = false,
                                                                                typeCode = "CreditCard",
                                                                                typeEnum = CommercePaymentMethodTypeEnum.CREDIT_CARD_TYPE
                                                                        )
                                                                    ),
                                                                    creditCards = listOf(
                                                                            defaultData<CreditCard>().copy(
                                                                                    androidLookup = defaultData<AndroidLookup>().copy(
                                                                                            code = CreditCardType.AMERICAN_EXPRESS.dttCode.getOrDefault(),
                                                                                            description = "American Express",
                                                                                            enumCode = CreditCardType.AMERICAN_EXPRESS.code,
                                                                                    )
                                                                            )
                                                                    )
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            )
}
