package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserAccountProgramPartnersQuery
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.CoBrandPartner
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.Relationship
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLProgramPartnersBuilderTest : MarriottBaseBuilderTest<GQLProgramPartnersBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)
    override fun builderProvider(): GQLProgramPartnersBuilder =
            GQLProgramPartnersBuilder(userGQLService)

    @Test
    fun `given customerId when initiate fetchUserAccountProgramPartners api call then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.fetchUserAccountProgramPartners(any()) } returns Either.Failure(
                reason = GQLError(operationName = "Customer Id is NULL or blank")
        )
        //when
        runTest {
            val programPartnerResponse = builder.build(
                    customerId = "",
                    existingModel = getMyProgramPartners()
            )
            //then
            programPartnerResponse.verifyError()
        }
    }

    @Test
    fun `given empty customerId when initiate fetchUserAccountProgramPartners api call then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.fetchUserAccountProgramPartners(any()) } returns Either.Failure(
                reason = GQLError(operationName = "Customer Id is NULL or blank")
        )
        //when
        runTest {
            val programPartnerResponse = builder.build(
                    customerId = "customerId",
                    existingModel = getMyProgramPartners(),
            )
            //then
            programPartnerResponse.verifyError()
        }
    }

    @Test
    fun `given fetchUserAccountProgramPartners request is called and when response is success then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkProgramPartnersSuccessGQLData()
        setupBuilder()
        coEvery { userGQLService.fetchUserAccountProgramPartners(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val programPartnerResponse = builder.build(
                    customerId = "customerId",
                    existingModel = getMyProgramPartners(),
            )
            //then
            programPartnerResponse.verifySuccess()
        }
    }

    @Test
    fun `given fetchUserAccountProgramPartners request is called and when response is success with null then validate error`() {
        //given
        val mockkSuccessResponse = mockkProgramPartnersSuccessNullGQLData()
        setupBuilder()
        coEvery { userGQLService.fetchUserAccountProgramPartners(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val programPartnerResponse = builder.build(
                    customerId = "customerId",
                    existingModel = getMyProgramPartners(),
            )
            //then
            programPartnerResponse.verifyError()
        }
    }

    @Test
    fun `given fetchUserAccountProgramPartners request is called when response is success with error then validate error`() {
        //given
        setupBuilder()
        coEvery { userGQLService.fetchUserAccountProgramPartners(any()) } returns Either.Success(
                defaultData<GQLResponse<AndroidUserAccountProgramPartnersQuery.Data>>().copy(
                        hasError = true
                )
        )
        //when
        runTest {
            val programPartnerResponse = builder.build(
                    customerId = "customerId",
                    existingModel = getMyProgramPartners(),
            )
            //then
            programPartnerResponse.verifyError()
        }
    }

    private fun mockkProgramPartnersSuccessGQLData(): GQLResponse<AndroidUserAccountProgramPartnersQuery.Data> {
        val loyaltyInformationData =
                defaultData<AndroidUserAccountProgramPartnersQuery.LoyaltyInformation>()
                        .copy(
                                programPartners = getProgramPartners()
                        )
        val mutationData = AndroidUserAccountProgramPartnersQuery.Data(
                loyaltyInformation = loyaltyInformationData
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUserAccountProgramPartnersQuery.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun mockkProgramPartnersSuccessNullGQLData(): GQLResponse<AndroidUserAccountProgramPartnersQuery.Data> {
        val loyaltyInformationData =
                defaultData<AndroidUserAccountProgramPartnersQuery.LoyaltyInformation>()
                        .copy(
                                programPartners = null
                        )
        val mutationData = AndroidUserAccountProgramPartnersQuery.Data(
                loyaltyInformation = loyaltyInformationData
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUserAccountProgramPartnersQuery.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun getProgramPartners() =
            defaultData<AndroidUserAccountProgramPartnersQuery.ProgramPartners>().copy(
                    relationshipList =
                    relationshipList(),
                    coBrands = getCoBrands()
            )

    private fun relationshipList() = AndroidUserAccountProgramPartnersQuery.RelationshipList(
            __typename = "Relation",
            onProgramPartnerRelationshipList = defaultData<AndroidUserAccountProgramPartnersQuery.OnProgramPartnerRelationshipList>().copy(
                    relationships = listOf(
                            defaultData<AndroidUserAccountProgramPartnersQuery.Relationship>().copy(
                                    relationshipId = "",
                                    relationshipType = defaultData<AndroidUserAccountProgramPartnersQuery.RelationshipType>().copy(
                                            code = "code",
                                            lookup = "lookup"
                                    ),
                                    relatedEntityId = "",
                                    attributes = listOf(
                                            defaultData<AndroidUserAccountProgramPartnersQuery.Attribute>().copy(
                                                    key = "key",
                                                    value = "value"
                                            )
                                    )
                            )
                    )
            )

    )

    private fun getCoBrands() = listOf(
            defaultData<AndroidUserAccountProgramPartnersQuery.CoBrand>().copy(
                    partner = defaultData<AndroidUserAccountProgramPartnersQuery.Partner>().copy(
                            code = "code",
                            description = "description",
                            label = "label"
                    )
            )
    )

    private fun getMyProgramPartners() = defaultData<MyProgramPartners>().copy(
            altCustomerId = "altCustomerId",
            relationships = listOf(
                    defaultData<Relationship>().copy(
                            relationshipId = "relationshipId",
                            relationshipTypeCode = "relationshipTypeCode",
                            relatedEntityId = "relatedEntityId"
                    )
            ),
            cobrandPartners = listOf(
                    defaultData<CoBrandPartner>().copy(
                            code = "code",
                            description = "description",
                            label = "label"
                    )
            )
    )

}
