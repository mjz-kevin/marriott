//
//  UXLCommerceCartMutationExtensions.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/30.
//

import Common
import Foundation
import CommonData
        
extension BookingUXLGraph.IOSChinaCommerceCreateCartResultsFragment.Cart.AsCommerceCart {
    func toCommerceCart() -> CommerceCart? {
        
        let totalPrice: RatePrice? = totalPricing?.grandTotal?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()

        let totalPoints: Int? = itemGroups?
            .compactMap { $0 }
            .first?
            .redemptionDetail?
            .pointsRequiredToRedeem?
            .toInt()

        // drop the data if no valid total cash or points
        guard let total = getPaymentMethod(price: totalPrice, points: totalPoints) else { return nil }
        let eligibleFNAs = itemGroups?
            .compactMap { $0 }
            .first?
            .items?
            .compactMap { $0 }
            .first?
            .redemptionDetail?.fragments.iOSChinaCommerceCartItemRedemptionDetailsFragment.toFreeNightAwardDetails()

        let taxes = totalPricing?.taxes?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let fees = totalPricing?.fees?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let subTotal = totalPricing?.subtotal?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let roomAddOns = extractRoomAddOns()
        
        var paymentMethods: [CommerceCart.AcceptedPaymentMethod] = []
        if let acceptedPaymentMethods = itemGroups?.first??.items?.first??.acceptedPaymentMethods() {
            paymentMethods = acceptedPaymentMethods
        }

        return .init(
            id: id,
            totalAmount: total,
            subTotal: subTotal,
            taxes: taxes,
            fees: fees,
            itemGroups: itemGroups?.compactMap { $0?.toItemGroup() } ?? [],
            roomAddOns: roomAddOns,
            eligibleFNAs: eligibleFNAs ?? [],
            acceptedPaymentMethods: paymentMethods,
            pointsRequiredToRedeem: redemptionDetail?.pointsRequiredToRedeem?.toInt()
        )
    }

    private func extractRoomAddOns() -> [CommerceCart.RoomAddOn] {
        guard let items = itemGroups?.first??.items else { return [] }

        return items.enumerated().flatMap { roomIndex, item -> [CommerceCart.RoomAddOn] in
            let ordinal = String(roomIndex + 1)
            guard let segments = item?.productType?.asCommerceCartProductTypeHotelRoom?.segments else { return [] }

            let sleepingRoomSegment = segments.first { $0?.isSleepingRoom == true }
            guard let addOns = sleepingRoomSegment??.addOns else { return [] }

            return addOns.compactMap { addOn -> CommerceCart.RoomAddOn? in
                guard let addOn = addOn,
                      let id = addOn.requestCode else { return nil }

                return CommerceCart.RoomAddOn(
                    id: id,
                    description: addOn.description ?? "",
                    statusCode: addOn.status?.value?.rawValue,
                    ordinal: ordinal
                )
            }
        }
    }
}

extension BookingUXLGraph.IOSChinaCommerceCreateCartToModifyOrderResponse.Cart.AsCommerceCart {
    func toCommerceCart() -> CommerceCart? {
        let totalPrice: RatePrice? = totalPricing?.grandTotal?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let totalPoints: Int? = itemGroups?
            .compactMap { $0 }
            .first?
            .redemptionDetail?
            .pointsRequiredToRedeem?
            .toInt()

        // drop the data if no valid total cash or points
        guard let total = getPaymentMethod(price: totalPrice, points: totalPoints) else { return nil }
        let eligibleFNAs = itemGroups?
            .compactMap { $0 }
            .first?
            .items?
            .compactMap { $0 }
            .first?
            .redemptionDetail?.fragments.iOSChinaCommerceCartItemRedemptionDetailsFragment.toFreeNightAwardDetails()


        let taxes = totalPricing?.taxes?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let fees = totalPricing?.fees?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let subTotal = totalPricing?.subtotal?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let roomAddOns = extractRoomAddOns()
        
        var paymentMethods: [CommerceCart.AcceptedPaymentMethod] = []
        if let acceptedPaymentMethods = itemGroups?.first??.items?.first??.acceptedPaymentMethods() {
            paymentMethods = acceptedPaymentMethods
        }

        return .init(
            id: id,
            totalAmount: total,
            subTotal: subTotal,
            taxes: taxes,
            fees: fees,
            itemGroups: itemGroups?.compactMap { $0?.toItemGroup() } ?? [],
            roomAddOns: roomAddOns,
            eligibleFNAs: eligibleFNAs ?? [],
            acceptedPaymentMethods: paymentMethods,
            pointsRequiredToRedeem: redemptionDetail?.pointsRequiredToRedeem?.toInt()
        )
    }

    func extractAvailableAddOns() -> [RoomPreferenceCategory: [DynamicRoomAddOn]] {
        guard let items = itemGroups?.first??.items else { return [:] }

        var addOnsByCategory: [RoomPreferenceCategory: [DynamicRoomAddOn]] = [:]

        // Get available add-ons from the first sleeping room segment
        for item in items {
            guard let segments = item?.productType?.asCommerceCartProductTypeHotelRoom?.segments else { continue }

            let sleepingRoomSegment = segments.first { $0?.isSleepingRoom == true }
            guard let availableAddOnsResult = sleepingRoomSegment??.availableAddOns,
                  let availableAddOns = availableAddOnsResult.asHotelRoomAvailableAddOns else { continue }

            // Parse each available add-on
            for addOn in availableAddOns.addOns ?? [] {
                guard let addOn = addOn,
                      let id = addOn.id,
                      let description = addOn.description else { continue }

                let categoryCode = addOn.category?.code
                let category = RoomPreferenceCategory(fromCategoryCode: categoryCode)

                // Only include dynamic categories (not hardcoded ones)
                guard let category = category, category.isDynamic else {
                    continue
                }

                let dynamicAddOn = DynamicRoomAddOn(
                    id: id,
                    description: description,
                    categoryCode: categoryCode,
                    startDate: addOn.startDate,
                    endDate: addOn.endDate,
                    statusCode: addOn.status?.code
                )

                addOnsByCategory[category, default: []].append(dynamicAddOn)
            }

            // Only need to process first item since all rooms have same available add-ons
            break
        }

        return addOnsByCategory
    }
    
    private func extractRoomAddOns() -> [CommerceCart.RoomAddOn] {
        guard let items = itemGroups?.first??.items else { return [] }

        return items.enumerated().flatMap { roomIndex, item -> [CommerceCart.RoomAddOn] in
            let ordinal = String(roomIndex + 1)
            guard let segments = item?.productType?.asCommerceCartProductTypeHotelRoom?.segments else { return [] }

            let sleepingRoomSegment = segments.first { $0?.isSleepingRoom == true }
            guard let addOns = sleepingRoomSegment??.addOns else { return [] }

            return addOns.compactMap { addOn -> CommerceCart.RoomAddOn? in
                guard let addOn = addOn,
                      let id = addOn.requestCode else { return nil }

                return CommerceCart.RoomAddOn(
                    id: id,
                    description: addOn.description ?? "",
                    statusCode: addOn.status?.value?.rawValue,
                    ordinal: ordinal
                )
            }
        }
    }
}

extension BookingUXLGraph.IOSChinaCommerceUpdateCartRedemptionRecommendationsResults.Cart.AsCommerceCart {
    func toCommerceCart() -> CommerceCart? {
        let totalPrice: RatePrice? = totalPricing?.grandTotal?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()

        let totalPoints: Int? = itemGroups?
            .compactMap { $0 }
            .first?
            .redemptionDetail?
            .pointsRequiredToRedeem?
            .toInt()

        // drop the data if no valid total cash or points
        guard let total = getPaymentMethod(price: totalPrice, points: totalPoints) else { return nil }

        let taxes = totalPricing?.taxes?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let fees = totalPricing?.fees?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let subTotal = totalPricing?.subtotal?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let roomAddOns = extractRoomAddOns()
        
        var paymentMethods: [CommerceCart.AcceptedPaymentMethod] = []
        if let acceptedPaymentMethods = itemGroups?.first??.items?.first??.acceptedPaymentMethods() {
            paymentMethods = acceptedPaymentMethods
        }

        return .init(
            id: id,
            totalAmount: total,
            subTotal: subTotal,
            taxes: taxes,
            fees: fees,
            itemGroups: itemGroups?.compactMap { $0?.toItemGroup() } ?? [],
            roomAddOns: roomAddOns,
            eligibleFNAs: [],
            acceptedPaymentMethods: paymentMethods,
            pointsRequiredToRedeem: redemptionDetail?.pointsRequiredToRedeem?.toInt()
        )
    }

    private func extractRoomAddOns() -> [CommerceCart.RoomAddOn] {
        guard let items = itemGroups?.first??.items else { return [] }

        return items.enumerated().flatMap { roomIndex, item -> [CommerceCart.RoomAddOn] in
            let ordinal = String(roomIndex + 1)
            guard let segments = item?.productType?.asCommerceCartProductTypeHotelRoom?.segments else { return [] }

            let sleepingRoomSegment = segments.first { $0?.isSleepingRoom == true }
            guard let addOns = sleepingRoomSegment??.addOns else { return [] }

            return addOns.compactMap { addOn -> CommerceCart.RoomAddOn? in
                guard let addOn = addOn,
                      let id = addOn.requestCode else { return nil }

                return CommerceCart.RoomAddOn(
                    id: id,
                    description: addOn.description ?? "",
                    statusCode: addOn.status?.value?.rawValue,
                    ordinal: ordinal
                )
            }
        }
    }
}

extension BookingUXLGraph.IOSChinaCommerceCartFragment.ItemGroup {
    func toItemGroup() -> CommerceCart.ItemGroup {
        return .init(
            id: id,
            items: items?.compactMap({ $0?.toCartItem() }) ?? []
        )
    }
}

extension BookingUXLGraph.IOSChinaCommerceCartFragment.ItemGroup.Item {
    func toCartItem() -> CommerceCart.ItemGroup.Item? {
        let totalPrice: RatePrice? = totalPricing?.total?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let totalPoints: Int? = redemptionDetail?.pointsRequiredToRedeem?.toInt()
        
        let total = getPaymentMethod(price: totalPrice, points: totalPoints)

        let hotelRoom = productType?.asCommerceCartProductTypeHotelRoom?.segments?.first??.product?.asCommerceCartProductHotelRoom
        let feeDetails: [CommerceCart.ItemGroup.Item.FeeDetail] = hotelRoom?.totalPricing?.feeDetails?.compactMap { $0?.toFeeDetail() } ?? []
        let rateDetails: [CommerceCart.ItemGroup.Item.RateDetail] = hotelRoom?.rateDetails?.compactMap { $0?.toRateDetail() } ?? []
        let creditCards: [CreditCard] = hotelRoom?.acceptedPaymentMethods?.creditCards?.compactMap { $0?.toCreditCard() } ?? []

        return .init(
            id: id,
            feeDetails: feeDetails,
            rateDetails: rateDetails,
            totalAmount: total,
            creditCards: creditCards
        )
    }
}

extension BookingUXLGraph.IOSChinaHotelRoomAcceptedPaymentMethodFragment.CreditCard {
    static let acrsToShortCardTypeCode: [String: String] = [
        "AMERICAN_EXPRESS": "A",
        "CARTE_BLANCHE": "C",
        "DINERS_CLUB": "D",
        "JAPAN_CREDIT_BUREAU": "J",
        "MASTER_CARD": "M",
        "DISCOVER_CARD": "R",
        "VISA": "V",
        "UNION_PAY": "UP"
    ]

    static func normalizedCardTypeCodeIfNeeded(_ rawCode: String) -> String {
        let normalized = rawCode.uppercased()
        return acrsToShortCardTypeCode[normalized] ?? normalized
    }
    
    func toCreditCard() -> CreditCard {
        return .init(
            code: Self.normalizedCardTypeCodeIfNeeded(code),
            description: description
        )
    }
}

extension BookingUXLGraph.IOSChinaCommerceCartProductHotelRoomFragment.RateDetail {
    func toRateDetail() -> CommerceCart.ItemGroup.Item.RateDetail? {
        typealias PaymentMethod = CommerceCart.Amount
        
        var paymentMethod: PaymentMethod? = nil
        var freeNightsPoints: Int?

        if let cash = rate?.asRateAmountCash?.amount?.fragments.iOSChinaDttMonetaryAmountFragment {
            paymentMethod = .cash(cash.toRatePrice())
        } else if let points = rate?.asRateAmountPoints?.points {
            paymentMethod = .points(points)
            freeNightsPoints = rate?.asRateAmountPoints?.freeNightsPoints
        } else if let rateAmountCashAndPoints = rate?.asRateAmountCashAndPoints {
            let price = rateAmountCashAndPoints.amount?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
            let points = rateAmountCashAndPoints.points
            paymentMethod = getPaymentMethod(price: price, points: points)
        }
        
        guard let paymentMethod else { return nil } // drop the record if no valid cash or points

        return .init(
            startDate: startDate,
            isFreeNight: isFreeNight ?? false,
            amount: paymentMethod,
            isFNA: isFna ?? false,
            fnaTopOffPoints: fnaTopOffPoints?.toInt(),
            freeNightsPoints: freeNightsPoints
        )
    }
}

extension BookingUXLGraph.IOSChinaCreateOrderMutation.Data.Commerce.Order.CreateOrder.AsCommerceOrder {
    func toCommerceOrder() -> CommerceOrder {
        let commerceItems = items?.compactMap { item -> CommerceOrder.Item? in
            guard let item = item else { return nil }
            return CommerceOrder.Item(
                id: item.id,
                confirmationId: item.basicInformation?.confirmationNumber,
                reservationRevisionNumber: item.reservationRevisionNumber,
                requestedBy: item.requestedBy
            )
        } ?? []

        return CommerceOrder(id: id, items: commerceItems, orderRevisionNumber: orderRevisionNumber)
    }
}

extension BookingUXLGraph.IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.UpdateOrderLineItem.AsCommerceOrder {
    func toCommerceOrder() -> CommerceOrder {
        let commerceItems = items?.compactMap { item -> CommerceOrder.Item? in
            guard let item = item else { return nil }
            return CommerceOrder.Item(
                id: item.id,
                confirmationId: item.basicInformation?.confirmationNumber,
                reservationRevisionNumber: item.reservationRevisionNumber,
                requestedBy: item.requestedBy
            )
        } ?? []

        return CommerceOrder(id: id, items: commerceItems, orderRevisionNumber: orderRevisionNumber)
    }
}
extension BookingUXLGraph.IOSChinaCommerceCartProductHotelRoomFragment.TotalPricing.FeeDetail {
    func toFeeDetail() -> CommerceCart.ItemGroup.Item.FeeDetail? {
        guard let amount = amount?.fragments
            .iOSChinaDttMonetaryAmountFragment.toRatePrice() else {
            return nil
        }
        
        return .init(
            code: code,
            description: description,
            amount: amount
        )
    }
}

extension BookingUXLGraph.IOSChinaCommerceCartItemRedemptionDetailsFragment {
    func toFreeNightAwardDetails() -> [FreeNightAwardDetail] {
        awardDetails.compactMap { award in
            guard let description = award.description,
                  let expirationDate = award.expirationDate?.toSwiftDate,
                  let certificateNumber = award.awardNumber,
                  let code = award.awardTypeCode
            else {
                return nil
            }

            let topOffPoints = award.topOff?.points?.toInt()

            return FreeNightAwardDetail(name: description,
                                        expires: expirationDate,
                                        certificateNumber: certificateNumber,
                                        code: code,
                                        topOffPoints: topOffPoints ?? 0
            )
        }
    }
}

fileprivate func getPaymentMethod(price: RatePrice?, points: Int?) -> CommerceCart.Amount? {
    switch (price, points) {
    case (nil, nil):
        return nil
    case (nil, let points?):
        return .points(points)
    case (let price?, nil):
        return .cash(price)
    case (let price?, let points?):
        if points > 0 {
            if price.amount > 0 {
                return .mixed(price: price, points: points)
            } else {
                return .points(points)
            }
        } else {
            return .cash(price)
        }
    }
}

extension BookingUXLGraph.IOSChinaCommerceCartFragment {
    func toCommerceCart() -> CommerceCart? {
        let totalPrice: RatePrice? = totalPricing?.grandTotal?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let totalPoints: Int? = redemptionDetail?.pointsRequiredToRedeem?.toInt()

        // drop the data if no valid total cash or points
        guard let total = getPaymentMethod(price: totalPrice, points: totalPoints) else { return nil }
        let eligibleFNAs = itemGroups?
            .compactMap { $0 }
            .first?
            .items?
            .compactMap { $0 }
            .first?
            .redemptionDetail?.fragments.iOSChinaCommerceCartItemRedemptionDetailsFragment.toFreeNightAwardDetails()

        let taxes = totalPricing?.taxes?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let fees = totalPricing?.fees?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let subTotal = totalPricing?.subtotal?.fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
        let roomAddOns = extractRoomAddOns()
        
        var paymentMethods: [CommerceCart.AcceptedPaymentMethod] = []
        if let acceptedPaymentMethods = itemGroups?.first??.items?.first??.acceptedPaymentMethods() {
            paymentMethods = acceptedPaymentMethods
        }

        return .init(
            id: id,
            totalAmount: total,
            subTotal: subTotal,
            taxes: taxes,
            fees: fees,
            itemGroups: itemGroups?.compactMap { $0?.toItemGroup() } ?? [],
            roomAddOns: roomAddOns,
            eligibleFNAs: eligibleFNAs ?? [],
            acceptedPaymentMethods: paymentMethods,
            pointsRequiredToRedeem: redemptionDetail?.pointsRequiredToRedeem?.toInt()
        )
    }

    func extractAvailableAddOns() -> [RoomPreferenceCategory: [DynamicRoomAddOn]] {
        guard let items = itemGroups?.first??.items else { return [:] }

        var addOnsByCategory: [RoomPreferenceCategory: [DynamicRoomAddOn]] = [:]

        // Get available add-ons from the first sleeping room segment
        for item in items {
            guard let segments = item?.productType?.asCommerceCartProductTypeHotelRoom?.segments else { continue }

            let sleepingRoomSegment = segments.first { $0?.isSleepingRoom == true }
            guard let availableAddOnsResult = sleepingRoomSegment??.availableAddOns,
                  let availableAddOns = availableAddOnsResult.asHotelRoomAvailableAddOns else { continue }

            // Parse each available add-on
            for addOn in availableAddOns.addOns ?? [] {
                guard let addOn = addOn,
                      let id = addOn.id,
                      let description = addOn.description else { continue }

                let categoryCode = addOn.category?.code
                let category = RoomPreferenceCategory(fromCategoryCode: categoryCode)

                // Only include dynamic categories (not hardcoded ones)
                guard let category = category, category.isDynamic else {
                    continue
                }

                let dynamicAddOn = DynamicRoomAddOn(
                    id: id,
                    description: description,
                    categoryCode: categoryCode,
                    startDate: addOn.startDate,
                    endDate: addOn.endDate,
                    statusCode: addOn.status?.code
                )

                addOnsByCategory[category, default: []].append(dynamicAddOn)
            }

            // Only need to process first item since all rooms have same available add-ons
            break
        }

        return addOnsByCategory
    }

    private func extractRoomAddOns() -> [CommerceCart.RoomAddOn] {
        guard let items = itemGroups?.first??.items else {
            return []
        }

        return items.enumerated().flatMap { roomIndex, item -> [CommerceCart.RoomAddOn] in
            let ordinal = String(roomIndex + 1)

            guard let segments = item?.productType?.asCommerceCartProductTypeHotelRoom?.segments else {
                return []
            }

            let sleepingRoomSegment = segments.first { $0?.isSleepingRoom == true }
            guard let addOns = sleepingRoomSegment??.addOns else {
                return []
            }

            return addOns.compactMap { addOn -> CommerceCart.RoomAddOn? in
                guard let addOn = addOn,
                      let id = addOn.requestCode else {
                    return nil
                }

                return CommerceCart.RoomAddOn(
                    id: id,
                    description: addOn.description ?? "",
                    statusCode: addOn.status?.value?.rawValue,
                    ordinal: ordinal
                )
            }
        }
    }
}

extension BookingUXLGraph.IOSChinaCommerceCartFragment.ItemGroup.Item {
    func acceptedPaymentMethods() -> [CommerceCart.AcceptedPaymentMethod] {
        var paymentMethods: [CommerceCart.AcceptedPaymentMethod] = []
        
        if let acceptedPaymentMethods = productType?.asCommerceCartProductTypeHotelRoom?.segments?.first??.product?.asCommerceCartProductHotelRoom?.acceptedPaymentMethods?.acceptedPaymentMethods?.compactMap { $0 } {
            for paymentMethod in acceptedPaymentMethods {
                let item = CommerceCart.AcceptedPaymentMethod(
                    asPayment: paymentMethod.asPayment,
                    typeCode: paymentMethod.typeCode
                )
                paymentMethods.append(item)
            }
        }
        
        return paymentMethods
    }
}
