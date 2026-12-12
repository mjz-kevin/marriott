//
//  CommerceCart.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/29.
//

import Foundation
import Common
import CommonData

struct CommerceCart: Sendable {
    let id: String
    let totalAmount: Amount
    let subTotal: RatePrice?
    let taxes: RatePrice?
    let fees: RatePrice?
    let itemGroups: [ItemGroup]
    var roomAddOns: [RoomAddOn]
    var eligibleFNAs: [FreeNightAwardDetail]
    var acceptedPaymentMethods: [AcceptedPaymentMethod]
    var pointsRequiredToRedeem: Int?

    struct ItemGroup: Sendable {
        let id: String
        let items: [Item]

        // reservation data for a room
        struct Item: Sendable {
            let id: String?
            let feeDetails: [FeeDetail] // amount for each night
            let rateDetails: [RateDetail]
            let totalAmount: Amount? // total amount for a room, all nights
            let creditCards: [CreditCard]
            
            struct FeeDetail: Sendable {
                let code: String?
                let description: String?
                let amount: RatePrice
            }
            
            struct RateDetail: Sendable {
                let startDate: String?
                let isFreeNight: Bool
                let amount: Amount
                let isFNA: Bool
                let fnaTopOffPoints: Int?
                let freeNightsPoints: Int?
            }
        }
    }

    struct RoomAddOn: Sendable, Identifiable {
        let id: String
        let description: String
        let statusCode: String?
        var ordinal: String?

        var isGuaranteed: Bool {
            statusCode?.lowercased() == "guaranteed"
        }

        var applyToAllRooms: Bool {
            ordinal == "1"
        }
        
        init(id: String, description: String, statusCode: String?, ordinal: String?) {
            self.id = id
            self.description = description
            self.statusCode = statusCode
            self.ordinal = ordinal
        }
    }

    enum Amount: Sendable {
        case cash(RatePrice)
        case points(Int)
        case mixed(price: RatePrice, points: Int)
    }
    
    struct AcceptedPaymentMethod: Sendable {
        var asPayment: Bool?
        var typeCode: String?
    }
}

extension CommerceCart {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        CommerceCart(
            id: id,
            totalAmount: totalAmount.exchange(to: targetCurrency, with: currencyExchanger),
            subTotal: subTotal?.exchange(to: targetCurrency, with: currencyExchanger),
            taxes: taxes?.exchange(to: targetCurrency, with: currencyExchanger),
            fees: fees?.exchange(to: targetCurrency, with: currencyExchanger),
            itemGroups: itemGroups.map { $0.exchange(to: targetCurrency, with: currencyExchanger) },
            roomAddOns: roomAddOns,
            eligibleFNAs: eligibleFNAs,
            acceptedPaymentMethods: acceptedPaymentMethods,
            pointsRequiredToRedeem: pointsRequiredToRedeem
        )
    }
}

extension CommerceCart.Amount {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        switch self {
        case .cash(let ratePrice):
                .cash(ratePrice.exchange(to: targetCurrency, with: currencyExchanger))
        case .points(let int):
                .points(int)
        case .mixed(let price, let points):
                .mixed(price: price.exchange(to: targetCurrency, with: currencyExchanger), points: points)
        }
    }
}

extension CommerceCart.ItemGroup {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        CommerceCart.ItemGroup(
            id: id,
            items: items.map { $0.exchange(to: targetCurrency, with: currencyExchanger) }
        )
    }
}

extension CommerceCart.ItemGroup.Item {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        CommerceCart.ItemGroup.Item(
            id: id,
            feeDetails: feeDetails.map { $0.exchange(to: targetCurrency, with: currencyExchanger) },
            rateDetails: rateDetails.map { $0.exchange(to: targetCurrency, with: currencyExchanger) },
            totalAmount: totalAmount.map { $0.exchange(to: targetCurrency, with: currencyExchanger) },
            creditCards: creditCards,
        )
    }
}

extension CommerceCart.ItemGroup.Item.FeeDetail {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        CommerceCart.ItemGroup.Item.FeeDetail(
            code: code,
            description: description,
            amount: amount.exchange(to: targetCurrency, with: currencyExchanger)
        )
    }
}

extension CommerceCart.ItemGroup.Item.RateDetail {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        CommerceCart.ItemGroup.Item.RateDetail(
            startDate: startDate,
            isFreeNight: isFreeNight,
            amount: amount.exchange(to: targetCurrency, with: currencyExchanger),
            isFNA: isFNA,
            fnaTopOffPoints: fnaTopOffPoints,
            freeNightsPoints: freeNightsPoints
        )
    }
}

extension CommerceCart.ItemGroup.Item.RateDetail {
    var discount: Int? {
        guard isFNA,
              let pointsBeforeDiscount = amount.points,
              let fnaTopOffPoints,
              fnaTopOffPoints > 0
        else {
            return nil
        }

        let discount = pointsBeforeDiscount - fnaTopOffPoints

        return discount > 0 ? discount : 0
    }
    
    var isFifthNightFree: Bool {
        isFreeNight && !isFNA
    }

    var fifthNightFreeOriginalPoints: Int? {
        guard isFifthNightFree else { return nil }

        if let freeNightsPoints, freeNightsPoints > 0 {
            return freeNightsPoints
        }

        return nil
    }

    func displayedNightlyAmount(numOfItems: Int) -> String? {
        let multiplicationSuffix = " x " + String(numOfItems)
        
        if isFifthNightFree,
           let originalPoints = fifthNightFreeOriginalPoints
        {
            return originalPoints.toDisplayedText().appendOnCondition(
                str: multiplicationSuffix,
                condition: numOfItems > 1
            )
        }

        return amount.displayedAmount()?.appendOnCondition(
            str: multiplicationSuffix,
            condition: numOfItems > 1
        )
    }
}

extension CommerceCart {
    var arePointsOnlyNights: Bool {
        guard case .points = totalAmount else { return false }
        guard !rateDetailsPerItem.isEmpty else { return false }
        return rateDetailsPerItem.allSatisfy { rateDetail in
            if case .points = rateDetail.amount { return true }
            return false
        }
    }

    var hasFifthNightFreePromotion: Bool {
        rateDetailsPerItem.contains(where: \.isFifthNightFree)
    }

    var shouldAlertForFNARedemption: Bool {
        arePointsOnlyNights && hasFifthNightFreePromotion
    }

    var totalPerRoom: Amount? {
        let cartItems: [ItemGroup.Item] = itemGroups.first?.items ?? []
        return cartItems.count > 1 ? cartItems.first?.totalAmount : nil
    }

    var numOfItems: Int {
        itemGroups.first?.items.count ?? 0
    }
    
    var rateDetailsPerItem: [CommerceCart.ItemGroup.Item.RateDetail] {
        itemGroups.first?.items.first?.rateDetails ?? []
    }
    
    var feeDetailsPerItem: [CommerceCart.ItemGroup.Item.FeeDetail] {
        itemGroups.first?.items.first?.feeDetails ?? []
    }
    
//    // sum of fees with same code
//    var feesByCode: [String?: FeeDetail] {
//        let feeDetails: [FeeDetail] = cartItems.flatMap { $0.feeDetails }
//        
//        var sumDictionary: [String?: FeeDetail] = [:]
//        
//        for item in feeDetails {
//            // If code exists, add to existing sum; otherwise, set initial value
//            if let feeDetail = sumDictionary[item.code] {
//                sumDictionary[item.code] = FeeDetail(
//                    code: feeDetail.code,
//                    description: feeDetail.description,
//                    amount: RatePrice(
//                        amount: feeDetail.amount.amount + item.amount.amount,
//                        currency: feeDetail.amount.currency
//                    )
//                )
//            }
//        }
//        
//        return sumDictionary
//    }
}

extension CommerceCart {
    var pointsBeforeDiscount: Int? {
        guard let pointsAfterDiscount = totalAmount.totalPointsUsed?.toInt(),
              let item = itemGroups.first?.items.first
        else { return nil }

        let totalDiscounts = item.rateDetails.reduce(0) { partialResult, rateDetail in
            if let fnaDiscount = rateDetail.discount,
               rateDetail.fnaTopOffPoints != nil {
                return partialResult + fnaDiscount
            }
            if let fifthNightDiscount = rateDetail.fifthNightFreeOriginalPoints {
                return partialResult + fifthNightDiscount
            }
            return partialResult
        }
        
        guard totalDiscounts > 0 else { return nil }
        return pointsAfterDiscount + totalDiscounts
    }
}

extension CommerceCart.Amount {
    func displayedAmount(withCurrencySymbol: Bool = false) -> String? {
        switch self {
        case .cash(let price):
            return price.toDisplayedText(withCurrencySymbol: withCurrencySymbol)
        case .points(let points):
            return points.toDisplayedText()
        case .mixed(let price, let points):
            return price.toDisplayedText(withCurrencySymbol: withCurrencySymbol) + " + " + points.toDisplayedText()
        }
    }

    var displayedCashOfMixedRate: String? {
        switch self {
        case .mixed(let price, _):
            return price.toDisplayedText()
        default:
            return nil
        }
    }
    var displayedPointsOfMixedRate: String? {
        switch self {
        case .mixed(_, let points):
            return points.toDisplayedText()
        default:
            return nil
        }
    }
    
    var cash: RatePrice? {
        if case .cash (let price) = self {
            return price
        } else {
            return nil
        }
    }
    
    var points: Int? {
        if case .points (let points) = self {
            return points
        } else {
            return nil
        }
    }
    
    var isMixed: Bool {
        if case .mixed = self {
            return true
        }
        return false
    }
    
    var totalCashUsed: String? {
        if case .cash (let price) = self {
            return String(price.amount)
        } else if case .mixed(let price, _) = self {
            return String(price.amount)
        } else {
            return nil
        }
    }
    
    var totalCash: Double {
        if case .cash(let price) = self {
            return price.amount
        } else if case .mixed(let price, _) = self {
            return price.amount
        } else {
            return 0
        }
    }
    
    var totalPointsUsed: String? {
        if case .points(let points) = self {
            return String(points)
        } else if case .mixed(_, let points) = self {
            return String(points)
        } else {
            return nil
        }
    }
    
    var isCashOnly: Bool {
        switch self {
        case .cash: true
        default: false
        }
    }
}

extension CommerceCart {
    static var mockData: CommerceCart {
        .init(
            id: "",
            totalAmount: .cash(.init(amount: 123.45, currency: "CNY")),
            subTotal: nil,
            taxes: nil,
            fees: nil,
            itemGroups: [],
            roomAddOns: [],
            eligibleFNAs: [],
            acceptedPaymentMethods: [],
            pointsRequiredToRedeem: 0
        )
    }
}

extension CommerceCart {
    var asPayment: Bool {
        if let paymentMethod = acceptedPaymentMethods.first { $0.typeCode != nil } {
            return paymentMethod.asPayment ?? false
        }
        
        return false
    }
}
