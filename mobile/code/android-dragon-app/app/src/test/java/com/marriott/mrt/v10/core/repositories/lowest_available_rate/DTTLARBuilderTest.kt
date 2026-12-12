package com.marriott.mrt.v10.core.repositories.lowest_available_rate

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByGeolocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByLocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByPropertyIdsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.SearchLowestAvailableRate
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.SearchLowestAvailableRateConnection
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.SearchLowestAvailableRatesRateAmountCash
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.BazaarVoiceService
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARRateModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.toLARPropertyModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mandatory_fees.MandatoryFeesRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DTTLARBuilderTest : MarriottBaseBuilderTest<DTTLARBuilder>() {

    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    private val searchGQLService: SearchGQLService = mockk(relaxed = true)
    private val bvService: BazaarVoiceService = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val mandatoryFeesRepository: MandatoryFeesRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val contentResolver = mockk<MRTContentResolver>()
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)

    override fun builderProvider(): DTTLARBuilder {
        every { userRepository.rewards } returns userRewardsModelState
        every { userRewardsModelState.observeUser() } returns flowOf(
            LoadingState.Success(defaultData<UserRewardsModel>())
        )
        mockkObject(MGPSearchUtils)
        coEvery {
            MGPSearchUtils.getRecommendedSortGroup(any<FeatureFlagRepository>())
        } returns MGPSearchUtils.RecommendedSortGroup.CONTROL
        return DTTLARBuilder(
            authManager = authManager,
            preLoadPropertyInfoDao = preLoadPropertyInfoDao,
            propertyInfoDao = propertyInfoDao,
            searchGQLService = searchGQLService,
            bvService = bvService,
            propertyRepository = propertyRepository,
            featureFlagRepository = featureFlagRepository,
            mandatoryFeesRepository = mandatoryFeesRepository,
            configRepository = configRepository,
            dateResolver = dateResolver,
            exchangeRateRepository = exchangeRateRepository,
            bookingRepository = bookingRepository,
            contentResolver = contentResolver,
            userRepository = userRepository
        )
    }

    @Test
    fun `Given a valid geolocation response, when a search is executed, then it returns the expected LAR items`() {
        val mockGeolocationGqlResponse = createGeolocationGqlResponse()
        val searchModel = createGeolocationSearchModel()
        val mockPropertyInfoModel = FakeModels.propertyInfoModel("ALBBR")
        val expectedLarItems: List<LARItem> = listOf(
            LARItem(
                distance = null,
                property = mockPropertyInfoModel.toLARPropertyModel(),
                rates = createExpectedRateModel()
            )
        )

        coEvery {
            searchGQLService.searchLowestAvailableRatesByGeolocationDTT(any(), any())
        } returns Either.Success(mockGeolocationGqlResponse)

        every {
            configRepository.config()
        } returns flowOf(FakeModels.configModel())

        coEvery {
            propertyInfoDao.getPropertyInfoList(any())
        } returns listOf(mockPropertyInfoModel)

        setupBuilder()
        runTest {
            val larItems = builder.findLowestRatesByGeolocation(searchModel) as? Either.Success
            larItems?.value isEqualTo expectedLarItems
        }
    }

    @Test
    fun `Given an invalid geolocation response, when a geolocation search is executed, then it throws an error`() {
        val searchModel = createGeolocationSearchModel()

        every {
            configRepository.config()
        } returns flowOf(FakeModels.configModel())

        coEvery {
            searchGQLService.searchLowestAvailableRatesByGeolocationDTT(any(), any())
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()
        runTest {
            val result = builder.findLowestRatesByGeolocation(searchModel)
            result.verifyError()
        }
    }

    @Test
    fun `Given an error geolocation search response, when fallback is enabled, then it still returns LAR Items`() {
        val mockGeolocationGqlResponse = createGeolocationGqlResponse()
        val searchModel = createGeolocationSearchModel()
        val mockPropertyInfoModel = FakeModels.propertyInfoModel("ALBBR")
        val expectedLarItems: List<LARItem> = listOf(
            LARItem(
                distance = null,
                property = mockPropertyInfoModel.toLARPropertyModel(),
                rates = createExpectedRateModel()
            )
        )

        // Given the force failure and fallback feature flags are on
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.FORCE_SEARCH_RESULTS_FAILURE_FEATURE)
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.SEARCH_RESULTS_FALLBACK_FEATURE)
        } returns true

        // Then search should still succeed due to the fallback being triggered
        coEvery {
            searchGQLService.searchLowestAvailableRatesByGeolocationDTT(any(), any())
        } returns Either.Success(mockGeolocationGqlResponse)

        every {
            configRepository.config()
        } returns flowOf(FakeModels.configModel())

        coEvery {
            propertyInfoDao.getPropertyInfoList(any())
        } returns listOf(mockPropertyInfoModel)

        setupBuilder()
        runTest {
            val larItems = builder.findLowestRatesByGeolocation(searchModel) as? Either.Success
            larItems?.value isEqualTo expectedLarItems
        }
    }

    @Test
    fun `Given a valid byLocation response, when a search is executed, then it returns the expected LAR items`() {
        val mockByLocationGqlResponse = createByLocationGqlResponse()
        val searchModel = createByLocationSearchModel()
        val mockPropertyInfoModel = FakeModels.propertyInfoModel("AUSMD")
        val expectedLarItems: List<LARItem> = listOf(
            LARItem(
                distance = null,
                property = mockPropertyInfoModel.toLARPropertyModel(),
                rates = createExpectedRateModel()
            )
        )

        coEvery {
            searchGQLService.searchLowestAvailableRatesByLocationDTT(any(), any())
        } returns Either.Success(mockByLocationGqlResponse)

        every {
            configRepository.config()
        } returns flowOf(FakeModels.configModel())

        coEvery {
            propertyInfoDao.getPropertyInfoList(any())
        } returns listOf(mockPropertyInfoModel)

        setupBuilder()
        runTest {
            val larItems = builder.findLowestRatesByLocation(searchModel) as? Either.Success
            larItems?.value isEqualTo expectedLarItems
        }
    }

    @Test
    fun `Given an invalid byLocation response, when a byLocation search is executed, then it throws an error`() {
        val searchModel = createGeolocationSearchModel()

        every {
            configRepository.config()
        } returns flowOf(FakeModels.configModel())

        coEvery {
            searchGQLService.searchLowestAvailableRatesByLocationDTT(any(), any())
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()
        runTest {
            val result = builder.findLowestRatesByLocation(searchModel)
            result.verifyError()
        }
    }

    @Test
    fun `Given a valid byPropertyIds response, when a search is executed, then it returns the expected LAR items`() {
        val mockByPropertyIdsGqlResponse = createByPropertyIdsGqlResponse()
        val searchModel = createByPropertyIdsSearchModel()
        val mockPropertyInfoModel = FakeModels.propertyInfoModel("SANSI")
        val expectedLarItems: List<LARItem> = listOf(
            LARItem(
                distance = null,
                property = mockPropertyInfoModel.toLARPropertyModel(),
                rates = createExpectedRateModel()
            )
        )

        coEvery {
            searchGQLService.searchLowestAvailableRatesByPropertyIdsDTT(any(), any())
        } returns Either.Success(mockByPropertyIdsGqlResponse)

        every {
            configRepository.config()
        } returns flowOf(FakeModels.configModel())

        coEvery {
            propertyInfoDao.getPropertyInfoList(any())
        } returns listOf(mockPropertyInfoModel)

        setupBuilder()
        runTest {
            val larItems = builder.findLowestRatesByPropertyIds(searchModel) as? Either.Success
            larItems?.value isEqualTo expectedLarItems
        }
    }

    @Test
    fun `Given an invalid byPropertyIds response, when a byPropertyIds search is executed, then it throws an error`() {
        val searchModel = createGeolocationSearchModel()

        every {
            configRepository.config()
        } returns flowOf(FakeModels.configModel())

        coEvery {
            searchGQLService.searchLowestAvailableRatesByPropertyIdsDTT(any(), any())
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()
        runTest {
            val result = builder.findLowestRatesByPropertyIds(searchModel)
            result.verifyError()
        }
    }

    private fun createGeolocationSearchModel(): SearchModel {
        val location = LocationModel(
            latitude = 0.0,
            longitude = 0.0,
            locationName = "Miami",
            locationPrimaryKey = "MIA"
        )
        return SearchModel(
            area = AreaModel(location = location),
            startDate = 10,
            endDate = 10,
            includeTaxesAndFees = false,
            flexibleDate = false,
            currencyCode = CurrencyType.USD
        )
    }

    private fun createByLocationSearchModel(): SearchModel {
        return SearchModel(
            area = AreaModel(
                property = SelectedPropertyModel(
                    "AUSMD",
                    "The Westin Austin Downtown"
                )
            ),
            startDate = 10,
            endDate = 10,
            includeTaxesAndFees = true,
            flexibleDate = false,
            currencyCode = CurrencyType.USD
        )
    }

    private fun createByPropertyIdsSearchModel(): SearchModel {
        return SearchModel(
            area = AreaModel(
                property = SelectedPropertyModel(
                    "SANSI",
                    "Sheraton San Diego Hotel & Marina"
                )
            ),
            startDate = 10,
            endDate = 10,
            includeTaxesAndFees = true,
            flexibleDate = false,
            currencyCode = CurrencyType.USD
        )
    }

    private fun createRateModes(): SearchLowestAvailableRate.RateModes {
        val lowestAverageRate = SearchLowestAvailableRate.LowestAverageRate(
            __typename = "LowestAverageRate",
            searchLowestAvailableRatesRateAmountCash = createSearchLowestAvailableRatesRateAmountCash()
        )
        val rateModesCash = SearchLowestAvailableRate.OnSearchLowestAvailableRatesRateModesCash(
            lowestAverageRate = lowestAverageRate
        )
        return SearchLowestAvailableRate.RateModes(
            __typename = "RateModes",
            onSearchLowestAvailableRatesRateModesCash = rateModesCash,
            onSearchLowestAvailableRatesRateModesPoints = null
        )
    }

    private fun createSearchLowestAvailableRatesRateAmountCash() =
        SearchLowestAvailableRatesRateAmountCash(
            amount = SearchLowestAvailableRatesRateAmountCash.Amount(
                __typename = "Amount",
                androidDttMonetaryAmount = AndroidDttMonetaryAmount(
                    amount = 20000,
                    decimalPoint = 2,
                    currency = "USD"
                )
            ),
            fees = SearchLowestAvailableRatesRateAmountCash.Fees(
                __typename = "Amount",
                androidDttMonetaryAmount = AndroidDttMonetaryAmount(
                    amount = 0,
                    decimalPoint = 2,
                    currency = "USD"
                )
            ),
            taxes = SearchLowestAvailableRatesRateAmountCash.Taxes(
                __typename = "Amount",
                androidDttMonetaryAmount = AndroidDttMonetaryAmount(
                    amount = 0,
                    decimalPoint = 2,
                    currency = "USD"
                )
            ),
            totalAmount = SearchLowestAvailableRatesRateAmountCash.TotalAmount(
                __typename = "Amount",
                androidDttMonetaryAmount = AndroidDttMonetaryAmount(
                    amount = 20000,
                    decimalPoint = 2,
                    currency = "USD"
                )
            ),
            amountPlusMandatoryFees = SearchLowestAvailableRatesRateAmountCash.AmountPlusMandatoryFees(
                __typename = "Amount",
                androidDttMonetaryAmount = AndroidDttMonetaryAmount(
                    amount = 22000,
                    decimalPoint = 2,
                    currency = "USD"
                )
            ),
            mandatoryFees = SearchLowestAvailableRatesRateAmountCash.MandatoryFees(
                __typename = "Amount",
                androidDttMonetaryAmount = AndroidDttMonetaryAmount(
                    amount = 2000,
                    decimalPoint = 2,
                    currency = "USD"
                )
            )
        )

    private fun createExpectedRateModel(): LARRateModel {
        val expectedFullPriceRate = RatePrice(
            originCurrency = "USD",
            localCurrency = "USD",
            originValue = 200.0,
            localValue = 200.0,
            code = "standard",
            description = "",
            value = "StandardRates"
        )
        val expectedLowestRate = RatePrice(
            originCurrency = "USD",
            localCurrency = "USD",
            originValue = 200.0,
            localValue = 200.0,
            code = "standard",
            description = "",
            value = "standard"
        )
        return LARRateModel(
            allAvailableFullPriceRates = listOf(expectedFullPriceRate),
            lowestRate = expectedLowestRate,
            lowestRateFullPrice = expectedLowestRate,
            points = null,
            lowestPointsRateCode = null,
            mandatoryFee = null,
            maxOccupancyMessage = null,
            isRatesUnavailable = true,
            isSpecialRate = false,
            hasNoRates = false
        )
    }

    private fun createSuccessResponseStatus(): AndroidDttResponseStatus {
        return AndroidDttResponseStatus(
            __typename = "ResponseStatus",
            code = "Success",
            httpStatus = 200,
            errors = emptyList(),
            warnings = emptyList()
        )
    }

    private fun createGeolocationGqlResponse(): GQLResponse<AndroidSearchLowestAvailableRateByGeolocationQuery.Data> {
        val status = AndroidSearchLowestAvailableRateByGeolocationQuery.Status(
            __typename = "Status",
            androidDttResponseStatus = createSuccessResponseStatus()
        )
        val rateCategory = SearchLowestAvailableRate.RateCategory(
            code = "standard",
            description = "",
            value = "standard"
        )
        val searchLowestAvailableRate = SearchLowestAvailableRate(
            startDate = 10,
            endDate = 10,
            lengthOfStay = 1,
            status = SearchLowestAvailableRate.Status(code = "200", description = ""),
            rateCategory = rateCategory,
            rateModes = createRateModes()
        )
        val rate = SearchLowestAvailableRateConnection.Rate(
            __typename = "Rate",
            searchLowestAvailableRate = searchLowestAvailableRate
        )
        val node = SearchLowestAvailableRateConnection.Node(
            property = SearchLowestAvailableRateConnection.Property(id = "ALBBR"),
            distance = null,
            rates = listOf(rate)
        )
        val searchLowestAvailableRateConnection = SearchLowestAvailableRateConnection(
            total = 1,
            edges = listOf(SearchLowestAvailableRateConnection.Edge(node = node))
        )
        val searchByGeolocation =
            AndroidSearchLowestAvailableRateByGeolocationQuery.SearchByGeolocation(
                __typename = "SearchByGeolocation",
                status = listOf(status),
                searchLowestAvailableRateConnection = searchLowestAvailableRateConnection
            )
        val lowestAvailableRates =
            AndroidSearchLowestAvailableRateByGeolocationQuery.LowestAvailableRates(
                searchByGeolocation = searchByGeolocation
            )
        val search = AndroidSearchLowestAvailableRateByGeolocationQuery.Search(
            lowestAvailableRates = lowestAvailableRates
        )
        val mockSearchResponse = GQLResponse(
            response = AndroidSearchLowestAvailableRateByGeolocationQuery.Data(search = search),
            operationName = "androidSearchLowestAvailableRateByGeolocation"
        )
        return mockSearchResponse
    }

    private fun createByLocationGqlResponse(): GQLResponse<AndroidSearchLowestAvailableRateByLocationQuery.Data> {
        val status = AndroidSearchLowestAvailableRateByLocationQuery.Status(
            __typename = "Status",
            androidDttResponseStatus = createSuccessResponseStatus()
        )
        val rateCategory = SearchLowestAvailableRate.RateCategory(
            code = "standard",
            description = "",
            value = "standard"
        )
        val searchLowestAvailableRate = SearchLowestAvailableRate(
            startDate = 3,
            endDate = 5,
            lengthOfStay = 2,
            status = SearchLowestAvailableRate.Status(code = "200", description = ""),
            rateCategory = rateCategory,
            rateModes = createRateModes()
        )
        val rate = SearchLowestAvailableRateConnection.Rate(
            __typename = "Rate",
            searchLowestAvailableRate = searchLowestAvailableRate
        )
        val node = SearchLowestAvailableRateConnection.Node(
            property = SearchLowestAvailableRateConnection.Property(id = "AUSMD"),
            distance = null,
            rates = listOf(rate)
        )
        val searchLowestAvailableRateConnection = SearchLowestAvailableRateConnection(
            total = 1,
            edges = listOf(SearchLowestAvailableRateConnection.Edge(node = node))
        )
        val searchByLocation =
            AndroidSearchLowestAvailableRateByLocationQuery.SearchByLocation(
                __typename = "SearchByLocation",
                status = listOf(status),
                searchLowestAvailableRateConnection = searchLowestAvailableRateConnection
            )
        val lowestAvailableRates =
            AndroidSearchLowestAvailableRateByLocationQuery.LowestAvailableRates(
                searchByLocation = searchByLocation
            )
        val search = AndroidSearchLowestAvailableRateByLocationQuery.Search(
            lowestAvailableRates = lowestAvailableRates
        )
        val mockSearchResponse = GQLResponse(
            response = AndroidSearchLowestAvailableRateByLocationQuery.Data(search = search),
            operationName = "androidSearchLowestAvailableRateByLocation"
        )
        return mockSearchResponse
    }

    private fun createByPropertyIdsGqlResponse(): GQLResponse<AndroidSearchLowestAvailableRateByPropertyIdsQuery.Data> {
        val status = AndroidSearchLowestAvailableRateByPropertyIdsQuery.Status(
            __typename = "Status",
            androidDttResponseStatus = createSuccessResponseStatus()
        )
        val rateCategory = SearchLowestAvailableRate.RateCategory(
            code = "standard",
            description = "",
            value = "standard"
        )
        val searchLowestAvailableRate = SearchLowestAvailableRate(
            startDate = 10,
            endDate = 10,
            lengthOfStay = 1,
            status = SearchLowestAvailableRate.Status(code = "200", description = ""),
            rateCategory = rateCategory,
            rateModes = createRateModes()
        )
        val rate = SearchLowestAvailableRateConnection.Rate(
            __typename = "Rate",
            searchLowestAvailableRate = searchLowestAvailableRate
        )
        val node = SearchLowestAvailableRateConnection.Node(
            property = SearchLowestAvailableRateConnection.Property(id = "SANSI"),
            distance = null,
            rates = listOf(rate)
        )
        val searchLowestAvailableRateConnection = SearchLowestAvailableRateConnection(
            total = 1,
            edges = listOf(SearchLowestAvailableRateConnection.Edge(node = node))
        )
        val searchByPropertyIds =
            AndroidSearchLowestAvailableRateByPropertyIdsQuery.SearchByPropertyIds(
                __typename = "SearchByPropertyIds",
                status = listOf(status),
                searchLowestAvailableRateConnection = searchLowestAvailableRateConnection
            )
        val lowestAvailableRates =
            AndroidSearchLowestAvailableRateByPropertyIdsQuery.LowestAvailableRates(
                searchByPropertyIds = searchByPropertyIds
            )
        val search = AndroidSearchLowestAvailableRateByPropertyIdsQuery.Search(
            lowestAvailableRates = lowestAvailableRates
        )
        val mockSearchResponse = GQLResponse(
            response = AndroidSearchLowestAvailableRateByPropertyIdsQuery.Data(search = search),
            operationName = "androidSearchLowestAvailableRateByPropertyIds"
        )
        return mockSearchResponse
    }
}
