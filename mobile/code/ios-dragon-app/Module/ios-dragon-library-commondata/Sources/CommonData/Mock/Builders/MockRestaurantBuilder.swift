//
//  MockRestaurantBuilder.swift
//  CommonData
//
//  Created by Paul Kim on 6/9/25.
//

import Foundation

extension MockProperty.Restaurant {
    
    /// A builder for creating mock PropertyRestaurant objects using method chaining.
    public struct Builder {
        
        // MARK: - Properties
        
        private var id: String?
        private var name: String?
        private var productId: String?
        private var description: String?
        private var sittingServedSummary: String?
        private var distance: Double?
        private var servesBreakfast: Bool = false
        private var servesLunch: Bool = false
        private var servesDinner: Bool = false
        private var attireDescription: String?
        private var cuisineDescription: String?
        private var onProperty: Bool = true
        private var featured: Bool = false
        private var reservationRequired: Bool = false
        private var url: String?
        private var reservationUrl: String?
        private var operatingHours: PropertyRestaurant.OperatingHours?
        private var contactInformation: CommonData.AdditionalInformation.Contact?
        private var images: [PropertyRestaurant.RestaurantImage] = []
        
        // MARK: - Initialization
        
        public init() {}
        
        // MARK: - Basic Configuration
        
        public func restaurant(id: String, name: String, productId: String) -> Builder {
            var builder = self
            builder.id = id
            builder.name = name
            builder.productId = productId
            return builder
        }
        
        public func description(_ description: String) -> Builder {
            var builder = self
            builder.description = description
            return builder
        }
        
        public func sittingServed(_ summary: String) -> Builder {
            var builder = self
            builder.sittingServedSummary = summary
            return builder
        }
        
        public func distance(_ distance: Double) -> Builder {
            var builder = self
            builder.distance = distance
            return builder
        }
        
        // MARK: - Meal Service Configuration
        
        public func serves(breakfast: Bool = false, lunch: Bool = false, dinner: Bool = false) -> Builder {
            var builder = self
            builder.servesBreakfast = breakfast
            builder.servesLunch = lunch
            builder.servesDinner = dinner
            return builder
        }
        
        public func servesAllMeals() -> Builder {
            var builder = self
            builder.servesBreakfast = true
            builder.servesLunch = true
            builder.servesDinner = true
            return builder
        }
        
        // MARK: - Restaurant Details
        
        public func attire(_ attire: String) -> Builder {
            var builder = self
            builder.attireDescription = attire
            return builder
        }
        
        public func cuisine(_ cuisine: String) -> Builder {
            var builder = self
            builder.cuisineDescription = cuisine
            return builder
        }
        
        public func onProperty(_ onProperty: Bool) -> Builder {
            var builder = self
            builder.onProperty = onProperty
            return builder
        }
        
        public func featured(_ featured: Bool) -> Builder {
            var builder = self
            builder.featured = featured
            return builder
        }
        
        public func reservationRequired(_ required: Bool) -> Builder {
            var builder = self
            builder.reservationRequired = required
            return builder
        }
        
        // MARK: - URLs
        
        public func url(_ url: String) -> Builder {
            var builder = self
            builder.url = url
            return builder
        }
        
        public func reservationUrl(_ url: String) -> Builder {
            var builder = self
            builder.reservationUrl = url
            return builder
        }
        
        // MARK: - Operating Hours
        
        public func operatingHours(@OperatingHoursBuilder _ content: () -> PropertyRestaurant.OperatingHours) -> Builder {
            var builder = self
            builder.operatingHours = content()
            return builder
        }
        
        // MARK: - Contact Information
        
        public func contact(
            address: String,
            city: String,
            stateProvince: String,
            country: String,
            countryCode: String,
            postalCode: String,
            phones: [String] = [],
            emails: [String] = []
        ) -> Builder {
            var builder = self
            builder.contactInformation = CommonData.AdditionalInformation.Contact(
                address: address,
                city: city,
                stateProvince: stateProvince,
                countryCode: countryCode,
                country: country,
                postalCode: postalCode,
                emails: emails,
                phones: phones
            )
            return builder
        }
        
        // MARK: - Images
        
        public func images(@RestaurantImageArrayBuilder _ content: () -> [PropertyRestaurant.RestaurantImage]) -> Builder {
            var builder = self
            builder.images = content()
            return builder
        }
        
        // MARK: - Building
        
        public func build() throws -> PropertyRestaurant {
            // Ensure we have all required fields
            guard let id else { throw BuilderError.missingId }
            guard let name else { throw BuilderError.missingName }
            guard let productId else { throw BuilderError.missingProductId }
            guard let operatingHours else { throw BuilderError.missingOperatingHours }
            
            return PropertyRestaurant(
                id: id,
                name: name,
                productId: productId,
                description: description ?? "",
                sittingServedSummary: sittingServedSummary,
                distance: distance,
                servesBreakfast: servesBreakfast,
                servesLunch: servesLunch,
                servesDinner: servesDinner,
                attireDescription: attireDescription,
                cuisineDescription: cuisineDescription,
                onProperty: onProperty,
                featured: featured,
                reservationRequired: reservationRequired,
                url: url,
                reservationUrl: reservationUrl,
                operatingHours: operatingHours,
                contactInformation: contactInformation,
                images: images
            )
        }
    }
}

// MARK: - Builder Error

extension MockProperty.Restaurant.Builder {
    
    public enum BuilderError: Error {
        case missingId
        case missingName
        case missingProductId
        case missingOperatingHours
    }
}

// MARK: - Operating Hours Builder

extension MockProperty.Restaurant {
    
    @resultBuilder
    public struct OperatingHoursBuilder {
        public static func buildBlock(_ segments: (day: DayOfWeek, hours: [PropertyRestaurant.OperatingHourSegment])...) -> PropertyRestaurant.OperatingHours {
            var sunday: [PropertyRestaurant.OperatingHourSegment] = []
            var monday: [PropertyRestaurant.OperatingHourSegment] = []
            var tuesday: [PropertyRestaurant.OperatingHourSegment] = []
            var wednesday: [PropertyRestaurant.OperatingHourSegment] = []
            var thursday: [PropertyRestaurant.OperatingHourSegment] = []
            var friday: [PropertyRestaurant.OperatingHourSegment] = []
            var saturday: [PropertyRestaurant.OperatingHourSegment] = []
            
            for (day, hours) in segments {
                switch day {
                case .sunday: sunday = hours
                case .monday: monday = hours
                case .tuesday: tuesday = hours
                case .wednesday: wednesday = hours
                case .thursday: thursday = hours
                case .friday: friday = hours
                case .saturday: saturday = hours
                }
            }
            
            return PropertyRestaurant.OperatingHours(
                sunday: sunday,
                monday: monday,
                tuesday: tuesday,
                wednesday: wednesday,
                thursday: thursday,
                friday: friday,
                saturday: saturday
            )
        }
    }
    
    public enum DayOfWeek {
        case sunday, monday, tuesday, wednesday, thursday, friday, saturday
    }
    
    /// Helper function to create operating hour segments
    public static func hours(_ segments: (open: String, close: String)...) -> [PropertyRestaurant.OperatingHourSegment] {
        segments.map { PropertyRestaurant.OperatingHourSegment(open: $0.open, close: $0.close) }
    }
}

// MARK: - Restaurant Image Builder

extension MockProperty.Restaurant {
    
    @resultBuilder
    public struct RestaurantImageArrayBuilder {
        public static func buildBlock(_ components: PropertyRestaurant.RestaurantImage...) -> [PropertyRestaurant.RestaurantImage] {
            components
        }
    }
    
}

// MARK: - Array Builder Support

extension MockProperty.Restaurant {
    
    @resultBuilder
    public struct ArrayBuilder {
        public static func buildBlock(_ components: PropertyRestaurant...) -> [PropertyRestaurant] {
            components
        }
    }
}
