package com.marriott.mrt.v10.core.repositories.user

import android.content.SharedPreferences
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserRewardsInformationQuery
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.persistence.SharedPreferencesConstants
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Named

class GQLUserRewardsBuilderTest : MarriottBaseBuilderTest<GQLUserRewardsBuilder>() {

    private val userGQLService: UserGQLService = mockk(relaxed = true)

    @Named(SharedPreferencesConstants.RewardsNumberPrefs.NAME)
    val mRewardSharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    override fun builderProvider(): GQLUserRewardsBuilder =
            GQLUserRewardsBuilder(
                    userGQLService = userGQLService,
                    mRewardSharedPrefs = mRewardSharedPrefs,
                    dateResolver = dateResolver,
                    contentResolver = contentResolver
            )

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given builder is initialized when customerId is EMPTY then verify GQL Error Response`() {
        //given
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    existingModel = null,
                    customerId = ""
            ) as? Either.Failure
            //then
            gpcLookUpsResponse?.verifyError()
        }
    }

    @Test
    fun `given builder is initialized when customerId is not EMPTY then verify GQL Success Response`() {
        //given
        val mockkSuccessResponse = mockkUserRewardsSuccessGQLData()
        coEvery { userGQLService.fetchUserRewardsInfo("customerId") } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    existingModel = null,
                    customerId = "customerId"
            ) as? Either.Success
            //then
            gpcLookUpsResponse?.verifySuccess()
        }
    }

    @Test
    fun `given builder is initialized when customerId is not EMPTY then verify GQL Error Response`() {
        //given
        coEvery { userGQLService.fetchUserRewardsInfo("customerId") } returns Either.Failure(
                reason = GQLError(operationName = "userRewardsError")
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    existingModel = null,
                    customerId = "customerId"
            ) as? Either.Failure
            //then
            gpcLookUpsResponse?.verifyError()
        }
    }

    @Test
    fun `given available SNA with expired details when builder maps response then only active awards are included`() {
        val mockResponse = mockkUserRewardsSuccessGQLData(
                snaDetails = listOf(
                        SnaDetail(count = 2, expirationDate = "2020-01-01"),
                        SnaDetail(count = 1, expirationDate = "2099-12-31"),
                        SnaDetail(count = 1, expirationDate = null),
                ),
        )
        coEvery { userGQLService.fetchUserRewardsInfo("customerId") } returns Either.Success(mockResponse)
        setupBuilder()

        runTest {
            val response = builder.build(
                    existingModel = null,
                    customerId = "customerId",
            ) as? Either.Success

            response?.value?.availableSNA?.count isEqualTo 1
            response?.value?.availableSNA?.details?.size isEqualTo 1
            response?.value?.availableSNA?.details?.first()?.count isEqualTo 1
        }
    }

    @Test
    fun `given available SNA expiring today when builder maps response then detail is included`() {
        val today = LocalDate.now().format(
                DateTimeFormatter.ofPattern(MRTDateResolverImpl.API_DATE_FORMAT),
        )
        val mockResponse = mockkUserRewardsSuccessGQLData(
                snaDetails = listOf(SnaDetail(count = 3, expirationDate = today)),
        )
        coEvery { userGQLService.fetchUserRewardsInfo("customerId") } returns Either.Success(mockResponse)
        setupBuilder()

        runTest {
            val response = builder.build(
                    existingModel = null,
                    customerId = "customerId",
            ) as? Either.Success

            response?.value?.availableSNA?.count isEqualTo 3
            response?.value?.availableSNA?.details?.size isEqualTo 1
        }
    }

    @Test
    fun `given all available SNA details are expired when builder maps response then availableSNA count is zero`() {
        val mockResponse = mockkUserRewardsSuccessGQLData(
                snaDetails = listOf(
                        SnaDetail(count = 2, expirationDate = "2020-01-01"),
                        SnaDetail(count = 3, expirationDate = "2019-06-01"),
                ),
        )
        coEvery { userGQLService.fetchUserRewardsInfo("customerId") } returns Either.Success(mockResponse)
        setupBuilder()

        runTest {
            val response = builder.build(
                    existingModel = null,
                    customerId = "customerId",
            ) as? Either.Success

            response?.value?.availableSNA?.count isEqualTo 0
            response?.value?.availableSNA?.details.isNullOrEmpty() isEqualTo true
        }
    }

    private data class SnaDetail(
        val count: Int,
        val expirationDate: String?,
        val issueDate: String = "2025-01-01",
    )

    private fun mockkUserRewardsSuccessGQLData(
            snaDetails: List<SnaDetail> = listOf(SnaDetail(count = 1, expirationDate = "2099-12-31")),
    ): GQLResponse<AndroidUserRewardsInformationQuery.Data> {
        val loyaltyInformation =
                defaultData<AndroidUserRewardsInformationQuery.LoyaltyInformation>().copy(
                        customerId = "customerId",
                        rewards = defaultData<AndroidUserRewardsInformationQuery.Rewards>().copy(
                                number = any(),
                                level = defaultData<AndroidUserRewardsInformationQuery.Level>().copy(
                                        code = "PFS",
                                        description = "description"
                                ),
                                eliteTenure = defaultData<AndroidUserRewardsInformationQuery.EliteTenure>().copy(
                                        details = listOf(
                                                AndroidUserRewardsInformationQuery.Detail(
                                                        years = 1990,
                                                        code = "code",
                                                        description = "description"
                                                )
                                        )
                                )
                        ),
                        suiteNightAwards = defaultData<AndroidUserRewardsInformationQuery.SuiteNightAwards>().copy(
                                available =
                                AndroidUserRewardsInformationQuery.Available(
                                        count = snaDetails.sumOf { it.count },
                                        details = snaDetails.map { detail ->
                                                AndroidUserRewardsInformationQuery.Detail1(
                                                        count = detail.count,
                                                        issueDate = detail.issueDate,
                                                        expirationDate = detail.expirationDate,
                                                )
                                        },
                                )
                        ),
                        certificates = defaultData<AndroidUserRewardsInformationQuery.Certificates>().copy(
                                total = 10,
                                edges = listOf(
                                        defaultData<AndroidUserRewardsInformationQuery.Edge>()
                                )
                        )
                )
        val userRewardsInformationData =
                defaultData<AndroidUserRewardsInformationQuery.Data>().copy(
                        loyaltyInformation = loyaltyInformation
                )
        val gqlResponse = defaultData<GQLResponse<AndroidUserRewardsInformationQuery.Data>>().copy(
                response = userRewardsInformationData
        )
        return gqlResponse
    }
}
