//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 2/14/25.
//

import Foundation
import UXL

public struct PropertyRestaurant: Sendable, Identifiable, Hashable {
    public let id: String
    public let name: String
    public let productId: String
    public let description: String
    public let sittingServedSummary: String?
    public let distance: Double?
    public let servesBreakfast: Bool
    public let servesLunch: Bool
    public let servesDinner: Bool
    public let attireDescription: String?
    public let cuisineDescription: String?
    public let onProperty: Bool
    public let featured: Bool
    public let reservationRequired: Bool
    public let url: String?
    public let reservationUrl: String?
    public let operatingHours: PropertyRestaurant.OperatingHours
    public let contactInformation: AdditionalInformation.Contact?
    public let images: [RestaurantImage]
    
    public func hash(into hasher: inout Hasher) {
        hasher.combine(id)
        hasher.combine(name)
        hasher.combine(productId)
        hasher.combine(description)
        hasher.combine(sittingServedSummary)
        hasher.combine(distance)
        hasher.combine(servesBreakfast)
        hasher.combine(servesLunch)
        hasher.combine(servesDinner)
        hasher.combine(attireDescription)
        hasher.combine(cuisineDescription)
        hasher.combine(onProperty)
        hasher.combine(featured)
        hasher.combine(reservationRequired)
        hasher.combine(url)
        hasher.combine(reservationUrl)
        hasher.combine(operatingHours)
        hasher.combine(contactInformation)
        hasher.combine(images)
    }
}

public extension PropertyRestaurant {
    struct OperatingHours: Sendable, Hashable {
        public let sunday: [OperatingHourSegment]
        public let monday: [OperatingHourSegment]
        public let tuesday: [OperatingHourSegment]
        public let wednesday: [OperatingHourSegment]
        public let thursday: [OperatingHourSegment]
        public let friday: [OperatingHourSegment]
        public let saturday: [OperatingHourSegment]
    }
    
    struct OperatingHourSegment: Sendable, Hashable {
        public let open: String
        public let close: String
    }
    
    struct RestaurantImage: Sendable, Hashable {
        public let title: String?
        public let alternateDescription: String?
        public let caption: String?
        public let marketingCaption: String?
        public let isPrimary: Bool
        public let url: String
    }
}
