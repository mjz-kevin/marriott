package com.marriott.mrt.v10.core.repositories.trips.trip_details_builder

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByConfirmationNumberInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripDetailsBuilder
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for TripDetailsBuilder covering Product and Rates tests
 * paymentMethods, currencyCode, fees, pointsGrandTotal, grandTotal, totalTaxes
 */
class TripDetailsBuilderProductAndRatesTest : MarriottBaseBuilderTest<TripDetailsBuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)
    private val mobileKeyRepo: MobileKeyRepository = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    private val nuaStatusDao: NUAStatusDao = mockk(relaxed = true)
    private val configDao: ConfigDao = mockk(relaxed = true)
    private val rewardsDao: RewardsDao = mockk(relaxed = true)
    private val tripDao: TripsDao = mockk(relaxed = true)
    private val propertyPoliciesDao: PropertyPoliciesDao = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val DEVICE_ID = "czlBiMGnTGqR-XmZwjN66f"
        private const val CUSTOMER_ID = "5234444"
        private const val DEFAULT_ANY = "default"
    }

    override fun builderProvider(): TripDetailsBuilder =
            TripDetailsBuilder(
                    tripsAPIService = tripsAPIService, mobileKeyRepo = mobileKeyRepo,
                    propertyInfoDao = propertyInfoDao, nuaStatusDao = nuaStatusDao,
                    configDao = configDao, rewardsDao = rewardsDao,
                    propertyPoliciesDao = propertyPoliciesDao, dateResolver = dateResolver,
                    contentResolver = contentResolver, tripDao = tripDao
            )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)
        setupBuilder()
    }

    //CurrencyCode
    @Test
    fun `when fetchTripDetails succeeds, assert the expected CurrencyCode is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                AndroidHotelOpsStay::class,
                defaultData<AndroidHotelOpsStay>().copy(
                        currencyOption = AndroidHotelOpsStay.CurrencyOption(
                                code = "US",
                                description = "USA"
                        )
                )
        )
        registerDefaultOrderInfo(
                defaultData<AndroidOrderInfo.Item>().copy(
                        id = CONFIRMATION_NUMBER,
                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                confirmationNumber = CONFIRMATION_NUMBER
                        )
                )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                this.currency.currencyCode isEqualTo "US"
            }
        }
    }

    //Payment Methods
    @Test
    fun `when fetchTripDetails succeeds, assert the expected payment methods with all fields is correctly set to TripDetailsModel`() {
        val creditCardsList = listOf(
                defaultData<AndroidOrderInfo.CreditCard>().copy(
                        number = "123456",
                        lastFourDigits = "3455",
                        expirationDate = AndroidOrderInfo.ExpirationDate(
                                month = 2,
                                year = 2025
                        ),
                        type = AndroidOrderInfo.Type1(
                                typeEnum = "A",
                                description = "American Express"
                        ),
                        cardHolderName = "testAccount"
                ),
        )
        registerDefaultOrderInfo(
                getOrderItemWithPaymentMethod(creditCardsList)
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                this.paymentMethods isNotEqualTo null
                this.paymentMethods.isNotEmpty() isEqualTo true
                with(this.paymentMethods.first()) {
                    id isEqualTo "card1"
                    creditCards isNotEqualTo null
                    creditCards.isNotEmpty() isEqualTo true
                    with(creditCards.first()) {
                        number isEqualTo "123456"
                        lastFourDigits isEqualTo "3455"
                        expirationMonth isEqualTo 2
                        expirationYear isEqualTo 2025
                        creditCardTypeCode isEqualTo "A"
                        creditCardTypeDescription isEqualTo "American Express"
                        cardHolderName isEqualTo "testAccount"
                    }
                }
            }
        }
    }

    //Payment Methods
    @Test
    fun `when buildList succeeds, assert the expected payment methods with all fields is correctly set to TripDetailsModel`() {
        val creditCardsList = listOf(
                defaultData<AndroidOrderInfo.CreditCard>().copy(
                        number = "123456",
                        lastFourDigits = "3455",
                        expirationDate = AndroidOrderInfo.ExpirationDate(
                                month = 2,
                                year = 2025
                        ),
                        type = AndroidOrderInfo.Type1(
                                typeEnum = "A",
                                description = "American Express"
                        ),
                        cardHolderName = "testAccount"
                ),
        )
        registerDefaultOrderInfo(
                getOrderItemWithPaymentMethod(creditCardsList)
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildListMethod()
            result.verifySuccess {
                val paymentMethods = this.first().paymentMethods
                paymentMethods isNotEqualTo null
                paymentMethods.isNotEmpty() isEqualTo true
                with(paymentMethods.first()) {
                    id isEqualTo "card1"
                    creditCards isNotEqualTo null
                    creditCards.isNotEmpty() isEqualTo true
                    with(creditCards.first()) {
                        number isEqualTo "123456"
                        lastFourDigits isEqualTo "3455"
                        expirationMonth isEqualTo 2
                        expirationYear isEqualTo 2025
                        creditCardTypeCode isEqualTo "A"
                        creditCardTypeDescription isEqualTo "American Express"
                        cardHolderName isEqualTo "testAccount"
                    }
                }
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and creditCards list is null, assert an empty list of creditCards is correctly set to TripDetailsModel`() {
        registerDefaultOrderInfo(
                getOrderItemWithPaymentMethod(null)
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                this.paymentMethods isNotEqualTo null
                this.paymentMethods.isNotEmpty() isEqualTo true
                with(this.paymentMethods.first()) {
                    creditCards isNotEqualTo null
                    creditCards.isEmpty() isEqualTo true
                }
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and creditCards list is empty, assert an empty list of creditCards is correctly set to TripDetailsModel`() {
        registerDefaultOrderInfo(
                getOrderItemWithPaymentMethod(emptyList())
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                this.paymentMethods isNotEqualTo null
                this.paymentMethods.isNotEmpty() isEqualTo true
                with(this.paymentMethods.first()) {
                    creditCards isNotEqualTo null
                    creditCards.isEmpty() isEqualTo true
                }
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and paymentMethods returned as null, assert empty payment methods is correctly set to TripDetailsModel`() {
        registerDefaultOrderInfo(
                defaultData<AndroidOrderInfo.Item>().copy(
                        id = CONFIRMATION_NUMBER,
                        paymentMethods = null,
                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                confirmationNumber = CONFIRMATION_NUMBER
                        )
                )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                this.paymentMethods isNotEqualTo null
                this.paymentMethods.isEmpty() isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and paymentMethods returned as empty, assert empty payment methods is correctly set to TripDetailsModel`() {
        registerDefaultOrderInfo(
                defaultData<AndroidOrderInfo.Item>().copy(
                        id = CONFIRMATION_NUMBER,
                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                confirmationNumber = CONFIRMATION_NUMBER
                        ),
                        paymentMethods = emptyList()
                )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                this.paymentMethods isNotEqualTo null
                this.paymentMethods.isEmpty() isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a SRB reservation, assert pointsGrandTotal, grandTotal and totalTaxes are correctly set to TripDetailsModel`() {
        val totalPricing =
                defaultData<AndroidOrderInfo.TotalPricing1>().copy(
                        grandTotal = AndroidOrderInfo.GrandTotal(
                                __typename = "MonetaryAmount",
                                AndroidDttMonetaryAmount(
                                        amount = "345000",
                                        decimalPoint = 2,
                                        currency = "US"
                                )
                        ),
                        taxes = AndroidOrderInfo.Taxes(
                                __typename = "MonetaryAmount",
                                AndroidDttMonetaryAmount(
                                        amount = "25000",
                                        decimalPoint = 2,
                                        currency = "US"
                                )
                        )
                )
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        redemptionDetail = AndroidOrderInfo.RedemptionDetail(
                                totalFreeNightsPoints = "2000",
                                totalPoints = "3000"
                        ),
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                        )
                                )
                        ),
                        totalPricing = totalPricing
                )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                pointsGrandTotal isNotEqualTo null
                pointsGrandTotal?.freeNights isEqualTo 2000
                pointsGrandTotal?.points isEqualTo 3000
                grandTotal isNotEqualTo null
                grandTotal?.originValue isEqualTo 3450.00
                grandTotal?.originCurrency isEqualTo "US"
                grandTotal?.localValue isEqualTo 3450.00
                totalTaxes isNotEqualTo null
                totalTaxes?.originValue isEqualTo 250.00
                totalTaxes?.originCurrency isEqualTo "US"
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a MRB reservation, assert pointsGrandTotal, grandTotal and totalTaxes are correctly set to TripDetailsModel`() {
        mockMultiRoomReservation()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                //Values should not differ from the previous test for SRB as grandTotal and other totals are taken at order level
                pointsGrandTotal isNotEqualTo null
                pointsGrandTotal?.freeNights isEqualTo 2000
                pointsGrandTotal?.points isEqualTo 3000
                grandTotal isNotEqualTo null
                grandTotal?.originValue isEqualTo 3450.00
                grandTotal?.originCurrency isEqualTo "US"
                grandTotal?.localValue isEqualTo 3450.00
                totalTaxes isNotEqualTo null
                totalTaxes?.originValue isEqualTo 250.00
                totalTaxes?.originCurrency isEqualTo "US"
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and grandTotal and taxes fields are empty values, assert pointsGrandTotal, grandTotal and totalTaxes are correctly set to TripDetailsModel`() {
        val totalPricing =
                defaultData<AndroidOrderInfo.TotalPricing1>().copy(
                        grandTotal = AndroidOrderInfo.GrandTotal(
                                __typename = "MonetaryAmount",
                                AndroidDttMonetaryAmount(
                                        amount = "",
                                        decimalPoint = 2,
                                        currency = ""
                                )
                        ),
                        taxes = AndroidOrderInfo.Taxes(
                                __typename = "MonetaryAmount",
                                AndroidDttMonetaryAmount(
                                        amount = "",
                                        decimalPoint = 2,
                                        currency = ""
                                )
                        )
                )
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        redemptionDetail = AndroidOrderInfo.RedemptionDetail(
                                totalFreeNightsPoints = "",
                                totalPoints = ""
                        ),
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                        )
                                )
                        ),
                        totalPricing = totalPricing
                )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                pointsGrandTotal isNotEqualTo null
                pointsGrandTotal?.freeNights isEqualTo null
                pointsGrandTotal?.points isEqualTo null
                grandTotal isNotEqualTo null
                grandTotal?.originValue isEqualTo -1.0
                grandTotal?.originCurrency isEqualTo ""
                grandTotal?.localValue isEqualTo -1.0
                totalTaxes isNotEqualTo null
                totalTaxes?.originValue isEqualTo -1.0
                totalTaxes?.originCurrency isEqualTo ""
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and amount returned is not a convertible values, assert pointsGrandTotal, grandTotal and totalTaxes are correctly set to TripDetailsModel`() {
        val totalPricing =
                defaultData<AndroidOrderInfo.TotalPricing1>().copy(
                        grandTotal = AndroidOrderInfo.GrandTotal(
                                __typename = "MonetaryAmount",
                                AndroidDttMonetaryAmount(
                                        amount = "abc",
                                        decimalPoint = 2,
                                        currency = ""
                                )
                        ),
                        taxes = AndroidOrderInfo.Taxes(
                                __typename = "MonetaryAmount",
                                AndroidDttMonetaryAmount(
                                        amount = "abc",
                                        decimalPoint = 2,
                                        currency = ""
                                )
                        )
                )
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                        )
                                )
                        ),
                        totalPricing = totalPricing
                )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                pointsGrandTotal isNotEqualTo null
                pointsGrandTotal?.freeNights isEqualTo null
                pointsGrandTotal?.points isEqualTo null
                grandTotal isNotEqualTo null
                grandTotal?.originValue isEqualTo -1.0
                grandTotal?.originCurrency isEqualTo ""
                grandTotal?.localValue isEqualTo -1.0
                totalTaxes isNotEqualTo null
                totalTaxes?.originValue isEqualTo -1.0
                totalTaxes?.originCurrency isEqualTo ""
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and totalPricing and redemptionDetail is null, assert grandTotal and totalTaxes are correctly set to null`() {
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        redemptionDetail = null,
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                        )
                                )
                        ),
                        totalPricing = null
                )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                pointsGrandTotal isEqualTo null
                grandTotal isEqualTo null
                totalTaxes isEqualTo null
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and taxes are null, assert totalTaxes are correctly set to null`() {
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                        )
                                )
                        ),
                        totalPricing = defaultData<AndroidOrderInfo.TotalPricing1>().copy(
                                taxes = null,
                        )
                )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                totalTaxes isEqualTo null
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a SRB reservation with more than one fee, assert fees is correctly set to TripDetailsModel`() {
        registerDefaultSegmentAndProductType(getProductInfoWithFeeDetail(2))
        registerDefaultOrderInfo(1)
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                fees isNotEqualTo null
                fees?.let { fees ->
                    //Refer getProductInfoWithFeeDetail() for values
                    fees.size isEqualTo 2
                    fees.firstOrNull()?.let { fee ->
                        fee.code isEqualTo "55.FTT"
                        fee.description isEqualTo "Destination Fee"
                        fee.originValue isEqualTo 90.00
                        fee.originCurrency isEqualTo "USD"
                    }
                    val secondFee = fees[1]
                    secondFee isNotEqualTo null
                    secondFee.code isEqualTo "66.FTT"
                    secondFee.description isEqualTo "Local Government Fee"
                    secondFee.originValue isEqualTo 26.10
                    secondFee.originCurrency isEqualTo "USD"
                }

            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a SRB reservation with only one fee, assert fees is correctly set to TripDetailsModel`() {
        registerDefaultSegmentAndProductType(
                productInfo = getProductInfoWithFeeDetail(1)
        )
        registerDefaultOrderInfo(1)
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                fees isNotEqualTo null
                fees?.let { fees ->
                    //Refer getProductInfoWithFeeDetail() for values
                    fees.size isEqualTo 1
                    fees.firstOrNull()?.let { fee ->
                        fee.code isEqualTo "55.FTT"
                        fee.description isEqualTo "Destination Fee"
                        fee.originValue isEqualTo 90.00
                        fee.originCurrency isEqualTo "USD"
                    }
                }

            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a SRB reservation with only no fee, assert empty fees is correctly set to TripDetailsModel`() {
        registerDefaultSegmentAndProductType(
                productInfo = getProductInfoWithFeeDetail(
                        0
                )
        )
        registerDefaultOrderInfo(1)
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                fees isNotEqualTo null
                fees?.isEmpty() isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a MRB Reservation with only one fee, assert total fees is correctly set to TripDetailsModel`() {
        registerDefaultSegmentAndProductType(
                productInfo = getProductInfoWithFeeDetail(1)
        )
        registerDefaultOrderInfo(2)
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                fees isNotEqualTo null
                fees?.let { fees ->
                    //Refer getProductInfoWithFeeDetail() for values
                    fees.size isEqualTo 1
                    fees.firstOrNull()?.let { fee ->
                        fee.code isEqualTo "55.FTT"
                        fee.description isEqualTo "Destination Fee"
                        //The fees should be the sum of the fee for each category and each room
                        fee.originValue isEqualTo 180.00 //Double as we are considering 2 room
                        fee.originCurrency isEqualTo "USD"
                    }
                }

            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a MRB Reservation with more than one fee, assert total fees is correctly set to TripDetailsModel`() {
        registerDefaultSegmentAndProductType(
                productInfo = getProductInfoWithFeeDetail(2)
        )
        registerDefaultOrderInfo(2)
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                fees isNotEqualTo null
                fees?.let { fees ->
                    //Refer getProductInfoWithFeeDetail() for values
                    fees.size isEqualTo 2
                    fees.firstOrNull()?.let { fee ->
                        fee.code isEqualTo "55.FTT"
                        fee.description isEqualTo "Destination Fee"
                        //The fees should be the sum of the fee for each category and each room
                        fee.originValue isEqualTo 180.00 //Double as we are considering 2 room
                        fee.originCurrency isEqualTo "USD"
                    }
                    val secondFee = fees[1]
                    secondFee isNotEqualTo null
                    secondFee.code isEqualTo "66.FTT"
                    secondFee.description isEqualTo "Local Government Fee"
                    //The fees should be the sum of the fee for each category and each room
                    secondFee.originValue isEqualTo 52.20
                    secondFee.originCurrency isEqualTo "USD"
                }

            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a SRB Reservation with no product, assert total fees is correctly set to TripDetailsModel`() {
        registerDefaultOrderInfo(1)
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                fees isNotEqualTo null
                fees?.isEmpty() isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a SRB Reservation when totalPricing is null, assert total fees is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                CommerceNrpAddOnType::class,
                CommerceNrpAddOnType.ANCILLARY
        )
        registerDefaultValue(
                defaultData<AndroidOrderInfo.Product>().copy(
                        __typename = "CommerceOrderProductHotelRoom",
                        onCommerceOrderProductHotelRoom = defaultData<AndroidOrderInfo.OnCommerceOrderProductHotelRoom>().copy(
                                id = "productId",
                                totalPricing = null
                        )
                )
        )
        registerDefaultOrderInfo(1)
        mockFetchTripDetails()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                fees isNotEqualTo null
                fees?.isEmpty() isEqualTo true
            }
        }
    }

    /**
     * Returns productInfo with FeeDetails added to the list based on FeeDetailsList size
     * @param feeDetailsListSize - The number of items required in the FeeDetails List
     * @return ProductInfo with FeeDetails
     */
    private fun getProductInfoWithFeeDetail(feeDetailsListSize: Int): AndroidOrderInfo.Product {
        registerDefaultValue(
                CommerceNrpAddOnType::class,
                CommerceNrpAddOnType.ANCILLARY
        )
        val feeDetailsList: MutableList<AndroidOrderInfo.FeeDetail> = mutableListOf()
        if (feeDetailsListSize > 0) {
            feeDetailsList.add(
                    defaultData<AndroidOrderInfo.FeeDetail>().copy(
                            amount = defaultData<AndroidOrderInfo.Amount2>().copy(
                                    __typename = "MonetaryAmount",
                                    AndroidDttMonetaryAmount(
                                            amount = "9000",
                                            decimalPoint = 2,
                                            currency = "USD"
                                    )
                            ),
                            code = "55.FTT",
                            description = "Destination Fee"
                    )
            )
        }

        if (feeDetailsListSize > 1) {
            feeDetailsList.add(
                    defaultData<AndroidOrderInfo.FeeDetail>().copy(
                            amount = defaultData<AndroidOrderInfo.Amount2>().copy(
                                    __typename = "MonetaryAmount",
                                    AndroidDttMonetaryAmount(
                                            amount = "2610",
                                            decimalPoint = 2,
                                            currency = "USD"
                                    )
                            ),
                            code = "66.FTT",
                            description = "Local Government Fee"
                    )
            )
        }
        return defaultData<AndroidOrderInfo.Product>().copy(
                __typename = "CommerceOrderProductHotelRoom",
                onCommerceOrderProductHotelRoom = defaultData<AndroidOrderInfo.OnCommerceOrderProductHotelRoom>().copy(
                        id = "productId",
                        totalPricing = defaultData<AndroidOrderInfo.TotalPricing>().copy(
                                feeDetails = feeDetailsList
                        )
                )
        )
    }

    /**
     * Register default values for Segment added with productInfo and ProductType with one segment added to it.
     * @param productInfo - AndroidOrderInfo.Product to be added within segment
     */
    private fun registerDefaultSegmentAndProductType(productInfo: AndroidOrderInfo.Product) {
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = productInfo,
                        addOns = listOf(defaultData<AndroidOrderInfo.AddOn>()),
                        availableAddOns = null
                )
        )
        registerDefaultValue(
                AndroidOrderInfo.ProductType::class,
                AndroidOrderInfo.ProductType(
                        __typename = "CommerceOrderItemProductTypeHotelRoom",
                        onCommerceOrderItemProductTypeHotelRoom = AndroidOrderInfo.OnCommerceOrderItemProductTypeHotelRoom(
                                segments = listOf(
                                        defaultData<AndroidOrderInfo.Segment>()
                                ),
                                hotelOperations = null,
                                reservationType = null
                        )
                )
        )
    }

    /**
     * Calls Builder.build method and returns the result
     * @param existingModel - Existing TripDetailsModel
     * @return Either<TripDetailsModel, ApiError>
     */
    private suspend fun fetchResultForBuildMethod(
            existingModel: TripDetailsModel?
    ): Either<TripDetailsModel, ApiError> {
        // Action
        return builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = existingModel
        )
    }

    /**
     * Calls Builder.buildList method and returns the result
     * @return Either<List<TripDetailsModel>, ApiError>
     */
    private suspend fun fetchResultForBuildListMethod(): Either<List<TripDetailsModel>, ApiError> {
        val listOfConfirmationNumbers = listOf(CONFIRMATION_NUMBER)
        // Action
        return builder.buildList(
                confirmationNumbers = listOfConfirmationNumbers,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModels = null
        )
    }

    /**
     * Mocks the fetchTripDetails call and returns the success data
     */
    private fun mockFetchTripDetails() {
        coEvery {
            tripsAPIService.fetchTripDetails(
                    CommerceOrderByConfirmationNumberInput(
                            confirmationNumber = CONFIRMATION_NUMBER,
                            includeSiblingReservations = true.toOptional()
                    ),
                    any(),
                    any(),
                    any()
            )
        } returns EitherUtils.buildGQLSuccessEither(defaultData<AndroidDttTripDetailsQuery.Data>())
    }

    /**
     * gets an OderItem with PaymentMethod added
     * @param creditCards - List of cards to be added to paymentMethod
     * @return AndroidOrderInfo.Item with PaymentsMethod added to it
     */
    private fun getOrderItemWithPaymentMethod(
            creditCards: List<AndroidOrderInfo.CreditCard>?
    ): AndroidOrderInfo.Item {
        return defaultData<AndroidOrderInfo.Item>().copy(
                id = CONFIRMATION_NUMBER,
                basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                        confirmationNumber = CONFIRMATION_NUMBER
                ),
                paymentMethods = listOf(
                        AndroidOrderInfo.PaymentMethod(
                                id = "card1",
                                description = "",
                                creditCards = creditCards
                        )
                )
        )
    }

    /**
     * Registers default values for AndroidOrderInfo with item added to it.
     * @param item- AndroidOrderInfo.Item to be added to orderInfo
     */
    private fun registerDefaultOrderInfo(item: AndroidOrderInfo.Item) {
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(item)
                )
        )
    }

    /**
     * Register default values to AndroidOrderInfo based on the itemSize
     * @param itemSize - number of default items to be added to AndroidOrderInfo
     */
    private fun registerDefaultOrderInfo(itemSize: Int) {
        val itemsList: MutableList<AndroidOrderInfo.Item> = mutableListOf()
        if (itemSize > 0) {
            itemsList.add(
                    defaultData<AndroidOrderInfo.Item>().copy(
                            id = CONFIRMATION_NUMBER,
                            basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                    confirmationNumber = CONFIRMATION_NUMBER
                            )

                    )
            )
        }
        if (itemSize > 1) {
            itemsList.add(
                    defaultData<AndroidOrderInfo.Item>().copy(
                            id = CONFIRMATION_NUMBER + 1,
                            basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                    confirmationNumber = CONFIRMATION_NUMBER + 1
                            )
                    )
            )
        }
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        items = itemsList
                )
        )
    }

    private fun mockMultiRoomReservation() {
        val totalPricing =
                defaultData<AndroidOrderInfo.TotalPricing1>().copy(
                        grandTotal = AndroidOrderInfo.GrandTotal(
                                __typename = "MonetaryAmount",
                                AndroidDttMonetaryAmount(
                                        amount = "345000",
                                        decimalPoint = 2,
                                        currency = "US"
                                )
                        ),
                        taxes = AndroidOrderInfo.Taxes(
                                __typename = "MonetaryAmount",
                                AndroidDttMonetaryAmount(
                                        amount = "25000",
                                        decimalPoint = 2,
                                        currency = "US"
                                )
                        )
                )
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        redemptionDetail = AndroidOrderInfo.RedemptionDetail(
                                totalFreeNightsPoints = "2000",
                                totalPoints = "3000"
                        ),
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                        )
                                ),
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER + 1,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER + 1
                                        )
                                )
                        ),
                        totalPricing = totalPricing
                )
        )
        mockFetchTripDetails()
    }
}
