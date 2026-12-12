package com.marriott.mrt.v10.core.repositories.upsell

import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UpsellGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class RoomUpgradeBuilderTest : MarriottBaseBuilderTest<RoomUpgradeBuilder>() {

    private val upgradeService = mockk<UpsellGQLService>()
    private val featureFlagRepository = mockk<FeatureFlagRepository>()
    private val defaultConfirmationNumber = "10101"

    override fun builderProvider(): RoomUpgradeBuilder = RoomUpgradeBuilder(upgradeService, featureFlagRepository)

    @Test
    fun `assert room upgrade error mapped correctly`() {
        val dacMediaFlag = false
        coEvery {
            upgradeService.getRoomUpgrade(
                    defaultConfirmationNumber,
                    true,
                    useDacMedia = dacMediaFlag
            )
        } returns Either.Failure(
                GQLError(
                        errors = listOf(newApolloError(message = "stubbed room upgrade error")),
                        operationName = "Booking Service"
                )
        )

        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_PROPERTY_MEDIA_DAC) } returns dacMediaFlag

        // TODO APP-20214 include failed API call scenario
        setupBuilder()

        runTest {
            val result = builder.build(defaultConfirmationNumber, true)
            result.verifyError(message = "stubbed room upgrade error")
        }

    }

    /**
     * TODO: APP-22559 - add unit testing for Room Upgrade
    @Test
    fun `assert room upgrade data mapped correctly`() {
    coEvery {
    bookingService.getRoomUpgrade(
    defaultConfirmationNumber,
    true,
    )
    } returns Either.Success(buildGQLRoomUpgradeData())

    setupBuilder()

    runTest {
    val result = builder.build(defaultConfirmationNumber, true)

    result.verifySuccess {
    this.also {
    it[0].imageURL isEqualTo "imageFile"
    it[0].description isEqualTo "Larger Guest room, 1 King, City view"
    it[0].rate.originValue isEqualTo 200.00
    it[0].rate.originCurrency isEqualTo "USD"
    it[0].originalRate.originValue isEqualTo 120.00
    it[0].roomType isEqualTo "king"
    it[0].productId isEqualTo "Tll8iNw5cXf2qRs"
    it[0].propertyCode isEqualTo "propertyId"
    it[0].propertyName isEqualTo "property name"
    }
    }
    }
    }

    @Test
    fun `assert zero rate data is not returned`() {
    coEvery {
    bookingService.getRoomUpgrade(
    defaultConfirmationNumber,
    true,
    )
    } returns Either.Success(buildZeroRateGQLRoomUpgradeData())

    setupBuilder()

    runTest {
    val result = builder.build(defaultConfirmationNumber, true)

    result.verifySuccess {
    this.size isEqualTo 1
    this.first().rate.originValue isEqualTo 160.00
    }
    }
    }

    @Test
    fun `assert missing productId is not returned`() {
    coEvery {
    bookingService.getRoomUpgrade(
    defaultConfirmationNumber,
    true,
    )
    } returns Either.Success(buildMissingProductIdGQLRoomUpgradeData())

    setupBuilder()

    runTest {
    val result = builder.build(defaultConfirmationNumber, true)

    result.verifySuccess {
    this.isEmpty()
    }
    }
    }

    private fun buildZeroRateGQLRoomUpgradeData(): GQLResponse<AndroidGetRoomUpgradeQuery.Data> {
    val responseData = AndroidGetRoomUpgradeQuery.Data(
    AndroidGetRoomUpgradeQuery.Order(
    listOf(buildZeroRateItem())
    )
    )
    return GQLResponse(response = responseData, operationName = "Booking Service")
    }

    private fun buildGQLRoomUpgradeData(): GQLResponse<AndroidGetRoomUpgradeQuery.Data> {
    val responseData = AndroidGetRoomUpgradeQuery.Data(
    AndroidGetRoomUpgradeQuery.Order(
    listOf(buildItem())
    )
    )
    return GQLResponse(response = responseData, operationName = "Booking Service")
    }

    private fun buildZeroRateItem(): AndroidGetRoomUpgradeQuery.Item {
    val edges = AndroidGetRoomUpgradeQuery.UpsellConnection(
    listOf(
    buildGQLRoomUpgradeEdge(),
    buildGQLRoomUpgradeEdge()
    )
    )

    return AndroidGetRoomUpgradeQuery.Item(
    property = buildProperty(),
    upsellConnection = edges,
    product = AndroidGetRoomUpgradeQuery.Product(
    __typename = String(),
    AndroidGetRoomUpgradeQuery.OnHotelRoom(
    rates = AndroidGetRoomUpgradeQuery.Rates1(
    rateAmountsByMode = AndroidGetRoomUpgradeQuery.RateAmountsByMode2(
    firstNightPerUnit = AndroidGetRoomUpgradeQuery.FirstNightPerUnit1(
    buildAmount5(12000)
    )
    )
    ),
    basicInformation = null, // TODO: APP-22559 - return something here?
    availableAddOns = null, // TODO: APP-22559 - return something here?
    )
    ),
    addOns = null // TODO: APP-22559 - return something here?
    )

    }

    private fun buildItem(): AndroidGetRoomUpgradeQuery.Item {
    val edges = AndroidGetRoomUpgradeQuery.UpsellConnection(
    listOf(
    buildGQLRoomUpgradeEdge(),
    buildGQLRoomUpgradeEdge()
    )
    )

    return AndroidGetRoomUpgradeQuery.Item(
    property = buildProperty(),
    upsellConnection = edges,
    product = AndroidGetRoomUpgradeQuery.Product(
    __typename = String(),
    AndroidGetRoomUpgradeQuery.OnHotelRoom(
    rates = AndroidGetRoomUpgradeQuery.Rates1(
    rateAmountsByMode = AndroidGetRoomUpgradeQuery.RateAmountsByMode2(
    firstNightPerUnit = AndroidGetRoomUpgradeQuery.FirstNightPerUnit1(
    buildAmount5(12000)
    )
    ),
    ),
    basicInformation = null, // TODO: APP-22559 - return something here?
    availableAddOns = null // TODO: APP-22559 - return something here?
    )
    ),
    addOns = null, // TODO: APP-22559 - return something here?
    )

    }

    private fun buildMissingProductIdGQLRoomUpgradeData(): GQLResponse<AndroidGetRoomUpgradeQuery.Data> {
    val responseData = AndroidGetRoomUpgradeQuery.Data(
    AndroidGetRoomUpgradeQuery.Order(
    listOf(buildMissingProductIdItem())
    )
    )
    return GQLResponse(response = responseData, operationName = "Booking Service")
    }

    private fun buildGQLRoomUpgradeEdge(
    amount: Int = 12000,
    productId: String = RandomStringUtils.randomAlphanumeric(15),
    rateName: String = RandomStringUtils.randomAlphabetic(3).uppercase()
    ) = AndroidGetRoomUpgradeQuery.Edge(
    AndroidGetRoomUpgradeQuery.Node(
    roomType = buildRoomType(),
    basicInformation = buildBasicInformation(),
    productId = productId,
    rates = AndroidGetRoomUpgradeQuery.Rates(
    rateAmountsByMode = AndroidGetRoomUpgradeQuery.RateAmountsByMode(
    firstNightPerUnit = AndroidGetRoomUpgradeQuery.FirstNightPerUnit(
    buildAmount(amount)
    ),
    averageNightlyRatePerUnit = null // TODO: APP-22559 - return something here?
    ),
    rateName = rateName
    ),
    totalPricing = null // TODO: APP-22559 - return something here?
    )
    )

    private fun buildMissingProductIdItem(): AndroidGetRoomUpgradeQuery.Item {
    val edges = AndroidGetRoomUpgradeQuery.UpsellConnection(
    listOf(
    AndroidGetRoomUpgradeQuery.Edge(
    AndroidGetRoomUpgradeQuery.Node(
    roomType = buildRoomType(),
    basicInformation = buildBasicInformation(),
    productId = null,
    rates = AndroidGetRoomUpgradeQuery.Rates(
    rateAmountsByMode = AndroidGetRoomUpgradeQuery.RateAmountsByMode(
    firstNightPerUnit = AndroidGetRoomUpgradeQuery.FirstNightPerUnit(
    buildAmount()
    ),
    averageNightlyRatePerUnit = null
    ),
    rateName = "mssng"
    ),
    totalPricing = null, // TODO: APP-22559 - return something here?
    )
    )
    )
    )

    return AndroidGetRoomUpgradeQuery.Item(
    property = buildProperty(),
    upsellConnection = edges,
    product = AndroidGetRoomUpgradeQuery.Product(
    __typename = String(),
    AndroidGetRoomUpgradeQuery.OnHotelRoom(
    rates = AndroidGetRoomUpgradeQuery.Rates1(
    rateAmountsByMode = AndroidGetRoomUpgradeQuery.RateAmountsByMode2(
    firstNightPerUnit = AndroidGetRoomUpgradeQuery.FirstNightPerUnit1(
    buildAmount5(12000)
    )
    )
    ),
    basicInformation = null, // TODO: APP-22559 - return something here?
    availableAddOns = null, // TODO: APP-22559 - return something here?
    )
    ),
    addOns = null, // TODO: APP-22559 - return something here?
    )
    }

    private fun buildAmount(value: Int = 0): AndroidGetRoomUpgradeQuery.Amount {
    val currency = CurrencyFields(
    currency = "USD",
    value = value,
    valueDecimalPoint = 2
    )

    val amountFields = AmountFields(
    origin = AmountFields.Origin(
    __typename = String(),
    currencyFields = currency
    ),
    locale = AmountFields.Locale(
    __typename = String(),
    currencyFields = currency
    )
    )

    return AndroidGetRoomUpgradeQuery.Amount(
    __typename = String(),
    amountFields = amountFields
    )
    }

    private fun buildAmount5(value: Int = 0): AndroidGetRoomUpgradeQuery.Amount5 {
    val currency = CurrencyFields(
    currency = "USD",
    value = value,
    valueDecimalPoint = 2
    )

    val amountFields = AmountFields(
    origin = AmountFields.Origin(
    __typename = String(),
    currencyFields = currency
    ),
    locale = AmountFields.Locale(
    __typename = String(),
    currencyFields = currency
    )
    )

    return AndroidGetRoomUpgradeQuery.Amount5(
    __typename = String(),
    amountFields = amountFields
    )
    }

    private fun buildRoomType(): AndroidGetRoomUpgradeQuery.RoomType {
    val metadata = AndroidGetRoomUpgradeQuery.Metadatum(
    imageFile = "imageFile"
    )

    val photoTour = AndroidGetRoomUpgradeQuery.PhotoTour(
    metadata = listOf(metadata)
    )

    return AndroidGetRoomUpgradeQuery.RoomType(
    photoTour = photoTour
    )
    }

    private fun buildBasicInformation(): AndroidGetRoomUpgradeQuery.BasicInformation1 {
    return AndroidGetRoomUpgradeQuery.BasicInformation1(
    type = AndroidGetRoomUpgradeQuery.Type(
    id = "king"
    ),
    description = "Larger Guest room, 1 King, City view",
    name = "city_view",
    representativeRoom = null, // TODO: APP-22559 - not sure what this value represents or how we'd want to test this
    membersOnly = false,
    freeCancellationUntil = "2025-02-26T00:00:00Z",
    oldRates = true // true or null = non-ERS
    )
    }

    private fun buildProperty(): AndroidGetRoomUpgradeQuery.Property {
    return AndroidGetRoomUpgradeQuery.Property(
    __typename = String(),
    AndroidGetRoomUpgradeQuery.OnHotel(
    id = "propertyId",
    basicInformation = AndroidGetRoomUpgradeQuery.BasicInformation(
    __typename = String(),
    AndroidGetRoomUpgradeQuery.OnHotelBasicInformation(
    name = "property name"
    )
    )
    )
    )
    }
     */

}
