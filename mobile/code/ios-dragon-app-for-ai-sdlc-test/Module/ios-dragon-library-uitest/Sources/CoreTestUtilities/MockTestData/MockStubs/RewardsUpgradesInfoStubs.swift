//
//  RewardsUpgradesInfoStubs.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/2/25.
//

import Foundation

public struct NightlyUpgrade {
    let count: Int
    let expirationDate: String

    public init(count: Int, expirationDate: String) {
        self.count = count
        self.expirationDate = expirationDate
    }

    public init(count: Int, expiresInDays days: Int) {
        self.count = count
        self.expirationDate = LoyaltyDateHelper.daysFromNow(days)
    }

    public init(count: Int, expiresInMonths months: Int) {
        self.count = count
        self.expirationDate = LoyaltyDateHelper.monthsFromNow(months)
    }

    var upgradeDetail: [String: Any] {
        return [
            "__typename": "NightlyUpgradeAwardDetail",
            "count": count,
            "expirationDate": expirationDate,
        ]
    }
}

public enum FreeNightType: String, CaseIterable {
    case banFreeNight = "BN25"
    case premierFreeNight = "43J"

    var description: String {
        switch self {
        case .banFreeNight:
            return "BAN Free Night Award 25k Pts"
        case .premierFreeNight:
            return "Premier Free Night Award - 25K"
        }
    }

    var award: [String: Any] {
        return [
            "__typename": "Lookup",
            "code": rawValue,
            "description": description,
            "label": NSNull(),
        ]
    }
}

public struct CertificatesDetail {
    let expirationDate: String
    let isCancellable: Bool
    let issueDate: String
    let numberOfNights: Int
    let points: Int
    let types: FreeNightType

    public init(
        expirationDate: String,
        isCancellable: Bool,
        issueDate: String,
        numberOfNights: Int,
        points: Int,
        types: FreeNightType
    ) {
        self.expirationDate = expirationDate
        self.isCancellable = isCancellable
        self.issueDate = issueDate
        self.numberOfNights = numberOfNights
        self.points = points
        self.types = types
    }

    public init(
        expiresInDays days: Int,
        isCancellable: Bool,
        issuedFrom: Int,
        numberOfNights: Int,
        points: Int,
        types: FreeNightType
    ) {
        self.expirationDate = LoyaltyDateHelper.daysFromNow(days)
        self.isCancellable = isCancellable
        self.issueDate = LoyaltyDateHelper.daysFromNow(-issuedFrom)
        self.numberOfNights = numberOfNights
        self.points = points
        self.types = types
    }

    var certificate: [String: Any] {
        return [
            "__typename": "LoyaltyCertificateEdge",
            "node": [
                "__typename": "LoyaltyCertificate",
                "awardType": types.award,
                "benefitKey": "12345678",
                "certificateKey": "87654321",
                "certificateNumber": "12345678",
                "expirationDate": expirationDate,
                "isCancellable": isCancellable,
                "issueDate": issueDate,
                "numberOfNights": numberOfNights,
                "points": points,
                "types": [
                    [
                        "__typename": "Lookup",
                        "code": "promotion",
                        "description": "Promotion",
                        "label": nil,
                    ]
                ],
            ],
        ]
    }
}

public extension NightlyUpgrade {

    static func none() -> [NightlyUpgrade] {
        return []
    }

    static func award(count: Int = 10, expiresInMonths: Int = 12)
        -> NightlyUpgrade
    {
        return NightlyUpgrade(count: count, expiresInMonths: expiresInMonths)
    }

    static func awardExpiring(count: Int = 10, expiringInDays: Int = 5)
        -> NightlyUpgrade
    {
        return NightlyUpgrade(count: count, expiresInDays: expiringInDays)
    }
}

public extension CertificatesDetail {
    static func none() -> [CertificatesDetail] {
        return []
    }
    
    static func freeNights(_ nights: Int = 2, expiringIn: Int = 30)
        -> CertificatesDetail
    {
        return CertificatesDetail(
            expiresInDays: expiringIn,
            isCancellable: false,
            issuedFrom: 30,
            numberOfNights: nights,
            points: 0,
            types: .banFreeNight
        )
    }
    
    static func freePremierNights(_ nights: Int = 2, expiringIn: Int = 60)
        -> CertificatesDetail
    {
        return CertificatesDetail(
            expiresInDays: expiringIn,
            isCancellable: false,
            issuedFrom: 30,
            numberOfNights: nights,
            points: 0,
            types: .premierFreeNight
        )
    }
    
}
