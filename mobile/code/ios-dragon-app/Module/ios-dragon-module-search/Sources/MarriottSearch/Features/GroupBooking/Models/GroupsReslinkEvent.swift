//
//  GroupsReslinkEvent.swift
//  MarriottSearch
//
//  Created by layne on 2026/9/20.
//

import Foundation

struct GroupsReslinkEvent: Equatable, Sendable {
    struct CustomLink: Equatable, Sendable, Identifiable {
        var id: String { url.absoluteString }
        let name: String
        let url: URL

        init(name: String, url: URL) {
            self.name = name
            self.url = url
        }
    }

    struct RateAmount: Equatable, Sendable {
        let currencyCode: String
        let amount: Int
        let decimalPlaces: Int

        var decimalAmount: Decimal {
            Decimal(amount) / pow(10, decimalPlaces)
        }
    }

    /// One list row per group block (same `propertyId` may appear multiple times).
    struct Property: Equatable, Sendable, Identifiable {
        let propertyId: String
        let blockId: String
        var id: String { "\(propertyId)-\(blockId)" }

        let name: String
        let bookingCodes: [String]
        let availableStartDate: Date?
        let availableEndDate: Date?
        let bookingEndDate: Date?
        let startingRate: RateAmount?
        let starRating: Double?
        let reviewCount: Int?
        let primaryImageURL: URL?
    }

    let id: String
    let name: String
    let description: String
    let startDate: Date
    let endDate: Date?
    let imageURLs: [URL]
    let customLinks: [CustomLink]
    let isActive: Bool
    let properties: [Property]
}
