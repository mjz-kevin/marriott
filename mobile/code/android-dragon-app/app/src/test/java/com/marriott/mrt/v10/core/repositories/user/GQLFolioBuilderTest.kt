package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFolioQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFoliosQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FolioAccommodations
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FolioBasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FolioSplit
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FolioSplitItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.MonetaryAmountValues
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

class GQLFolioBuilderTest : MarriottBaseBuilderTest<GQLFolioBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)
    override fun builderProvider(): GQLFolioBuilder =
            GQLFolioBuilder(userGQLService)

    @Test
    fun `given fetchFolio request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkFetchFolioSuccessGQLData()
        setupBuilder()

        coEvery { userGQLService.fetchFolio(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val buildFolioResponse = builder.buildFolio(
                    rewardsNumber = "12345123",
                    startDate = "startDate",
                    endDate = "endDate",
                    propertyId = "propertyId"
            )
            //then
            buildFolioResponse.verifySuccess()
        }
    }

    @Test
    fun `given buildFolio is called when initiate fetchFolio api call then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.fetchFolio(any()) } returns Either.Failure(
                reason = GQLError(operationName = "FetchFolio")
        )
        //when
        runTest {
            val enrollCustomerResponse = builder.buildFolio(
                    rewardsNumber = "12345123",
                    startDate = "startDate",
                    endDate = "endDate",
                    propertyId = "propertyId"
            )
            //then
            enrollCustomerResponse.verifyError()
        }
    }

    @Test
    fun `given fetchFolios request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkFetchFoliosSuccessGQLData()
        setupBuilder()

        coEvery { userGQLService.fetchFolios(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val buildFolioResponse = builder.buildFolios(
                    rewardsNumber = "12345123",
                    startDate = "startDate",
                    endDate = "endDate",
                    propertyId = "propertyId"
            )
            //then
            buildFolioResponse.verifySuccess()
        }
    }

    @Test
    fun `given buildFolios is called when initiate fetchFolios api call then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.fetchFolios(any()) } returns Either.Failure(
                reason = GQLError(operationName = "FetchFolio")
        )
        //when
        runTest {
            val enrollCustomerResponse = builder.buildFolios(
                    rewardsNumber = "12345123",
                    startDate = "startDate",
                    endDate = "endDate",
                    propertyId = "propertyId"
            )
            //then
            enrollCustomerResponse.verifyError()
        }
    }

    private fun mockkFetchFolioSuccessGQLData(): GQLResponse<AndroidFolioQuery.Data> {
        val monetaryAmountValues = getMonetaryAmountValues()
        val folioSplitItem = getFolioSplitItem(monetaryAmountValues)
        val folioSplit = getFolioSplit(monetaryAmountValues, folioSplitItem)
        val folioAccommodations = getFolioAccommodations(monetaryAmountValues)
        val folioBasicInformation = getFolioBasicInformation()
        val folio =
                getFolio(
                        folioBasicInformation,
                        folioAccommodations,
                        monetaryAmountValues,
                        folioSplit
                )
        val mutationData = AndroidFolioQuery.Data(
                folio = folio
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidFolioQuery.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun mockkFetchFoliosSuccessGQLData(): GQLResponse<AndroidFoliosQuery.Data> {
        val monetaryAmountValues = getMonetaryAmountValues()
        val folioSplitItem = getFolioSplitItem(monetaryAmountValues)
        val folioSplit = getFolioSplit(monetaryAmountValues, folioSplitItem)
        val folioAccommodations = getFolioAccommodations(monetaryAmountValues)
        val folioBasicInformation = getFolioBasicInformation()
        val folios =
                getFolios(
                        folioBasicInformation,
                        folioAccommodations,
                        monetaryAmountValues,
                        folioSplit
                )
        val mutationData = AndroidFoliosQuery.Data(
                folios = folios
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidFoliosQuery.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun getFolios(
            folioBasicInformation: FolioBasicInformation,
            folioAccommodations: FolioAccommodations,
            monetaryAmountValues: MonetaryAmountValues,
            folioSplit: FolioSplit
    ) = defaultData<AndroidFoliosQuery.Folios>()
            .copy(
                    __typename = "FetchFoliosStatus",
                    onFolioConnection = defaultData<AndroidFoliosQuery.OnFolioConnection>().copy(
                            total = 5,
                            edges = listOf(
                                    defaultData<AndroidFoliosQuery.Edge>().copy(
                                            id = "id",
                                            basicInformation = listOf(
                                                    defaultData<AndroidFoliosQuery.BasicInformation>().copy(
                                                            __typename = "BasicInfo",
                                                            folioBasicInformation = folioBasicInformation
                                                    )
                                            ),
                                            accomodations = listOf(
                                                    defaultData<AndroidFoliosQuery.Accomodation>().copy(
                                                            __typename = "Accommodation",
                                                            folioAccommodations = folioAccommodations
                                                    )
                                            ),
                                            total = defaultData<AndroidFoliosQuery.Total>().copy(
                                                    __typename = "Total",
                                                    monetaryAmountValues = monetaryAmountValues
                                            ),
                                            splits = listOf(
                                                    defaultData<AndroidFoliosQuery.Split>().copy(
                                                            __typename = "Split",
                                                            folioSplit = folioSplit
                                                    )
                                            )
                                    )
                            )
                    )
            )

    private fun getMonetaryAmountValues() = defaultData<MonetaryAmountValues>().copy(
            locale = defaultData<MonetaryAmountValues.Locale>().copy(
                    currency = "currency",
                    value = 5,
                    valueDecimalPoint = 1
            ),
            origin = defaultData<MonetaryAmountValues.Origin>().copy(
                    currency = "currency",
                    value = 5,
                    valueDecimalPoint = 1
            )
    )

    private fun getFolio(
            folioBasicInformation: FolioBasicInformation,
            folioAccommodations: FolioAccommodations,
            monetaryAmountValues: MonetaryAmountValues,
            folioSplit: FolioSplit
    ) = defaultData<AndroidFolioQuery.Folio>()
            .copy(
                    id = "id",
                    basicInformation = listOf(
                            defaultData<AndroidFolioQuery.BasicInformation>().copy(
                                    __typename = "BasicInfo",
                                    folioBasicInformation = folioBasicInformation
                            )
                    ),
                    accomodations = listOf(
                            defaultData<AndroidFolioQuery.Accomodation>().copy(
                                    __typename = "Accommodation",
                                    folioAccommodations = folioAccommodations
                            )
                    ),
                    total = defaultData<AndroidFolioQuery.Total>().copy(
                            __typename = "Total",
                            monetaryAmountValues = monetaryAmountValues
                    ),
                    splits = listOf(
                            defaultData<AndroidFolioQuery.Split>().copy(
                                    __typename = "Split",
                                    folioSplit = folioSplit
                            )
                    ),
            )

    private fun getFolioBasicInformation() = defaultData<FolioBasicInformation>().copy(
            confirmationNumber = "12345",
            groupNumber = "123",
            startDate = "startDate",
            endDate = "endDate",
            creationDate = "creationDate"
    )

    private fun getFolioAccommodations(
            monetaryAmountValues: MonetaryAmountValues
    ) = defaultData<FolioAccommodations>().copy(
            startDate = "startDate",
            endDate = "endDate",
            roomNumber = "roomNumber",
            amount = defaultData<FolioAccommodations.Amount>().copy(
                    __typename = "Amount",
                    monetaryAmountValues = monetaryAmountValues
            )
    )

    private fun getFolioSplit(
            monetaryAmountValues: MonetaryAmountValues,
            folioSplitItem: FolioSplitItem
    ) = defaultData<FolioSplit>().copy(
            amount = defaultData<FolioSplit.Amount>().copy(
                    __typename = "Amount",
                    monetaryAmountValues = monetaryAmountValues
            ),
            charges = defaultData<FolioSplit.Charges>().copy(
                    __typename = "Charges",
                    monetaryAmountValues = monetaryAmountValues
            ),
            credits = defaultData<FolioSplit.Credits>().copy(
                    __typename = "Credits",
                    monetaryAmountValues = monetaryAmountValues
            ),
            items = listOf(
                    defaultData<FolioSplit.Item>().copy(
                            __typename = "Item",
                            folioSplitItem = folioSplitItem
                    )
            )
    )

    private fun getFolioSplitItem(
            monetaryAmountValues: MonetaryAmountValues
    ) = defaultData<FolioSplitItem>().copy(
            transactionDate = "transactionDate",
            type = "type",
            description = "description",
            reference = "reference",
            amount = defaultData<FolioSplitItem.Amount>().copy(
                    __typename = "Amount",
                    monetaryAmountValues = monetaryAmountValues
            )
    )
}
