package com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.cart

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCart
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCart.RedemptionDetail2
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCartProductHotelRoom.RateDetail
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCartProductTypeHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCartProductTypeHotelRoom.Segment
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomNrpAddOns
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.toCreditCard
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.toPaymentMethods
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.rates.toNightlyMixedRate
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.rates.toNightlyPoints
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyRateModel
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductRate
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.reservation.getTotalRatePoint
import com.marriott.mrt.v10.core.persistence.models.reservation.toRatePrice

/**
 * Utility helper function to convert a List<[AndroidCommerceCart.Item]> to List<[NonRoomProduct]>.
 * Used in DTT GQL carts calls.
 */
fun List<AndroidCommerceCart.Item?>?.toNonRoomProducts(): List<NonRoomProduct> =
    this?.firstOrNull()?.let { item ->
        val segment: List<Segment?>? =
            item.productType?.androidCommerceCartProductTypeHotelRoom?.segments?.filter {
                it?.isSleepingRoom == false
            }
        segment?.mapNotNull {
            it?.product?.androidHotelRoomNrpAddOns?.toNonRoomProduct()
        }
    }.getOrEmpty()

// TODO: APP-32069 Error Handling
/**
 * Helper function to build out the Non Room Product
 */
fun AndroidHotelRoomNrpAddOns.toNonRoomProduct(): NonRoomProduct? =
        inventoryTypeCode?.let { inventoryTypeCode ->
            NonRoomProduct(
                    id = id,
                    ordinal = 1, // should always be one since NRP is only for SRBs
                    descriptions = descriptions,
                    minimumQuantityAvailable = minimumQuantityAvailable,
                    name = name,
                    nonRoomProductType = nonRoomProductType.name,
                    nonRoomProductRate = NonRoomProductRate(
                            freeCancellationUntil = termsAndConditions?.freeCancellationUntil?.toString(),
                            cancelFee = termsAndConditions?.cancelFee?.amount?.androidDttMonetaryAmount?.toRatePrice(),
                            fee = totalPricing?.fees?.androidDttMonetaryAmount?.toRatePrice(),
                            subTotalRate = totalPricing?.subtotal?.androidDttMonetaryAmount?.toRatePrice(),
                            taxes = totalPricing?.taxes?.androidDttMonetaryAmount?.toRatePrice(),
                            grandTotal = totalPricing?.total?.androidDttMonetaryAmount?.toRatePrice()
                    ),
                    endDate = endDate?.toString().getOrDefault(),
                    startDate = startDate?.toString().getOrDefault(),
                    ratePlanCode = ratePlanCode,
                    inventoryTypeCode = inventoryTypeCode // should never be null, but if it is we will not be able to map to our known NRPs
            )
        }

/**
 * Reusable helper mapping function to [CartModel] from the various GQL types.
 * Used in the DTT UXL create and update cart calls.
 */
fun AndroidCommerceCart.toCartModel(
    eligibleFNAs: List<FreeNightAwardModel>,
    addOns: Map<String, List<RoomAddOn>>,
    nonRoomProducts: Map<String, List<NonRoomProduct>>,
    cartTotalPointsWithCerts: RatePointsPrice?
): CartModel {
    val cartItemGroup = this.itemGroups?.firstOrNull()
    val cartItem = cartItemGroup?.items?.firstOrNull()
    val cartRoomProduct =
        cartItem?.productType?.androidCommerceCartProductTypeHotelRoom?.segments?.firstOrNull {
            it?.isSleepingRoom == true
        }?.product?.androidCommerceCartProductHotelRoom

    return CartModel(
        id = this.id,
        lineItemGroupId = cartItemGroup?.id.toString(),
        lineItemIds = cartItemGroup?.items?.map {
            it?.id.toString()
        } ?: emptyList(),
        fees = cartRoomProduct?.totalPricing?.feeDetails?.mapNotNull {
            it?.toRatePrice()
        } ?: emptyList(),
        totalTaxesAndFees = totalPricing?.taxes?.androidDttMonetaryAmount?.toRatePrice(),
        grandTotalPointsRate = getTotalRatePoint(
            redemptionDetail?.pointsRequiredToRedeem
        ),
        totalPointsCostWithCertsRate = cartTotalPointsWithCerts,
        grandTotalRate = totalPricing?.grandTotal?.androidDttMonetaryAmount?.toRatePrice(),
        subTotalRate = totalPricing?.subtotal?.androidDttMonetaryAmount?.toRatePrice(),
        defaultCharge = null, // TODO: Remove when eAPI is retired APP-41395
        defaultServiceCharge = null, // TODO: Remove when eAPI is retired APP-41395
        additionalContent = emptyList(), // TODO: APP-43336 - Missing/Not Found
        eligibleFNAs = eligibleFNAs,
        roomAddons = addOns,
        nonRoomProducts = nonRoomProducts,
        nightlyRates = cartRoomProduct?.rateDetails?.toNightlyRates()
            .orEmpty(),
        paymentInfo = PaymentInfoModel(
            acceptedCardTypes = cartRoomProduct?.acceptedPaymentMethods?.androidHotelRoomAcceptedPaymentMethod?.creditCards?.toCreditCard()
                .getOrEmpty(),
            paymentMethods = cartRoomProduct?.acceptedPaymentMethods?.androidHotelRoomAcceptedPaymentMethod?.acceptedPaymentMethods?.toPaymentMethods()
                .getOrEmpty()
        ),
        numOfItems = cartItemGroup?.items?.size
    )
}

/**
 * Utility to convert list of [RateDetail] to list of [NightlyRateModel]
 */
fun List<RateDetail?>.toNightlyRates(): List<NightlyRateModel> {
    return this.mapNotNull { rateDetail ->
        NightlyRateModel(
                date = rateDetail?.startDate.toString(),
                cashRate = rateDetail?.rate?.androidRateAmountCash?.amount?.androidDttMonetaryAmount?.toRatePrice(),
                pointsRate = rateDetail?.rate?.androidRateAmountPoints?.toNightlyPoints(
                        isFreeNightAward = rateDetail.isFna,
                        isFreeNight = rateDetail.isFreeNight,
                        isPointSaver = rateDetail.isPointSaver,
                        fnaTopOff = rateDetail.fnaTopOffPoints as? Int,
                ),
                mixedRate = rateDetail?.rate?.androidRateAmountCashAndPoints?.toNightlyMixedRate(),
        )

    }
}

/**
 * Utility to convert [AndroidCommerceCart.RedemptionDetail2] to [RatePointsPrice] if exists
 */
fun RedemptionDetail2?.toRatePoint(): RatePointsPrice? =
    (this?.pointsRequiredToRedeem as? Int)?.let {
        RatePointsPrice(
            freeNights = null, // This is not getting used for carts and not returned by UXL
            points = it
        )
    }

/**
 * Helper function to create a map of key-value pairs for NRPs
 */
fun List<AndroidCommerceCart.Item?>?.toNonRoomProductsMap(): Map<String, List<NonRoomProduct>> =
    this?.associate { item ->
        item?.id.orEmpty() to this.toNonRoomProducts()
    }.orEmpty()

/**
 * Utility helper function to convert a List<[CommerceCart.Item]> to Map<linetemid, List<[RoomAddOn]>.
 * Only converts products that are considered "sleeping rooms" (in order to ignore NRPs).
 * Used in DTT GQL carts calls.
 *
 * Assuming that rooms are returned to us in the same order they are sent, the ordinal of these
 * add ons should should be equal to their index+1
 */
fun List<AndroidCommerceCart.Item?>?.toRoomAddOnsMap(): Map<String, List<RoomAddOn>> {
    val mappedAddOns = mutableMapOf<String, MutableList<RoomAddOn>>()

    this?.forEachIndexed { index, item ->
        val ordinal = (index + 1).toString()
        val sleepingRoomSegment =
            item?.productType?.androidCommerceCartProductTypeHotelRoom?.segments
                ?.firstOrNull { it?.isSleepingRoom == true }

        val addOns = sleepingRoomSegment
            ?.addOns
            .orEmpty().mapNotNull { it.toRoomAddOn(ordinal) }

        if (addOns.isNotEmpty()) {
            mappedAddOns[item?.id.orEmpty()] = addOns.toMutableList()
        }
    }

    return mappedAddOns
}

/**
 * Converts from GQL [CommerceCartProductTypeHotelRoom.AddOn] to [RoomAddOn].
 * Request Code is the unique identifier for add ons, hence why we are using it as the id.
 */
fun AndroidCommerceCartProductTypeHotelRoom.AddOn?.toRoomAddOn(ordinal: String?) =
    this?.requestCode?.let {
        RoomAddOn(
            id = it,
            ordinal = ordinal,
            description = description.getOrDefault(),
            categoryCode = category?.code,
            statusCode = status.toString(),
            startDate = startDate?.toString().getOrDefault(),
            endDate = endDate?.toString().getOrDefault()
        )
    }
