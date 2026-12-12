//
//  Rate.swift
//  CommonData
//
//  Created by Nobel on 2026/1/14.
//

import Foundation

public struct Rate: Codable, Hashable, Sendable {
    public enum Category: Codable, Hashable, Sendable {
        case standard
        case cluster(value: String, desc: String? = nil)
        
        public static let points = Self.cluster(value: "MRW")
        public static let seniorDiscount = Self.cluster(value: "S9R")
        public static let aaa = Self.cluster(value: "AAA")
        public static let governmentMilitary = Self.cluster(value: "GOV")
        
        public static func ==(lhs: Category, rhs: Category) -> Bool {
            switch (lhs, rhs) {
            case (.standard, .standard):
                true
            case (.cluster(let lv, _), .cluster(let rv, _)):
                lv == rv
            default:
                false
            }
        }
    }
    
    public struct Cash: Codable, Hashable, Sendable {
        public struct MonetaryAmount: Codable, Hashable, Sendable {
            public let amount: Decimal
            public let currency: String
            
            public init(amount: Decimal, currency: String) {
                self.amount = amount
                self.currency = currency
            }
        }
        
        public let net: MonetaryAmount
        public let total: MonetaryAmount
        
        public init(net: MonetaryAmount, total: MonetaryAmount) {
            self.net = net
            self.total = total
        }
    }
    
    public struct Points: Codable, Hashable, Sendable {
        public let amount: Int
        
        public init(amount: Int) {
            self.amount = amount
        }
    }
    
    public let category: Category
    
    public enum Mode: Codable, Hashable, Sendable {
        case cash(Cash)
        case points(Points)
    }
    public let mode: Mode?
    
    public enum Status: String, Codable, Hashable, Sendable, CaseIterable {
        case availableForSale = "AVAILABLEFORSALE"
        case success = "SUCCESS"
        case openingSoon = "OPENING_SOON"
        case callToBook = "CALL_TO_BOOK"
        case maxOccupancy = "MAX_OCCUPANCY"
        case closedDueToMaxOcc = "CLOSEDDUETOMAXOCC"
        case unavailable = "UNAVAILABLE"
        case notAvailable = "NOTAVAILABLE"
        case soldOut = "SOLD_OUT"
        case notBookable = "NOT_BOOKABLE"
        case larFailed = "LAR_FAILED"
        
        public var isAvaliable: Bool {
            [.availableForSale, .success].contains(self)
        }
    }
    public let status: Status
    
    public init(category: Category, mode: Mode?, status: Status) {
        self.category = category
        self.mode = mode
        self.status = status
    }
}

extension Rate.Category {
    public var value: String? {
        switch self {
        case .cluster(let value, _): return value
        default: return nil
        }
    }
    
    public var desc: String? {
        switch self {
        case .cluster(let value, let desc): return desc ?? value
        default: return nil
        }
    }
}

extension Rate.Cash {
    public static var mock: Self {
        .init(
            net: .init(amount: 2432, currency: "CNY"),
            total: .init(amount: 2634, currency: "CNY")
        )
    }
}

extension Rate.Points {
    public static var mock: Self {
        .init(amount: 99000)
    }
}

extension Rate {
    public static var mockCash: Self {
        .init(category: .standard, mode: .cash(.mock), status: .availableForSale)
    }
    
    public static var mockPoints: Self {
        .init(category: .points, mode: .points(.mock), status: .availableForSale)
    }
}

extension [Rate] {
    public func targetRate(isUsePoints: Bool) -> Rate? {
        if isUsePoints, let rate = allAvailablePointsRate.lowestPointsRate {
            return rate
        } else if let rate = allAvailableCashRate.lowestCashRate {
            return rate
        } else if isUsePoints, let rate = allPointsRate.sortedByStatus.lowestPointsRate {
            return rate
        } else if let rate = allCashRate.sortedByStatus.lowestCashRate {
            return rate
        } else {
            return nil
        }
    }
}

extension Rate {
    var cashAmount: Decimal {
        switch mode {
        case .cash(let cash): cash.total.amount
        default: 0
        }
    }
    
    var pointsAmount: Int {
        switch mode {
        case .points(let points): points.amount
        default: 0
        }
    }
}

extension [Rate] {
    public var allCashRate: [Rate] {
        filter {
            switch $0.category {
            case .points: false
            default: true
            }
        }
    }
    
    public var allPointsRate: [Rate] {
        filter {
            switch $0.category {
            case .points: true
            default: false
            }
        }
    }
    
    // Available means mode(cash or points) must have value
    public var allAvailableCashRate: [Rate] {
        filter {
            switch $0.category {
            case .points: false
            default: $0.mode != nil
            }
        }
    }
    
    public var allAvailablePointsRate: [Rate] {
        filter {
            switch $0.category {
            case .points: $0.mode != nil
            default: false
            }
        }
    }
    
    public var sortedByStatus: [Rate] {
        let order = Rate.Status.allCases
        return sorted { a, b in
            guard let indexA = order.firstIndex(of: a.status),
                  let indexB = order.firstIndex(of: b.status) else {
                return false
            }
            return indexA < indexB
        }
    }
    
    public var lowestCashRate: Rate? {
        allCashRate.min(by: { $0.cashAmount < $1.cashAmount })
    }
    
    public var lowestPointsRate: Rate? {
        allPointsRate.min(by: { $0.pointsAmount < $1.pointsAmount })
    }
    
    public var highestCashRate: Rate? {
        allCashRate.max(by: { $0.cashAmount < $1.cashAmount })
    }
    
    public var highestPointsRate: Rate? {
        allPointsRate.max(by: { $0.pointsAmount < $1.pointsAmount })
    }
    
    public var allCash: [Rate.Cash] {
        compactMap {
            switch $0.mode {
            case .cash(let cash): cash
            default: nil
            }
        }
    }
    
    public var allPoints: [Rate.Points] {
        compactMap {
            switch $0.mode {
            case .points(let points): points
            default: nil
            }
        }
    }
    
    public var lowestCash: Rate.Cash? {
        allCash.min(by: { $0.net.amount < $1.net.amount })
    }
    
    public var lowestPoints: Rate.Points? {
        allPoints.min(by: { $0.amount < $1.amount })
    }
    
    public var highestCash: Rate.Cash? {
        allCash.max(by: { $0.net.amount < $1.net.amount })
    }
    
    public var highestPoints: Rate.Points? {
        allPoints.max(by: { $0.amount < $1.amount })
    }
}

extension [Rate] {
    public var containDifferenctCurrency: Bool {
        Set(allCash.map(\.total.currency)).count > 1
    }
}
