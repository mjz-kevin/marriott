//
//  RoomCardPriceSummary.swift
//  MarriottBooking
//
//  Shared pricing for legacy and one-page room cards.
//

import Common
import CommonData
import Foundation

struct RoomCardPriceSummary: Sendable {
    struct CashLine: Sendable {
        let price: RatePrice
        let unitLabel: String
    }

    struct PointsLine: Sendable {
        let points: RatePoints
        let showsStartingFromSuffix: Bool
    }

    struct MixedCombinedLine: Sendable {
        let cash: RatePrice
        let points: RatePoints
        let unitLabel: String
    }

    enum PrimaryPresentation: Sendable {
        case cash(CashLine)
        case points(PointsLine)
        /// Points on first line, cash on second (searching with points + cash available).
        case pointsThenCash(points: PointsLine, cash: CashLine)
        /// Combined ¥X+Y format (mixed payment).
        case mixedCombined(MixedCombinedLine)
    }

    let primary: PrimaryPresentation?
    let totalPrice: RatePrice?
    let totalPriceLabel: String
    let showsTaxesAndFeesIncluded: Bool
    let showsOfferRateLabel: Bool
    let specialRateBanner: SpecialRateAvailabilityBanner?
    let isMBOPRoomWithOffer: Bool

    static func make(
        room: Room,
        searchCriteria: SearchCriteria,
        filterMode: RoomListOfferScope,
        shouldIncludeTaxesAndFees: Bool,
        mbopInfo: (title: String, clusterCode: String)?,
        isMBOPFlow: Bool,
        currencyExchanger: Currency.Exchanger?
    ) -> RoomCardPriceSummary {
        let offerClusterCode = mbopInfo?.clusterCode ?? ""
        let isMBOPRoomWithOffer = isMBOPFlow && room.hasOfferRate(matching: offerClusterCode)

        let mbopRates = room.displayRates(matchingOfferClusterCode: offerClusterCode)
        let displayRates: [Rate] = {
            guard isMBOPFlow else { return room.rates }
            return filterMode == .validOffers ? mbopRates : room.rates
        }()

        let pointsDisplayRates: [Rate] = {
            guard searchCriteria.isSearchingWithPoints else { return displayRates }
            let ratesForPoints = filterMode == .validOffers ? mbopRates : room.rates
            let pointsRates = ratesForPoints.filter(\.isBookingWithPoints)
            return pointsRates.isEmpty ? displayRates : pointsRates
        }()

        let cashRateCount = displayRates.filter { if case .cash = $0.payment { return true }; return false }.count
        let purePointsRateCount = pointsDisplayRates.filter { if case .points = $0.payment { return true }; return false }.count
        let mixedRateCount = pointsDisplayRates.filter { if case .mixed = $0.payment { return true }; return false }.count

        let lowestCash = displayRates.lowestCash
        let lowestPoints = pointsDisplayRates.lowestPoints
        let lowestMixed = pointsDisplayRates.lowestMixed

        let hasLowestPoints = lowestPoints?.pointsPerStay.points != nil
        let hasLowestCash = lowestCash?.pricePerRoomNight.amount != nil
        let hasLowestMixed = lowestMixed?.pricePerRoomNight.amount != nil

        let roomsCount = searchCriteria.roomsAndGuests.roomsCount
        let lengthOfStay = Self.lengthOfStay(searchCriteria: searchCriteria)

        let cashRatePrice = Self.exchangedCashPrice(
            from: lowestCash,
            includeTaxes: shouldIncludeTaxesAndFees,
            searchCriteria: searchCriteria,
            currencyExchanger: currencyExchanger
        )

        let mixedCashRatePrice = Self.exchangedMixedPrice(
            from: lowestMixed,
            includeTaxes: shouldIncludeTaxesAndFees,
            searchCriteria: searchCriteria,
            currencyExchanger: currencyExchanger
        )

        let shouldShowTotalPrice =
            (roomsCount > 1 || lengthOfStay > 1) && hasLowestCash && !hasLowestMixed

        let cashRateTotalPrice: RatePrice? = {
            guard shouldShowTotalPrice,
                  let totalPrice = (shouldIncludeTaxesAndFees
                                    ? lowestCash?.totalPriceForStay
                                    : lowestCash?.subtotalPlusMandatoryFeesForStay)
            else { return nil }
            return Self.exchange(totalPrice, searchCriteria: searchCriteria, currencyExchanger: currencyExchanger, floorToInt: true)
        }()

        let primary: PrimaryPresentation? = {
            if hasLowestMixed, let cash = mixedCashRatePrice, let points = lowestMixed?.pointsPerStay {
                return .mixedCombined(
                    .init(
                        cash: cash,
                        points: points,
                        unitLabel: Self.cashAndPointsUnitLabel(
                            currency: cash.currency,
                            showsStartingFromSuffix: mixedRateCount > 1
                        )
                    )
                )
            }
            if hasLowestPoints, let points = lowestPoints?.pointsPerStay {
                if let cash = cashRatePrice {
                    return .pointsThenCash(
                        points: .init(points: points, showsStartingFromSuffix: purePointsRateCount > 1),
                        cash: .init(
                            price: cash,
                            unitLabel: Self.averageRoomNightLabel(
                                currency: cash.currency,
                                roomsCount: roomsCount,
                                showsStartingFromSuffix: cashRateCount > 1
                            )
                        )
                    )
                }
                return .points(.init(points: points, showsStartingFromSuffix: purePointsRateCount > 1))
            }
            if hasLowestCash, let cash = cashRatePrice {
                return .cash(
                    .init(
                        price: cash,
                        unitLabel: Self.averageRoomNightLabel(
                            currency: cash.currency,
                            roomsCount: roomsCount,
                            showsStartingFromSuffix: cashRateCount > 1
                        )
                    )
                )
            }
            return nil
        }()

        let specialRateBanner = room.specialRateAvailabilityBanner(
            searchCriteria: searchCriteria,
            filterMode: filterMode,
            mbopInfo: mbopInfo
        )

        return RoomCardPriceSummary(
            primary: primary,
            totalPrice: cashRateTotalPrice,
            totalPriceLabel: Self.totalPriceLabel(
                roomsCount: roomsCount,
                lengthOfStay: lengthOfStay,
                includeTaxes: shouldIncludeTaxesAndFees
            ),
            showsTaxesAndFeesIncluded: shouldIncludeTaxesAndFees
                && cashRateTotalPrice == nil
                && (hasLowestCash || hasLowestMixed),
            showsOfferRateLabel: isMBOPRoomWithOffer,
            specialRateBanner: specialRateBanner,
            isMBOPRoomWithOffer: isMBOPRoomWithOffer
        )
    }

    /// Taxes caption under price when there is no multi-night/room total line (design: `包含税费`).
    var shouldShowTaxesIncludedCaption: Bool {
        showsTaxesAndFeesIncluded
    }

    private static func averageRoomNightLabel(
        currency: String,
        roomsCount: Int,
        showsStartingFromSuffix: Bool
    ) -> String {
        if roomsCount > 1 {
            return showsStartingFromSuffix
                ? LocalizedStringResource.pricePerRoomNightFrom(currency).toString()
                : LocalizedStringResource.pricePerRoomNight(currency).toString()
        }
        return showsStartingFromSuffix
            ? LocalizedStringResource.pricePerNightFrom(currency).toString()
            : LocalizedStringResource.pricePerNight(currency).toString()
    }

    private static func cashAndPointsUnitLabel(currency: String, showsStartingFromSuffix: Bool) -> String {
        let base = LocalizedStringResource.cashAndPointsPerStay(currency).toString()
        guard showsStartingFromSuffix else { return base }
        return base + LocalizedStringResource.fromPriceSuffix.toString()
    }

    private static func lengthOfStay(searchCriteria: SearchCriteria) -> Int {
        guard let checkInDate = searchCriteria.checkInDate,
              let checkOutDate = searchCriteria.checkOutDate else {
            return 1
        }
        let calendar = Calendar.current
        let checkInStart = calendar.startOfDay(for: checkInDate)
        let checkOutStart = calendar.startOfDay(for: checkOutDate)
        return calendar.dateComponents([.day], from: checkInStart, to: checkOutStart).day ?? 1
    }

    private static func exchangedCashPrice(
        from lowestCash: Rate.Payment.Cash?,
        includeTaxes: Bool,
        searchCriteria: SearchCriteria,
        currencyExchanger: Currency.Exchanger?
    ) -> RatePrice? {
        guard let lowestCash else { return nil }
        let price = includeTaxes ? lowestCash.totalPricePerRoomNight : lowestCash.pricePerRoomNight
        return exchange(
            RatePrice(amount: price.amount, currency: price.currency),
            searchCriteria: searchCriteria,
            currencyExchanger: currencyExchanger,
            floorToInt: true
        )
    }

    private static func exchangedMixedPrice(
        from lowestMixed: Rate.Payment.Mixed?,
        includeTaxes: Bool,
        searchCriteria: SearchCriteria,
        currencyExchanger: Currency.Exchanger?
    ) -> RatePrice? {
        guard let lowestMixed else { return nil }
        let price = includeTaxes ? lowestMixed.totalPricePerRoomNight : lowestMixed.pricePerRoomNight
        return exchange(
            RatePrice(amount: price.amount, currency: price.currency),
            searchCriteria: searchCriteria,
            currencyExchanger: currencyExchanger,
            floorToInt: false
        )
    }

    private static func exchange(
        _ price: RatePrice,
        searchCriteria: SearchCriteria,
        currencyExchanger: Currency.Exchanger?,
        floorToInt: Bool
    ) -> RatePrice {
        if let currencyExchanger,
           let targetCurrency = searchCriteria.currency,
           let exchangedAmount = currencyExchanger.exchange(
            amount: price.amount,
            fromCode: price.currency,
            toCode: targetCurrency
           ) {
            let floored = floorToInt ? floor(exchangedAmount) : exchangedAmount
            return .init(amount: floored, currency: targetCurrency)
        }
        let amount = floorToInt ? floor(price.amount) : price.amount
        return .init(amount: amount, currency: price.currency)
    }

    private static func totalPriceLabel(roomsCount: Int, lengthOfStay: Int, includeTaxes: Bool) -> String {
        switch (roomsCount > 1, lengthOfStay > 1, includeTaxes) {
        case (true, true, true):
            return LocalizedStringResource.totalPriceRoomsNightsTaxInclusive(roomsCount, lengthOfStay).toString()
        case (true, true, false):
            return LocalizedStringResource.totalPriceRoomsNights(roomsCount, lengthOfStay).toString()
        case (true, false, true):
            return LocalizedStringResource.totalPriceRoomsTaxInclusive(roomsCount).toString()
        case (true, false, false):
            return LocalizedStringResource.totalPriceRooms(roomsCount).toString()
        case (false, true, true):
            return LocalizedStringResource.totalPriceNightsTaxInclusive(lengthOfStay).toString()
        case (false, true, false):
            return LocalizedStringResource.totalPriceNights(lengthOfStay).toString()
        case (false, false, _):
            return ""
        }
    }
}
