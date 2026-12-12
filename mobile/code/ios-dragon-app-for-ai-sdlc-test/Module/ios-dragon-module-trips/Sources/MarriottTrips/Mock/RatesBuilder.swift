//
//  RatesBuilder.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import Foundation
import Common

enum RatesBuilder {

    enum RateType {
        case cash
        case points
        case cashAndPoints
        case pointsUpgrade
        case cashUpgrade
    }

    // MARK: - Public Methods

    static func buildRate(
        mode: RateType,
        startDate: LocalDate,
        nights: Int
    ) -> Room.Rate {
        switch mode {
        case .cash:
            return cashRate(startDate: startDate, nights: nights)
        case .points:
            return pointsRate(startDate: startDate, nights: nights)
        case .cashAndPoints:
            return cashAndPointsRate(startDate: startDate, nights: nights)
        case .pointsUpgrade:
            return pointsUpgradeRate(startDate: startDate, nights: nights)
        case .cashUpgrade:
            return cashUpgradeRate(startDate: startDate, nights: nights)
        }
    }

    static func buildRateDetails(
        mode: RateType,
        startDate: LocalDate,
        nights: Int
    ) -> [Room.RateDetail] {
        switch mode {
        case .cash:
            return cashRateDetails(startDate: startDate, nights: nights)
        case .points:
            return pointsRateDetails(startDate: startDate, nights: nights)
        case .cashAndPoints:
            return cashAndPointsRateDetails(startDate: startDate, nights: nights)
        case .pointsUpgrade:
            return pointsUpgradeRateDetails(startDate: startDate, nights: nights)
        case .cashUpgrade:
            return cashUpgradeRateDetails(startDate: startDate, nights: nights)
        }
    }

    static func fnaPointsRateDetails(startDate: LocalDate) -> [Room.RateDetail] {
        [
            Room.RateDetail(
                rateId: "MRYA",
                planType: Lookup<String>(code: "29.RPT", description: "Redemption"),
                amount: .points(
                    Room.PointsRate(
                        points: 13_000,
                        freeNightsPoints: 0
                    )
                ),
                date: startDate,
                isFreeNight: false,
                isRedemption: true,
                isFna: true,
                fnaTopOffPoints: 0
            ),
            Room.RateDetail(
                rateId: "MRYA",
                planType: Lookup<String>(code: "29.RPT", description: "Redemption"),
                amount: .points(
                    Room.PointsRate(
                        points: 11_500,
                        freeNightsPoints: 0
                    )
                ),
                date: startDate.adding(days: 1),
                isFreeNight: false,
                isRedemption: true,
                isFna: false,
                fnaTopOffPoints: 0
            ),
            Room.RateDetail(
                rateId: "MRYA",
                planType: Lookup<String>(code: "29.RPT", description: "Redemption"),
                amount: .points(
                    Room.PointsRate(
                        points: 12_000,
                        freeNightsPoints: 0
                    )
                ),
                date: startDate.adding(days: 2),
                isFreeNight: false,
                isRedemption: true,
                isFna: false,
                fnaTopOffPoints: 0
            ),
        ]
    }

    // MARK: - Rate Templates

    private static func cashRate(startDate: LocalDate, nights: Int) -> Room.Rate {
        let rateDetails = cashRateDetails(startDate: startDate, nights: nights)
        let totalAmount = calculateTotalCashAmount(from: rateDetails) ?? MonetaryAmount(minorUnits: 194700, decimalPlaces: 2, currencyCode: "USD")
        let averageNightlyRate = MonetaryAmount(
            minorUnits: totalAmount.minorUnits / nights,
            decimalPlaces: totalAmount.decimalPlaces,
            currencyCode: totalAmount.currencyCode
        )

        var rate = Room.Rate()
        rate.name = "Member Stay for Breakfast Rate"
        rate.description = "includes breakfast for 2 adults and 2 children under 12"
        rate.details = rateDetails
        rate.averageNightlyRate = averageNightlyRate
        return rate
    }

    private static func cashRateDetails(startDate: LocalDate, nights: Int) -> [Room.RateDetail] {
        let baseAmounts = [71400, 61600, 61700]

        let rateData = (0..<nights).map { dayIndex in
            let amountIndex = min(dayIndex, baseAmounts.count - 1)
            return (startDate.adding(days: dayIndex), baseAmounts[amountIndex])
        }

        return rateData.map { (date, amount) in
            Room.RateDetail(
                rateId: "MS1A",
                planType: Lookup<String>(code: "11.RPT", description: "Packages"),
                amount: .cash(
                    Room.CashRate(
                        amount: MonetaryAmount(
                            minorUnits: amount,
                            decimalPlaces: 2,
                            currencyCode: "USD"
                        )
                    )
                ),
                date: date,
                isFreeNight: false,
                isRedemption: false,
                isFna: false,
                fnaTopOffPoints: 0
            )
        }
    }

    private static func pointsRate(startDate: LocalDate, nights: Int) -> Room.Rate {
        let rateDetails = pointsRateDetails(startDate: startDate, nights: nights)

        var rate = Room.Rate()
        rate.name = "Redemption"
        rate.description = nil
        rate.details = rateDetails
        return rate
    }

    private static func pointsRateDetails(startDate: LocalDate, nights: Int) -> [Room.RateDetail] {
        let basePoints = [84000, 81000, 82000]

        let rateData = (0..<nights).map { dayIndex in
            let pointsIndex = min(dayIndex, basePoints.count - 1)
            return (startDate.adding(days: dayIndex), basePoints[pointsIndex])
        }

        return rateData.map { (date, points) in
            Room.RateDetail(
                rateId: "MRYC",
                planType: Lookup<String>(code: "29.RPT", description: "Regular Redemption Rates"),
                amount: .points(
                    Room.PointsRate(
                        points: points,
                        freeNightsPoints: 0
                    )
                ),
                date: date,
                isFreeNight: false,
                isRedemption: true,
                isFna: false,
                fnaTopOffPoints: 0
            )
        }
    }

    private static func cashAndPointsRate(startDate: LocalDate, nights: Int) -> Room.Rate {
        let rateDetails = cashAndPointsRateDetails(startDate: startDate, nights: nights)

        var rate = Room.Rate()
        rate.name = "Cash + Points"
        rate.description = "Redeem with a combination of cash and points"
        rate.details = rateDetails
        return rate
    }

    private static func cashAndPointsRateDetails(startDate: LocalDate, nights: Int) -> [Room.RateDetail] {
        let baseAmounts = [6500, 6500, 7000]
        let basePoints = [42000, 40500, 37500]

        let rateData = (0..<nights).map { dayIndex in
            let index = min(dayIndex, baseAmounts.count - 1)
            return (startDate.adding(days: dayIndex), baseAmounts[index], basePoints[index])
        }

        return rateData.map { (date, amount, points) in
            Room.RateDetail(
                rateId: "CPRD",
                planType: Lookup<String>(code: "30.RPT", description: "Cash and Points Rates"),
                amount: .cashAndPoints(
                    Room.CashAndPointsRate(
                        amount: MonetaryAmount(
                            minorUnits: amount,
                            decimalPlaces: 2,
                            currencyCode: "USD"
                        ),
                        points: points,
                        freeNightsPoints: nil
                    )
                ),
                date: date,
                isFreeNight: false,
                isRedemption: true,
                isFna: false,
                fnaTopOffPoints: 0
            )
        }
    }

    private static func pointsUpgradeRate(startDate: LocalDate, nights: Int) -> Room.Rate {
        let rateDetails = pointsUpgradeRateDetails(startDate: startDate, nights: nights)

        var rate = Room.Rate()
        rate.name = "Redemption with Points Upgrade"
        rate.description = nil
        rate.details = rateDetails
        return rate
    }

    private static func pointsUpgradeRateDetails(startDate: LocalDate, nights: Int) -> [Room.RateDetail] {
        let basePoints = [114000, 111000, 112000]

        let rateData = (0..<nights).map { dayIndex in
            let pointsIndex = min(dayIndex, basePoints.count - 1)
            return (startDate.adding(days: dayIndex), basePoints[pointsIndex])
        }

        return rateData.map { (date, points) in
            Room.RateDetail(
                rateId: "MPBF",
                planType: Lookup<String>(code: "32.RPT", description: "Points Upgrade Rates"),
                amount: .points(
                    Room.PointsRate(
                        points: points,
                        freeNightsPoints: 0
                    )
                ),
                date: date,
                isFreeNight: false,
                isRedemption: true,
                isFna: false,
                fnaTopOffPoints: 0
            )
        }
    }

    private static func cashUpgradeRate(startDate: LocalDate, nights: Int) -> Room.Rate {
        let rateDetails = cashUpgradeRateDetails(startDate: startDate, nights: nights)

        var rate = Room.Rate()
        rate.name = "Redemption with Cash Upgrade"
        rate.description = "includes see Rate details"
        rate.details = rateDetails
        return rate
    }

    private static func cashUpgradeRateDetails(startDate: LocalDate, nights: Int) -> [Room.RateDetail] {
        let baseAmounts = [13500, 13500, 17500]
        let basePoints = [84000, 81000, 82000]

        let rateData = (0..<nights).map { dayIndex in
            let index = min(dayIndex, baseAmounts.count - 1)
            return (startDate.adding(days: dayIndex), baseAmounts[index], basePoints[index])
        }

        return rateData.map { (date, amount, points) in
            Room.RateDetail(
                rateId: "MCBC",
                planType: Lookup<String>(code: "33.RPT", description: "Cash Upgrade Rates"),
                amount: .pointsPlusCashUpgrade(
                    Room.CashAndPointsRate(
                        amount: MonetaryAmount(
                            minorUnits: amount,
                            decimalPlaces: 2,
                            currencyCode: "USD"
                        ),
                        points: points,
                        freeNightsPoints: 0
                    )
                ),
                date: date,
                isFreeNight: false,
                isRedemption: true,
                isFna: false,
                fnaTopOffPoints: 0
            )
        }
    }

    // MARK: - Private Helper Methods

    private static func calculateTotalCashAmount(from rateDetails: [Room.RateDetail]) -> MonetaryAmount? {
        var totalMinorUnits = 0
        var currency: String?
        var decimalPlaces: Int?

        for rate in rateDetails {
            if case .cash(let cashRate) = rate.amount {
                totalMinorUnits += cashRate.amount.minorUnits
                currency = currency ?? cashRate.amount.currencyCode
                decimalPlaces = decimalPlaces ?? cashRate.amount.decimalPlaces
            }
        }

        guard let currency = currency, let decimalPlaces = decimalPlaces else { return nil }
        return MonetaryAmount(minorUnits: totalMinorUnits, decimalPlaces: decimalPlaces, currencyCode: currency)
    }

    private static func calculateTotalPoints(from rateDetails: [Room.RateDetail]) -> Int? {
        var totalPoints = 0

        for rate in rateDetails {
            if case .points(let pointsRate) = rate.amount {
                totalPoints += pointsRate.points
            } else if case .pointsPlusCashUpgrade(let cashAndPointsRate) = rate.amount {
                totalPoints += cashAndPointsRate.points
            }
        }

        return totalPoints > 0 ? totalPoints : nil
    }

    private static func calculateTotalCashAndPoints(from rateDetails: [Room.RateDetail]) -> (MonetaryAmount, Int)? {
        var totalMinorUnits = 0
        var totalPoints = 0
        var currency: String?
        var decimalPlaces: Int?

        for rate in rateDetails {
            if case .cashAndPoints(let cashAndPointsRate) = rate.amount {
                totalMinorUnits += cashAndPointsRate.amount.minorUnits
                totalPoints += cashAndPointsRate.points
                currency = currency ?? cashAndPointsRate.amount.currencyCode
                decimalPlaces = decimalPlaces ?? cashAndPointsRate.amount.decimalPlaces
            } else if case .pointsPlusCashUpgrade(let cashAndPointsRate) = rate.amount {
                totalMinorUnits += cashAndPointsRate.amount.minorUnits
                totalPoints += cashAndPointsRate.points
                currency = currency ?? cashAndPointsRate.amount.currencyCode
                decimalPlaces = decimalPlaces ?? cashAndPointsRate.amount.decimalPlaces
            }
        }

        guard let currency = currency, let decimalPlaces = decimalPlaces, totalPoints > 0 else { return nil }
        return (MonetaryAmount(minorUnits: totalMinorUnits, decimalPlaces: decimalPlaces, currencyCode: currency), totalPoints)
    }
}
