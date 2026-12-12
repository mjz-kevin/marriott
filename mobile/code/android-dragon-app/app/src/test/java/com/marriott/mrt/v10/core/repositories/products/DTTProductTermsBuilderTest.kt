package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdTermsAndConditionsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidTermsAndConditions
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidTermsAndConditions.TermsAndConditions
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductReward
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.util.UUID

class DTTProductTermsBuilderTest : MarriottBaseBuilderTest<DTTProductTermsBuilder>() {

    private val bookingGQLService: BookingGQLService = mockk()

    companion object {
        private const val DEFAULT_ANY = "default"
    }

    override fun builderProvider(): DTTProductTermsBuilder = DTTProductTermsBuilder(
            bookingGQLService = bookingGQLService
    )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)
    }

    @Test
    fun `GIVEN valid product id AND successful service T&C call WHEN buildProductTerms() is called THEN a product terms model is returned`() {
        // GIVEN
        val productId = UUID.randomUUID().toString()
        val expectedProductTerms = defaultData<ProductTermsModel>().copy(
                productId = productId,
                productReward = ProductReward(
                        isApplied = false,
                        description = emptyList()
                ),
                freeCancellationUntil = "default"
        )
        val mockProductTermsResponse = createProductTermsMock()

        coEvery {
            bookingGQLService.getProductByIdTermsAndConditions(
                    productId = productId
            )
        } returns EitherUtils.buildGQLSuccessEither(mockProductTermsResponse)

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.buildProductTerms(
                    productId = productId
            )

            //THEN
            result.verifySuccess {
                this isEqualTo expectedProductTerms
            }
        }
    }

    @Test
    fun `GIVEN valid product id AND there is an error fetching terms and conditions from service WHEN buildProductTerms() is called THEN an api error is returned`() {
        //GIVEN
        val productId = UUID.randomUUID().toString()

        coEvery {
            bookingGQLService.getProductByIdTermsAndConditions(
                    productId = productId
            )
        } returns EitherUtils.buildGQLFailureError("Server Error")

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.buildProductTerms(
                    productId = productId
            )

            //THEN
            result.verifyFailure()
        }
    }

    private fun createProductTermsMock(): AndroidProductByIdTermsAndConditionsQuery.Data =
            AndroidProductByIdTermsAndConditionsQuery.Data(
                    commerce = AndroidProductByIdTermsAndConditionsQuery.Commerce(
                            product = AndroidProductByIdTermsAndConditionsQuery.Product(
                                    productById = defaultData<AndroidProductByIdTermsAndConditionsQuery.ProductById>().copy(
                                            androidTermsAndConditions = AndroidTermsAndConditions(
                                                    termsAndConditions = defaultData<TermsAndConditions>()
                                            )
                                    )
                            )
                    )
            )
}
