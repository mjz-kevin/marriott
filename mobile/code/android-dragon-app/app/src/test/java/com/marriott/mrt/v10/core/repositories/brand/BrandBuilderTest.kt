package com.marriott.mrt.v10.core.repositories.brand

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidBrandsQuery
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.Tools
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.BrandGQLService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * Unit tests for BrandBuilder.
 */
class BrandBuilderTest : MarriottBaseBuilderTest<BrandBuilder>() {

    private val brandService = mockk<BrandGQLService>()
    override fun builderProvider() = BrandBuilder(brandService)

    @Test
    fun `assert error mapped correctly`() {
        setupBuilder()

        // stub out what should be returned from the service call.
        coEvery {
            brandService.fetchBrands()
        } returns EitherUtils.buildGQLFailureError()

        runTest {
            val result = builder.buildBrands()
            // assert its a failure and provide the message it should match
            result.verifyError(message = "stubbed error")

        }
    }

    @Test
    fun `assert two brands successfully returned`() {
        setupBuilder()

        // set up stubbed data.
        coEvery {
            brandService.fetchBrands()
        } returns buildGQLBrandData()

        runTest {
            val result = builder.buildBrands()

            //validate success and data is being mapped correctly
            result.verifySuccess {
                size isEqualTo 2
                this[0].localizedBrandName isEqualTo "test1"
                this[1].localizedBrandName isEqualTo "test2"
            }
        }
    }

    private fun buildGQLBrandData(): Either.Success<GQLResponse<AndroidBrandsQuery.Data>> {
        val edgeBrands = AndroidBrandsQuery.Brands(
                listOf(
                        AndroidBrandsQuery.Edge(
                                AndroidBrandsQuery.Node(
                                        id = Tools.generateString(),
                                        name = "test1"
                                )
                        ),
                        AndroidBrandsQuery.Edge(
                                AndroidBrandsQuery.Node(
                                        id = Tools.generateString(),
                                        name = "test2"
                                )
                        )
                )
        )

        val responseData = AndroidBrandsQuery.Data(edgeBrands)
        return EitherUtils.buildGQLSuccessEither(responseData, "Brand Service")
    }

}
