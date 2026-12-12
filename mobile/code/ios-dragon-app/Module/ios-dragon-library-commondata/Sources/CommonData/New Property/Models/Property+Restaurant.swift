//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 2/14/25.
//

import Foundation
import UXL

extension Property {
    public struct Restaurant: Codable, Equatable, Sendable, Identifiable, Hashable {
        public let id: String
        public let name: String
        public let productId: String
        public let desc: String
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
        public let operatingHours: OperatingHours
        public let contactInformation: Contact?
        public let images: [Image]
        
        public init(id: String, name: String, productId: String, desc: String, sittingServedSummary: String?, distance: Double?, servesBreakfast: Bool, servesLunch: Bool, servesDinner: Bool, attireDescription: String?, cuisineDescription: String?, onProperty: Bool, featured: Bool, reservationRequired: Bool, url: String?, reservationUrl: String?, operatingHours: OperatingHours, contactInformation: Contact?, images: [Image]) {
            self.id = id
            self.name = name
            self.productId = productId
            self.desc = desc
            self.sittingServedSummary = sittingServedSummary
            self.distance = distance
            self.servesBreakfast = servesBreakfast
            self.servesLunch = servesLunch
            self.servesDinner = servesDinner
            self.attireDescription = attireDescription
            self.cuisineDescription = cuisineDescription
            self.onProperty = onProperty
            self.featured = featured
            self.reservationRequired = reservationRequired
            self.url = url
            self.reservationUrl = reservationUrl
            self.operatingHours = operatingHours
            self.contactInformation = contactInformation
            self.images = images
        }
    }
}

extension Property.Restaurant {
    public struct OperatingHours: Codable, Sendable, Equatable, Hashable {
        public struct Segment: Codable, Sendable, Equatable, Hashable {
            public let open: String
            public let close: String
            
            public init(open: String, close: String) {
                self.open = open
                self.close = close
            }
        }
        
        public let sunday: [Segment]
        public let monday: [Segment]
        public let tuesday: [Segment]
        public let wednesday: [Segment]
        public let thursday: [Segment]
        public let friday: [Segment]
        public let saturday: [Segment]
        
        public init(sunday: [Segment], monday: [Segment], tuesday: [Segment], wednesday: [Segment], thursday: [Segment], friday: [Segment], saturday: [Segment]) {
            self.sunday = sunday
            self.monday = monday
            self.tuesday = tuesday
            self.wednesday = wednesday
            self.thursday = thursday
            self.friday = friday
            self.saturday = saturday
        }
    }

    public struct Image: Codable, Sendable, Hashable, Equatable {
        public let title: String?
        public let alternateDescription: String?
        public let caption: String?
        public let marketingCaption: String?
        public let isPrimary: Bool
        public let url: String
        
        public init(title: String?, alternateDescription: String?, caption: String?, marketingCaption: String?, isPrimary: Bool, url: String) {
            self.title = title
            self.alternateDescription = alternateDescription
            self.caption = caption
            self.marketingCaption = marketingCaption
            self.isPrimary = isPrimary
            self.url = url
        }
    }
}
