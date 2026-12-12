package com.marriott.mrt.v10.core.repositories.folio

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFolioQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFoliosQuery
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.repositories.user.GQLFolioBuilder
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLFolioBuilderTest : MarriottBaseBuilderTest<GQLFolioBuilder>() {

    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider() = GQLFolioBuilder(
            userGQLService = userGQLService
    )

    @Test
    fun `when get folio with null folio id then API succeeds expect non-null response`() {
        val data = defaultData<AndroidFolioQuery.Folio>().copy(
                id = null,
                basicInformation = emptyList(),
                accomodations = emptyList(),
                splits = emptyList()
        )
        coEvery {
            userGQLService.fetchFolio(folioInput = any())
        } returns EitherUtils.buildGQLSuccessEither(AndroidFolioQuery.Data(data))

        setupBuilder()

        runTest {
            val result = builder.buildFolio(
                    rewardsNumber = "",
                    startDate = "",
                    endDate = "",
                    propertyId = ""
            )
            result.verifySuccess {
                this.size isEqualTo 1
                this.isNotNull()
                this.first().run {
                    this.id isEqualTo "0"
                    this.rewardsNumber isEqualTo ""
                    this.startDate.isNull()
                    this.endDate.isNull()
                    this.tripsItemBasicInformation.size isEqualTo 0

                    this.accommodations.isNotNull()
                    this.accommodations?.size isEqualTo 0

                    this.splits.isNotNull()
                    this.splits?.size isEqualTo 0
                }
            }
        }
    }

    @Test
    fun `when get folio with blank data then API succeeds expect non-null response`() {
        val data = defaultData<AndroidFolioQuery.Folio>().copy(
                id = "",
                basicInformation = emptyList(),
                accomodations = emptyList(),
                splits = emptyList()
        )
        coEvery {
            userGQLService.fetchFolio(folioInput = any())
        } returns EitherUtils.buildGQLSuccessEither(AndroidFolioQuery.Data(data))

        setupBuilder()

        runTest {
            val result = builder.buildFolio(
                    rewardsNumber = "",
                    startDate = "",
                    endDate = "",
                    propertyId = ""
            )
            result.verifySuccess {
                this.size isEqualTo 1
                this.isNotNull()
                this.first().run {
                    this.id isEqualTo ""
                    this.rewardsNumber isEqualTo ""
                    this.startDate.isNull()
                    this.endDate.isNull()
                    this.tripsItemBasicInformation.size isEqualTo 0

                    this.accommodations.isNotNull()
                    this.accommodations?.size isEqualTo 0

                    this.splits.isNotNull()
                    this.splits?.size isEqualTo 0
                }
            }
        }
    }

    @Test
    fun `when get folio then API fails expect error`() {
        coEvery {
            userGQLService.fetchFolio(folioInput = any())
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()

        runTest {
            val result = builder.buildFolio(
                    rewardsNumber = "",
                    startDate = "",
                    endDate = "",
                    propertyId = ""
            )
            result.verifyError()
        }
    }

    @Test
    fun `when get folios with blank data then API succeeds expect non-null response`() {
        val edge = defaultData<AndroidFoliosQuery.Edge>()
        val data = defaultData<AndroidFoliosQuery.Folios>().copy(
                onFolioConnection = AndroidFoliosQuery.OnFolioConnection(
                        total = 1,
                        edges = listOf(edge)
                )
        )
        coEvery {
            userGQLService.fetchFolios(folioInput = any())
        } returns EitherUtils.buildGQLSuccessEither(AndroidFoliosQuery.Data(data))

        setupBuilder()

        runTest {
            val result = builder.buildFolios(
                    rewardsNumber = "",
                    startDate = "",
                    endDate = "",
                    propertyId = ""
            )
            result.verifySuccess {
                this.size isEqualTo 1
                this.isNotNull()
                this.first().run {
                    this.id isEqualTo ""
                    this.rewardsNumber isEqualTo ""
                    this.startDate.isNull()
                    this.endDate.isNull()
                    this.tripsItemBasicInformation.size isEqualTo 0

                    this.accommodations.isNotNull()
                    this.accommodations?.size isEqualTo 0

                    this.splits.isNotNull()
                    this.splits?.size isEqualTo 0
                }
            }
        }
    }

    @Test
    fun `when get folios then API fails expect error`() {
        coEvery {
            userGQLService.fetchFolios(folioInput = any())
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()

        runTest {
            val result = builder.buildFolios(
                    rewardsNumber = "",
                    startDate = "",
                    endDate = "",
                    propertyId = ""
            )
            result.verifyError()
        }
    }
}
