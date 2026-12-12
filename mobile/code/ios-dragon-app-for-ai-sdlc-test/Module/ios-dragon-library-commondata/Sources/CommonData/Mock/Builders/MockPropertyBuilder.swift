//
//  MockPropertyBuilder.swift
//  CommonData
//
//  Created by Paul Kim on 6/8/25.
//

import Foundation

extension MockProperty {
    
    /// A builder for creating mock PropertyData objects using method chaining.
    public struct Builder {
        
        // MARK: - Properties
        
        private var id: String?
        private var name: String?
        private var brandCode: String?
        private var brandName: String?
        private var reviewCount: Double?
        private var starRating: Double?
        private var contact: PropertyData.Contact?
        private var gmtOffset: String?
        private var currency: String?
        private var openingDate: String?
        private var participateRewards: Bool = false
        private var newProperty: Bool = false
        private var maxNumberInRooms: Int?
        private var latitude: Double?
        private var longitude: Double?
        private var mobileKeyEnabled: Bool = false
        private var bookable: Bool = false
        private var hasSpa: Bool = false
        private var hasGolf: Bool = false
        private var hasFitness: Bool = false
        private var isResort: Bool = false
        private var hasUniquePropertyLogo: Bool = false
        private var imagesByCategory: [PropertyImageCategory: [PropertyImage]] = [:]
        private var matchingSearchFacets: [String] = []
        private var descriptions: [Description] = []
        private var acceptedPaymentMethods: PropertyAcceptedPaymentMethods?
        
        // MARK: - Initialization

        public init() {}

        public init(from property: PropertyData) {
            self.id = property.id
            self.name = property.name
            self.brandCode = property.brandCode
            self.brandName = property.brandName
            self.reviewCount = property.reviewCount
            self.starRating = property.starRating
            self.contact = property.contact
            self.gmtOffset = property.gmtOffset
            self.currency = property.currency
            self.openingDate = property.openingDate
            self.participateRewards = property.participateRewards
            self.newProperty = property.newProperty
            self.maxNumberInRooms = property.maxNumberInRooms
            self.latitude = property.latitude
            self.longitude = property.longitude
            self.mobileKeyEnabled = property.mobileKeyEnabled
            self.bookable = property.bookable
            self.hasSpa = property.hasSpa
            self.hasGolf = property.hasGolf
            self.hasFitness = property.hasFitness
            self.isResort = property.isResort
            self.hasUniquePropertyLogo = property.hasUniquePropertyLogo
            self.imagesByCategory = property.imagesByCategory
            self.matchingSearchFacets = property.matchingSearchFacets
            self.descriptions = property.descriptions
            self.acceptedPaymentMethods = property.acceptedPaymentMethods
        }
        
        // MARK: - Basic Configuration
        
        public func property(id: String, name: String) -> Builder {
            var builder = self
            builder.id = id
            builder.name = name
            return builder
        }
        
        public func brand(code: String, name: String) -> Builder {
            var builder = self
            builder.brandCode = code
            builder.brandName = name
            return builder
        }
        
        // MARK: - Location Configuration
        
        public func contact(
            address: String,
            city: String,
            state: String,
            country: String,
            countryCode: String,
            postalCode: String,
            phones: [String]
        ) -> Builder {
            var builder = self
            builder.contact = PropertyData.Contact(
                address: address,
                city: city,
                stateProvince: state,
                countryCode: countryCode,
                country: country,
                postalCode: postalCode,
                phones: phones
            )
            return builder
        }
        
        // MARK: - Property Features
        
        public func spa(_ enabled: Bool) -> Builder {
            var builder = self
            builder.hasSpa = enabled
            return builder
        }
        
        public func golf(_ enabled: Bool) -> Builder {
            var builder = self
            builder.hasGolf = enabled
            return builder
        }
        
        public func fitness(_ enabled: Bool) -> Builder {
            var builder = self
            builder.hasFitness = enabled
            return builder
        }
        
        public func mobileKey(_ enabled: Bool) -> Builder {
            var builder = self
            builder.mobileKeyEnabled = enabled
            return builder
        }
        
        public func bookable(_ bookable: Bool) -> Builder {
            var builder = self
            builder.bookable = bookable
            return builder
        }
        
        public func timezone(gmtOffset: String) -> Builder {
            var builder = self
            builder.gmtOffset = gmtOffset
            return builder
        }
        
        public func currency(_ currency: String) -> Builder {
            var builder = self
            builder.currency = currency
            return builder
        }
        
        public func openingDate(_ openingDate: String) -> Builder {
            var builder = self
            builder.openingDate = openingDate
            return builder
        }

        public func participateRewards(_ participateRewards: Bool) -> Builder {
            var builder = self
            builder.participateRewards = participateRewards
            return builder
        }

        public func newProperty(_ newProperty: Bool) -> Builder {
            var builder = self
            builder.newProperty = newProperty
            return builder
        }
        
        public func maxNumberInRooms(_ maxNumberInRooms: Int?) -> Builder {
            var builder = self
            builder.maxNumberInRooms = maxNumberInRooms
            return builder
        }
        
        public func location(latitude: Double?, longitude: Double?) -> Builder {
            var builder = self
            builder.latitude = latitude
            builder.longitude = longitude
            return builder
        }
       
        // MARK: - Search Facets
        
        public func searchFacets(_ facets: [String]) -> Builder {
            var builder = self
            builder.matchingSearchFacets = facets
            return builder
        }
        
        // MARK: - Descriptions
        
        public func descriptions(description: String, headerMessage: String) -> Builder {
            var builder = self
            builder.descriptions = [
                Description(code: "description", text: description),
                Description(code: "description", text: headerMessage)
            ]
            return builder
        }
        
        public func acceptedPaymentMethods(creditCards: [CreditCard]) -> Builder {
            var builder = self
            builder.acceptedPaymentMethods = PropertyAcceptedPaymentMethods(creditCards: creditCards)
            return builder
        }
        
        // MARK: - Image Helpers
        
        private func createPropertyImage(from imageData: ImageData) -> PropertyImage {
            return PropertyImage(
                name: imageData.name,
                title: imageData.title,
                marketingCaption: imageData.caption,
                alternateText: imageData.title,
                urls: imageData.urls
            )
        }
        
        
        // MARK: - Building
        
        public func build() throws -> PropertyData {
            // Ensure we have all required fields
            guard let id, let name else { throw BuilderError.missingIdOrName }
            guard let contact else { throw BuilderError.missingContact }
            guard let brandCode, let brandName else { throw BuilderError.missingBrandCodeOrName }
            guard let gmtOffset else { throw BuilderError.missingTimezone }
            guard let currency else { throw BuilderError.missingCurrency }
            guard let openingDate else { throw BuilderError.missingOpeningDate }

            let propertyData = PropertyData(
                id: id,
                name: name,
                contact: contact,
                brandCode: brandCode,
                brandName: brandName,
                reviewCount: reviewCount,
                starRating: starRating,
                gmtOffset: gmtOffset,
                currency: currency,
                openingDate: openingDate,
                participateRewards: participateRewards,
                newProperty: newProperty,
                latitude: latitude,
                longitude: longitude,
                maxNumberInRooms: maxNumberInRooms,
                mobileKeyEnabled: mobileKeyEnabled,
                bookable: bookable,
                hasSpa: hasSpa,
                hasGolf: hasGolf,
                hasFitness: hasFitness,
                isResort: isResort,
                hasUniquePropertyLogo: hasUniquePropertyLogo,
                imagesByCategory: imagesByCategory,
                matchingSearchFacets: matchingSearchFacets,
                descriptions: descriptions,
                acceptedPaymentMethods: acceptedPaymentMethods
            )
            
            return propertyData
        }
        
        // MARK: - Image Builder Support
        
        public struct ImageData {
            public let name: String
            public let title: String
            public let caption: String
            public let urls: [PropertyImageAspectRatio: String]
            
            public init(name: String, title: String, caption: String, urls: [PropertyImageAspectRatio: String]) {
                self.name = name
                self.title = title
                self.caption = caption
                self.urls = urls
            }
        }
        
        @resultBuilder
        public struct ImageArrayBuilder {
            public static func buildBlock(_ components: ImageData...) -> [ImageData] {
                components
            }
        }
        
        // Generic method for adding multiple images to any category
        private func addImages(category: PropertyImageCategory, @ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            var builder = self
            let newImages = content().map { createPropertyImage(from: $0) }

            if var existingImages = builder.imagesByCategory[category] {
                existingImages.append(contentsOf: newImages)
                builder.imagesByCategory[category] = existingImages
            } else {
                builder.imagesByCategory[category] = newImages
            }

            return builder
        }
        
        // Plural convenience methods for each category
        public func preferredImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .preferred, content)
        }
        
        public func hotelViewImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .hotelView, content)
        }
        
        public func suiteImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .suites, content)
        }
        
        public func guestRoomImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .guestRooms, content)
        }
        
        public func diningImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .dining, content)
        }
        
        public func spaImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .spa, content)
        }
        
        public func fitnessImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .recreationAndFitness, content)
        }
        
        public func featuresImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .features, content)
        }
        
        public func activitiesImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .activities, content)
        }
        
        public func nearbyAttractionsImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .nearbyAttractions, content)
        }
        
        public func eventsAndMeetingsImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .eventsAndMeetings, content)
        }
        
        public func servicesImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .services, content)
        }
        
        public func guestRoomFloorPlanImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .guestRoomFloorPlan, content)
        }
        
        public func weddingsImages(@ImageArrayBuilder _ content: () -> [ImageData]) -> Builder {
            addImages(category: .weddings, content)
        }
    }
}

// MARK: - Builder Error

extension MockProperty.Builder {
    
    public enum BuilderError: Error {
        case missingIdOrName
        case missingBrandCodeOrName
        case missingTimezone
        case missingCurrency
        case missingOpeningDate
        case missingContact
    }
}
