//
//  OffersSearch.swift
//  CommonData
//
//  Created by John Suarez on 9/24/25.
//

import Foundation

public struct OffersSearchOffer: Hashable, Sendable {
    public let id: String
    public let title: String
    public let offerCategory: String?
    public let bookingStartDate: Date
    public let bookingEndDate: Date
    public let numProperties: Int
    public let imageUrl: String?
}
