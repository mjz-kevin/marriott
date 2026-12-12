package com.marriott.mrt.v10.features.booking.common

import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.room_product.CashRate
import com.marriott.mrt.v10.core.persistence.models.room_product.MixedRate
import com.marriott.mrt.v10.core.persistence.models.room_product.POINTS_AND_CASH_RATE_CODE
import com.marriott.mrt.v10.core.persistence.models.room_product.PointsRate
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.TaxesFeesRate
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import org.junit.Before
import org.junit.Test
import kotlin.collections.emptyMap

class RoomTypeLowestRateTest : MarriottBaseTest() {

    @Before
    fun setupTest() {
        registerDefaultValue(RateTypeEnum.CASH_ONLY)
        registerDefaultValue(RateTypeEnum.POINTS_ONLY)
    }

    @Test
    fun `GIVEN a RoomTypeLowestRate is provided with no products WHEN it is initialized THEN no pricing information will be populated`() {
        val roomTypeLowestRate = RoomTypeLowestRate(
                roomProducts = emptyList(),
                offerCode = null
        )

        roomTypeLowestRate.baseCashPriceRate isEqualTo null
        roomTypeLowestRate.fullCashPriceRate isEqualTo null
        roomTypeLowestRate.lowestPoints isEqualTo null
        roomTypeLowestRate.lowestCombinedBaseCashPrice isEqualTo null
        roomTypeLowestRate.lowestCombinedFullCashPrice isEqualTo null
        roomTypeLowestRate.lowestCombinedPoints isEqualTo null
        roomTypeLowestRate.dailyMandatoryFeeRate isEqualTo null
        roomTypeLowestRate.hasOffer isEqualTo false
    }

    @Test
    fun `GIVEN a RoomTypeLowestRate is provided with multiple products with different rates WHEN it is initialized THEN lowest rate information for each rate type will be available`() {
        val roomTypeLowestRate = RoomTypeLowestRate(
                roomProducts = listOf(
                        createCashRoomProductModel(100),
                        createCashRoomProductModel(200),
                        createCashRoomProductModel(300),
                        createPointsRoomProductModel(10000),
                        createPointsRoomProductModel(20000),
                        createPointsRoomProductModel(30000),
                        createCombinedRoomProductModel(500, 50000),
                        createCombinedRoomProductModel(600, 60000),
                        createCombinedRoomProductModel(700, 70000)
                ),
                offerCode = null
        )

        roomTypeLowestRate.baseCashPriceRate?.originValue isEqualTo 100.0
        roomTypeLowestRate.fullCashPriceRate?.originValue isEqualTo 100.0
        roomTypeLowestRate.lowestPoints?.points isEqualTo 10000
        roomTypeLowestRate.lowestCombinedBaseCashPrice?.originValue isEqualTo 500.0
        roomTypeLowestRate.lowestCombinedFullCashPrice?.originValue isEqualTo 500.0
        roomTypeLowestRate.lowestCombinedPoints?.points isEqualTo 50000
        roomTypeLowestRate.dailyMandatoryFeeRate isEqualTo null
        roomTypeLowestRate.hasOffer isEqualTo false
    }

    @Test
    fun `GIVEN a RoomTypeLowestRate is provided with multiple cash products WHEN it is initialized THEN lowest cash rate information will be available`() {
        val roomTypeLowestRate = RoomTypeLowestRate(
                roomProducts = listOf(
                        createCashRoomProductModel(500),
                        createCashRoomProductModel(200),
                        createCashRoomProductModel(300)
                ),
                offerCode = null
        )

        roomTypeLowestRate.baseCashPriceRate?.originValue isEqualTo 200.0
        roomTypeLowestRate.fullCashPriceRate?.originValue isEqualTo 200.0
        roomTypeLowestRate.lowestPoints isEqualTo null
        roomTypeLowestRate.lowestCombinedBaseCashPrice isEqualTo null
        roomTypeLowestRate.lowestCombinedFullCashPrice isEqualTo null
        roomTypeLowestRate.lowestCombinedPoints isEqualTo null
        roomTypeLowestRate.dailyMandatoryFeeRate isEqualTo null
        roomTypeLowestRate.hasOffer isEqualTo false
    }

    @Test
    fun `GIVEN a RoomTypeLowestRate is provided with multiple points products WHEN it is initialized THEN lowest points rate information will be available`() {
        val roomTypeLowestRate = RoomTypeLowestRate(
                roomProducts = listOf(
                        createPointsRoomProductModel(50000),
                        createPointsRoomProductModel(20000),
                        createPointsRoomProductModel(30000)
                ),
                offerCode = null
        )

        roomTypeLowestRate.baseCashPriceRate isEqualTo null
        roomTypeLowestRate.fullCashPriceRate isEqualTo null
        roomTypeLowestRate.lowestPoints?.points isEqualTo 20000
        roomTypeLowestRate.lowestCombinedBaseCashPrice isEqualTo null
        roomTypeLowestRate.lowestCombinedFullCashPrice isEqualTo null
        roomTypeLowestRate.lowestCombinedPoints isEqualTo null
        roomTypeLowestRate.dailyMandatoryFeeRate isEqualTo null
        roomTypeLowestRate.hasOffer isEqualTo false
    }

    @Test
    fun `GIVEN a RoomTypeLowestRate is provided with multiple combined rate products WHEN it is initialized THEN lowest combined rate information will be available`() {
        val roomTypeLowestRate = RoomTypeLowestRate(
                roomProducts = listOf(
                        createCombinedRoomProductModel(600, 60000),
                        createCombinedRoomProductModel(1000, 40000),
                        createCombinedRoomProductModel(700, 70000)
                ),
                offerCode = null
        )

        roomTypeLowestRate.baseCashPriceRate isEqualTo null
        roomTypeLowestRate.fullCashPriceRate isEqualTo null
        roomTypeLowestRate.lowestPoints isEqualTo null
        roomTypeLowestRate.lowestCombinedBaseCashPrice?.originValue isEqualTo 1000.0
        roomTypeLowestRate.lowestCombinedFullCashPrice?.originValue isEqualTo 1000.0
        roomTypeLowestRate.lowestCombinedPoints?.points isEqualTo 40000
        roomTypeLowestRate.dailyMandatoryFeeRate isEqualTo null
        roomTypeLowestRate.hasOffer isEqualTo false
    }

    private fun createCashRoomProductModel(
            cash: Int,
            isERSReservation: Boolean = false,
            roomTypedId: String = "genr"
    ) = RoomProductModel(
            roomTypeId = roomTypedId,
            name = "Junior Suite",
            description = "Guest Room, 1 King",
            productRates = listOf(
                    DataDefaults.defaultData<RateProduct>().copy(
                            id = "RateProductID",
                            rateType = RateTypeEnum.CASH_ONLY,
                            cashRate = CashRate(
                                    avgNightlyRate = createRatePrice(cash),
                                    grandTotalRate = createRatePrice(cash),
                            ),
                            pointsRate = null,
                            mixedRate = null,
                            taxesFeesRate = TaxesFeesRate(
                                    totalTaxesFees = createRatePrice(cash),
                                    dailyMandatoryFees = null
                            ),
                    )
            ),
            attributes = listOf(DataDefaults.defaultData<RoomAttribute>()),
            isERSReservation = isERSReservation,
            isRepresentativeRoom = false,
            actualRoomsAvailable = 10,
            numberAvailable = 1,
            inventoryTypeNames = emptyMap(),
            primaryAttributeMetadata = null,
            sourceOfRate = null,
            startDate = "",
            endDate = "",
    )

    private fun createPointsRoomProductModel(
            points: Int,
            isERSReservation: Boolean = false,
            roomTypedId: String = "genr"
    ) = RoomProductModel(
            roomTypeId = roomTypedId,
            name = "room 1",
            description = "description",
            productRates = listOf(
                    DataDefaults.defaultData<RateProduct>().copy(
                            id = "RateProductID",
                            rateType = RateTypeEnum.POINTS_ONLY,
                            cashRate = null,
                            pointsRate = PointsRate(
                                    nightlyPointsRate = createPointsRatePrices(points),
                                    grandTotalPointsRate = createPointsRatePrices(points),
                            ),
                            mixedRate = null,
                            taxesFeesRate = TaxesFeesRate(
                                    totalTaxesFees = null,
                                    dailyMandatoryFees = null
                            )
                    )
            ),
            attributes = listOf(DataDefaults.defaultData<RoomAttribute>()),
            isERSReservation = isERSReservation,
            isRepresentativeRoom = false,
            actualRoomsAvailable = 10,
            numberAvailable = 10,
            inventoryTypeNames = emptyMap(),
            primaryAttributeMetadata = null,
            sourceOfRate = null,
            startDate = "",
            endDate = "",
    )

    private fun createCombinedRoomProductModel(
            cash: Int,
            points: Int,
            isERSReservation: Boolean = false,
            roomTypedId: String = "genr"
    ) = RoomProductModel(
            roomTypeId = roomTypedId,
            name = "Junior Suite",
            description = "Guest Room, 1 King",
            productRates = listOf(
                    DataDefaults.defaultData<RateProduct>().copy(
                            id = "RateProductID",
                            rateType = RateTypeEnum.MIXED_CASH_AND_POINTS,
                            ratePlanType = POINTS_AND_CASH_RATE_CODE,
                            cashRate = null,
                            pointsRate = null,
                            mixedRate = MixedRate(
                                    avgNightlyRate = createRatePrice(cash),
                                    subTotalRate = createRatePrice(cash),
                                    nightlyPointsRate = createPointsRatePrices(points),
                                    grandTotalPointsRate = createPointsRatePrices(points),
                                    grandTotalRate = createRatePrice(cash),
                            ),
                            taxesFeesRate = TaxesFeesRate(
                                    totalTaxesFees = createRatePrice(cash),
                                    dailyMandatoryFees = null
                            ),
                            rateSegments = listOf(
                                    DataDefaults.defaultData<RateSegment>().copy(
                                            planTypeCode = POINTS_AND_CASH_RATE_CODE
                                    )
                            )
                    )
            ),
            attributes = listOf(DataDefaults.defaultData<RoomAttribute>()),
            isERSReservation = isERSReservation,
            isRepresentativeRoom = false,
            actualRoomsAvailable = 10,
            numberAvailable = 1,
            inventoryTypeNames = emptyMap(),
            primaryAttributeMetadata = null,
            sourceOfRate = null,
            startDate = "",
            endDate = "",
    )

    private fun createRatePrice(amount: Int) = RatePrice(
            originCurrency = "USD",
            localCurrency = "USD",
            originValue = amount.toDouble(),
            localValue = amount.toDouble(),
    )

    private fun createPointsRatePrices(amount: Int) = RatePointsPrice(
            freeNights = 1,
            points = amount
    )
}
