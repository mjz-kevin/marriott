package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterLoyaltyPromotionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterLoyaltyPromotionsMutation.Edge
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterLoyaltyPromotionsMutation.Node
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterLoyaltyPromotionsMutation.RegisterLoyaltyPromotions
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLUserPromotionsBuilderTest : MarriottBaseBuilderTest<GQLUserPromotionsBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): GQLUserPromotionsBuilder =
            GQLUserPromotionsBuilder(userGQLService)

    @Test
    fun `given registerLoyaltyPromotion request being called when Promotions model is not empty and response is success then validate success response`() {
        //given
        val mockkRegisterLoyaltyPromotionsSuccessResponse = mockRegisterLoyaltyPromotionsGQLData(
                AndroidRegisterLoyaltyPromotionsMutation.Promotions(
                        total = 1,
                        edges = listOf(
                                Edge(
                                        node = Node(
                                                "SN 24",
                                                AndroidRegisterLoyaltyPromotionsMutation.State(
                                                        "SN 24",
                                                        "description"
                                                )
                                        )
                                )
                        )
                )
        )
        coEvery { userGQLService.registerLoyaltyPromotion(any()) } returns Either.Success(
                mockkRegisterLoyaltyPromotionsSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    id = "",
                    customerId = "customerId"
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    @Test
    fun `given registerLoyaltyPromotion request being called when Promotions model is null and response is success then validate failure response`() {
        //given
        val mockkSuccessResponse = mockRegisterLoyaltyPromotionsGQLData(
                promotion = null,
        )
        coEvery { userGQLService.registerLoyaltyPromotion(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()
        //when

        runTest {
            val gpcLookUpsResponse = builder.build(
                    id = "",
                    customerId = "customerId"
            )
            //then
            gpcLookUpsResponse.verifyError("")
        }
    }

    @Test
    fun `given registerLoyaltyPromotion request being called and response is failure then validate failure response`() {
        //given
        coEvery { userGQLService.registerLoyaltyPromotion(any()) } returns Either.Failure(
                reason = GQLError(operationName = "UserPromotion")
        )
        setupBuilder()
        //when

        runTest {
            val gpcLookUpsResponse = builder.build(
                    id = "",
                    customerId = "customerId"
            )
            //then
            gpcLookUpsResponse.verifyError()
        }
    }

    private fun mockRegisterLoyaltyPromotionsGQLData(promotion: AndroidRegisterLoyaltyPromotionsMutation.Promotions?): GQLResponse<AndroidRegisterLoyaltyPromotionsMutation.Data> {
        val registerLoyaltyPromotions =
                defaultData<RegisterLoyaltyPromotions>().copy(
                        promotions = promotion,
                        status = listOf(
                                AndroidRegisterLoyaltyPromotionsMutation.Status(
                                        __typename = "RegisterLoyaltyPromotions",
                                        responseStatus = ResponseStatus(
                                                code = "200",
                                                httpStatus = 200,
                                                messages = emptyList()
                                        )
                                )
                        )
                )

        val androidRegisterLoyaltyPromotionsData =
                defaultData<AndroidRegisterLoyaltyPromotionsMutation.Data>().copy(
                        registerLoyaltyPromotions = registerLoyaltyPromotions
                )
        val gqlResponse =
                defaultData<GQLResponse<AndroidRegisterLoyaltyPromotionsMutation.Data>>().copy(
                        response = androidRegisterLoyaltyPromotionsData
                )
        return gqlResponse
    }
}
