//
//  Rate.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/11.
//

import Foundation
import Common

struct Rate: Sendable, Hashable, Identifiable {
    let id: String
    let name: String
    let description: String?
    let payment: Payment?
    let freeCancellationUntil: Date?
    let category: String
    let clusterCode: String?
    let ratePlanCode: String?
    let isMememberOnly: Bool
    var details: [Detail]?
    var qualifiedRateRestriction: QualifiedRateRestriction?
    let sourceOfRate: SourceOfRate?

    enum SourceOfRate: String, Hashable, Sendable {
        case acrs = "ACRS"
        case dsp = "DSP"
        case marsha = "MARSHA"
    }

    init(
        id: String,
        name: String,
        description: String?,
        payment: Payment?,
        freeCancellationUntil: Date?,
        category: String,
        clusterCode: String?,
        ratePlanCode: String?,
        isMememberOnly: Bool,
        details: [Detail]? = nil,
        qualifiedRateRestriction: QualifiedRateRestriction? = nil,
        sourceOfRate: SourceOfRate? = nil
    ) {
        self.id = id
        self.name = name
        self.description = description
        self.payment = payment
        self.freeCancellationUntil = freeCancellationUntil
        self.category = category
        self.clusterCode = clusterCode
        self.ratePlanCode = ratePlanCode
        self.isMememberOnly = isMememberOnly
        self.details = details
        self.qualifiedRateRestriction = qualifiedRateRestriction
        self.sourceOfRate = sourceOfRate
    }

    var categoryCode: Rate.CategoryCode? {
        CategoryCode(rawValue: category.lowercased())
    }
    
    var isStandardRate: Bool {
        return categoryCode == .standard || categoryCode == .redemption
    }

    var isRedemptionRate: Bool {
        switch payment {
        case .points:
            return true
        default:
            return false
        }
    }

    var marketCode: String? {
        details?.first?.marketCode
    }
    
    var ratePlanTypeCode: String? {
        details?.first?.ratePlanTypeCode
    }
    
    // Rough implementation for help checking FNA availability.
    // Consider extending `ratePlanTypeCode` to a full enum in the future if necessary.
    var isPointsWithUpgradeRate: Bool {
        ratePlanTypeCode == "32.RPT"
    }
    
    var isBookingWithPoints: Bool {
        switch payment {
        case .points, .mixed:
            return true
        default:
            return false
        }
    }

    func isOfferRate(matching clusterCode: String) -> Bool {
        guard !clusterCode.isEmpty,
              let rateClusterCode = self.clusterCode,
              !rateClusterCode.isEmpty else {
            return false
        }
        return rateClusterCode.lowercased() == clusterCode.lowercased()
    }

    enum Payment: Hashable {
        case cash(Cash)
        case points(Points)
        case mixed(Mixed)
        
        struct Cash: Hashable {
            let pricePerRoomNight: RatePrice                  // subtotal + mandatory fees
            let totalPricePerRoomNight: RatePrice             // subtotal + mandatory fees + taxes/fee
            let subtotalPlusMandatoryFeesForStay: RatePrice?  // pricePerRoomNight * roomCount
            let totalPriceForStay: RatePrice?                 // totalPricePerRoomNight * roomCount (grandTotal)

            init(
                pricePerRoomNight: RatePrice,
                totalPricePerRoomNight: RatePrice,
                subtotalPlusMandatoryFeesForStay: RatePrice? = nil,
                totalPriceForStay: RatePrice? = nil
            ) {
                self.pricePerRoomNight = pricePerRoomNight
                self.totalPricePerRoomNight = totalPricePerRoomNight
                self.subtotalPlusMandatoryFeesForStay = subtotalPlusMandatoryFeesForStay
                self.totalPriceForStay = totalPriceForStay
            }
        }
        
        struct Points: Hashable {
            let pointsPerStay: RatePoints
        }
        
        struct Mixed: Hashable {
            let pricePerRoomNight: RatePrice
            let totalPricePerRoomNight: RatePrice
            let pointsPerStay: RatePoints // points for all nights
        }
    }
    
    struct Detail: Hashable {
        let startDate: String
        let isFreeNight: Bool
        let marketCode: String?
        let ratePlanTypeCode: String?
    }
    
    struct QualifiedRateRestriction: Hashable {
        enum RestrictedType: String {
            case corporate = "CORPORATE"
            case explore = "EXPLORE"
        }
        let guestAltCustIdPresentedInd: Bool
        let guestAuthorizedInd: Bool
        let rateRestrictedInd: Bool
        let restrictedRateType: RestrictedType
        let rrvServiceAvailableInd: Bool
        
        var isExploreRate: Bool {
            restrictedRateType == .explore
        }
        
        var needsQRVAuth: Bool {
            rrvServiceAvailableInd && rateRestrictedInd && !guestAuthorizedInd
        }
    }
}

extension Rate.Payment {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        switch self {
        case .cash(let cash):
                .cash(cash.exchange(to: targetCurrency, with: currencyExchanger))
        case .points(let points):
                .points(points)
        case .mixed(let mixed):
                .mixed(mixed.exchange(to: targetCurrency, with: currencyExchanger))
        }
    }
}

extension Rate.Payment.Cash {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        Rate.Payment.Cash(
            pricePerRoomNight: pricePerRoomNight.exchange(to: targetCurrency, with: currencyExchanger),
            totalPricePerRoomNight: totalPricePerRoomNight.exchange(to: targetCurrency, with: currencyExchanger),
            subtotalPlusMandatoryFeesForStay: subtotalPlusMandatoryFeesForStay?.exchange(to: targetCurrency, with: currencyExchanger),
            totalPriceForStay: totalPriceForStay?.exchange(to: targetCurrency, with: currencyExchanger)
        )
    }
}

extension Rate.Payment.Mixed {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        Rate.Payment.Mixed(
            pricePerRoomNight: pricePerRoomNight.exchange(to: targetCurrency, with: currencyExchanger),
            totalPricePerRoomNight: totalPricePerRoomNight.exchange(to: targetCurrency, with: currencyExchanger),
            pointsPerStay: pointsPerStay
        )
    }
}

extension Rate {
    var cash: Rate.Payment.Cash? {
        if case .cash (let cashRate) = payment {
            return cashRate
        } else {
            return nil
        }
    }
    
    var points: Rate.Payment.Points? {
        if case .points(let pointRate) = payment {
            return pointRate
        } else {
            return nil
        }
    }
    
    var mixed: Rate.Payment.Mixed? {
        if case .mixed(let mixedRate) = payment {
            return .init(
                pricePerRoomNight: mixedRate.pricePerRoomNight,
                totalPricePerRoomNight: mixedRate.totalPricePerRoomNight,
                pointsPerStay: mixedRate.pointsPerStay
            )
        }
        return nil
    }

    var needPoints: Bool {
        guard case .cash = payment else {
                return true
        }
        return false
    }

    func comparableCashAmount(includeTaxAndFees: Bool) -> Double? {
        switch payment {
        case .cash(let cash):
            let price = includeTaxAndFees ? cash.totalPricePerRoomNight : cash.pricePerRoomNight
            return price.amount
        case .mixed(let mixed):
            let price = includeTaxAndFees ? mixed.totalPricePerRoomNight : mixed.pricePerRoomNight
            return price.amount
        case .points, .none:
            return nil
        }
    }
}

struct RatePrice: Sendable, Hashable {
    var amount: Double
    var currency: String
}

extension RatePrice {
    func exchange(to targetCurrency: String, with currencyExchanger: Currency.Exchanger) -> Self {
        currencyExchanger.exchange(amount: amount, fromCode: currency, toCode: targetCurrency).map {
            RatePrice(
                amount: $0,
                currency: targetCurrency
            )
        } ?? RatePrice(amount: amount, currency: currency)
    }
}

extension RatePrice {
    func toDisplayedText(withDecimal: Bool = true, withCurrencySymbol: Bool = false) -> String {
        let numberFormatter = NumberFormatter()
        numberFormatter.numberStyle = .decimal
        numberFormatter.minimumFractionDigits = withDecimal ? 2 : 0
        numberFormatter.maximumFractionDigits = withDecimal ? 2 : 0
        let amountInString: String = numberFormatter.string(from: NSNumber(value: amount)) ?? ""

        if !withCurrencySymbol {
            return amountInString + " " + currency
        }
        
        if let convertedCurrency = Currency(rawValue: currency) {
            return convertedCurrency.symbol + amountInString + " " + currency
        }
        
        return ""
    }

    static var `default`: Self {
        .init(amount: 0, currency: "CNY")
    }
}

struct RatePoints: Hashable {
    let freeNights: Int?
    let points: Int
}

extension Rate {
    enum CategoryCode: String {
        case standard = "standard"
        case standardrates = "standardrates"
        case prepay = "prepay"
        case packages = "packages"
        case special = "special"
        case exclusive = "exclusive"
        case redemption = "redemption"
        case group = "group"
        case corp = "corp"
    }
}

enum ClusterCode: String {
    case points = "MW1"
    case mrm = "MRM"
    case pointsSavers = "P17"
    case cashAndPoints = "39E"
    case mrw = "MRW"
    case aaa = "AAA"
    case gov = "GOV"
    case senior = "S9R"
}

extension Rate {
    enum RateType: String, CaseIterable {
        case offers = "Offers"
        case group = "Group Rate"
        case standard = "Standard"
        case pointsAndMore = "Points and More"
        case special = "Special"
        case prepaid = "Prepaid"
        case package = "Package"
        
        var localized: String {
            switch self {
            case .group:
                LocalizedStringResource.groupRate.toString()
            case .standard:
                LocalizedStringResource.standard.toString()
            case .offers:
                LocalizedStringResource.offers.toString()
            case .pointsAndMore:
                LocalizedStringResource.pointsAndMore.toString()
            case .special:
                LocalizedStringResource.special.toString()
            case .prepaid:
                LocalizedStringResource.prepaid.toString()
            case .package:
                LocalizedStringResource.package.toString()
            }
        }
    }

    static func displayOrder(
        groupedRates: [RateType: [Rate]],
        includeTaxAndFees: Bool,
        searchingWithPoints: Bool,
        searchingWithSpecialRates: Bool
    ) -> [RateType] {
        var ordered = RateType.allCases

        // Special rates are repositioned only when the user searched with a special-rate filter
        // and the current room actually has a comparable special-rate cash price.
        if searchingWithSpecialRates,
           groupedRates[.special]?.isEmpty == false,
           let specialMin = groupedRates[.special]?.lowestComparableCashAmount(includeTaxAndFees: includeTaxAndFees),
           let specialIndex = ordered.firstIndex(of: .special) {
            ordered.remove(at: specialIndex)
            
            // Insert the special-rate section before the first section whose lowest comparable cash price is higher;
            // if none are higher, keep special rates after the cheaper groups.
            let insertIndex = ordered.firstIndex(where: { type in
                guard let groupMin = groupedRates[type]?.lowestComparableCashAmount(includeTaxAndFees: includeTaxAndFees) else {
                    return false
                }
                return groupMin > specialMin
            }) ?? ordered.endIndex
            
            ordered.insert(.special, at: insertIndex)
        }
        
        // Points searches should prioritize the points section before any cash-rate sections besides the offer rate.
        if searchingWithPoints, let pointsIndex = ordered.firstIndex(of: .pointsAndMore) {
            ordered.remove(at: pointsIndex)
            ordered.insert(.pointsAndMore, at: 0)
        }

        // offer rate should always on the top.
        if groupedRates[.offers]?.isEmpty == false,
           let offerIndex = ordered.firstIndex(of: .offers) {
            ordered.remove(at: offerIndex)
            ordered.insert(.offers, at: 0)
        }
        
        return ordered
    }
}

extension Rate {
    /// Matches Global `Array.removeDuplicateRates()` identity for a product within a room group.
    func duplicateRemovalKey(roomDescription: String) -> String {
        let priceValue: Decimal
        switch payment {
        case .cash(let cash):
            priceValue = Decimal(cash.pricePerRoomNight.amount)
        case .points(let points):
            priceValue = Decimal(points.pointsPerStay.points)
        case .mixed(let mixed):
            priceValue = Decimal(mixed.pricePerRoomNight.amount) + Decimal(mixed.pointsPerStay.points)
        case .none:
            priceValue = 0
        }
        return roomDescription + name + "\(priceValue)"
    }
}

extension Array where Element == Rate {
    /// Removes duplicate rates within a room, matching Global `MRTProduct.removeDuplicateRates()`.
    func removeDuplicateRates(roomDescription: String = "") -> [Rate] {
        var seenKeys = Set<String>()
        return filter { rate in
            seenKeys.insert(rate.duplicateRemovalKey(roomDescription: roomDescription)).inserted
        }
    }

    /// Filters out non-member standard or prepaid rates when a member rate exists in that category.
    /// Matches Global `MRTProduct.filterPrepaidStandardNonMemberRate`.
    func filterPrepaidStandardNonMemberRates() -> [Rate] {
        let hasMemberStandard = contains {
            $0.isMememberOnly && [.standard, .standardrates].contains($0.categoryCode)
        }
        let hasMemberPrepay = contains {
            $0.isMememberOnly && $0.categoryCode == .prepay
        }

        return filter { rate in
            if hasMemberStandard,
               !rate.isMememberOnly,
               [.standard, .standardrates].contains(rate.categoryCode) {
                return false
            }
            if hasMemberPrepay,
               !rate.isMememberOnly,
               rate.categoryCode == .prepay {
                return false
            }
            return true
        }
    }

    func filterDuplicateMarketCodes() -> [Rate] {
        var seenMarketCodes = Set<String>()
        return filter { rate in
            guard let marketCode = rate.marketCode else { return true }
            return seenMarketCodes.insert(marketCode).inserted
        }
    }

    func lowestComparableCashAmount(includeTaxAndFees: Bool) -> Double? {
        compactMap { $0.comparableCashAmount(includeTaxAndFees: includeTaxAndFees) }.min()
    }
    
    func sortedByComparableCashAmount(includeTaxAndFees: Bool) -> [Rate] {
        sorted {
            ($0.comparableCashAmount(includeTaxAndFees: includeTaxAndFees) ?? .infinity)
            < ($1.comparableCashAmount(includeTaxAndFees: includeTaxAndFees) ?? .infinity)
        }
    }

    var lowestCash: Rate.Payment.Cash? {
        sorted {
            $0.cash?.pricePerRoomNight.amount ?? .infinity < $1.cash?.pricePerRoomNight.amount ?? .infinity
        }
        .first?.cash
    }

    var lowestPoints: Rate.Payment.Points? {
        sorted {
            $0.points?.pointsPerStay.points ?? .max < $1.points?.pointsPerStay.points ?? .max
        }
        .first?.points
    }

    var lowestMixed: Rate.Payment.Mixed? {
        sorted {
            $0.mixed?.pricePerRoomNight.amount ?? .infinity < $1.mixed?.pricePerRoomNight.amount ?? .infinity
        }
        .first?.mixed
    }
}
