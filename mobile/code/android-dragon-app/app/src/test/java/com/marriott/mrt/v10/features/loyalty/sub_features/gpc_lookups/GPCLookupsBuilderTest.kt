package com.marriott.mrt.v10.features.loyalty.sub_features.gpc_lookups

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGPCLookupsByTypesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGPCLookupsByTypesQuery.LookupsByType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupType
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.GPCLookupsGQLService
import com.marriott.mrt.v10.core.repositories.gpc_lookups.GPCLookupsBuilder
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GPCLookupsBuilderTest : MarriottBaseBuilderTest<GPCLookupsBuilder>() {
    val service: GPCLookupsGQLService = mockk(relaxed = true)

    override fun builderProvider(): GPCLookupsBuilder {
        return GPCLookupsBuilder(service)
    }

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `given builder is initialized when GPCLookups is called then verify GQL Success Response`() {
        //given
        val mockkSuccessResponse = mockkLookUpsSuccessGQLData()
        coEvery { service.fetchGPCLookups(getMockedGPCLookupTypeList) } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    getMockedGPCLookupTypeList
            ) as? Either.Success
            //then
            gpcLookUpsResponse?.verifySuccess()
        }
    }

    @Test
    fun `given builder is initialized when GPCLookups is called then verify GQL Error Response`() {
        //given
        coEvery { service.fetchGPCLookups(getMockedGPCLookupTypeList) } returns Either.Failure(
                reason = GQLError(operationName = "GPCLookupsError")
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    getMockedGPCLookupTypeList
            ) as? Either.Failure
            //then
            gpcLookUpsResponse?.verifyError()
        }
    }

    @Test
    fun `given GQL response has errors when GPCLookups is called then verify GQL Error Response`() {
        //given
        coEvery { service.fetchGPCLookups(getMockedGPCLookupTypeList) } returns Either.Success(
                defaultData<GQLResponse<AndroidGPCLookupsByTypesQuery.Data>>().copy(
                        hasError = true
                )
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    getMockedGPCLookupTypeList
            ) as? Either.Failure
            //then
            gpcLookUpsResponse?.verifyError()
        }
    }

    private fun mockkLookUpsSuccessGQLData(): GQLResponse<AndroidGPCLookupsByTypesQuery.Data> {
        val lookUpsData = defaultData<AndroidGPCLookupsByTypesQuery.Data>().copy(
                lookupsByTypes = listOf(
                        LookupsByType(
                                label = "label",
                                lookups = listOf(
                                        defaultData<AndroidGPCLookupsByTypesQuery.Lookup>().copy(
                                                code = "code",
                                                label = "label",
                                                description = "description",
                                                enumCode = "enumCode"
                                        )
                                )
                        )
                )
        )

        val gqlResponse =
                defaultData<GQLResponse<AndroidGPCLookupsByTypesQuery.Data>>().copy(
                        response = lookUpsData
                )

        return gqlResponse
    }

    private val getMockedGPCLookupTypeList: List<LookupType>
        get() = listOf(
                LookupType.ACTIVITY_OPTIONS,
                LookupType.BEVERAGE_ALCOHOL_OPTIONS
        )
}
