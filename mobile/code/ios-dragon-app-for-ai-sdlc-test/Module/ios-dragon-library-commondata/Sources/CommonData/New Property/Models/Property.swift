//
//  Property.swift
//  CommonData
//
//  Created by Nobel on 2026/1/5.
//

import Foundation
import SwiftData

@Model
public final class Property: Identifiable {
    // Basic
    @Attribute(.unique)
    public var id: String
    
    public var name: String?
    public var currency: String?
    public var isBookable: Bool?
    public var isNewProperty: Bool?
    public var isParticipateRewards: Bool?
    public var hasSpa: Bool?
    public var hasGolf: Bool?
    public var hasFitness: Bool?
    public var hasUniqueLogo: Bool?
    public var maxNumberInRooms: Int?
    public var isMaxHotel: Bool?
    public var roomRenovation: String?
    
    public var brand: Brand?

    // Location and timezone
    public var coordinate: LocationCoordinate2D?
    public var openingDate: String?
    
    public var reviews: [Review]?
    
    // Status and availability
    public var contact: Contact?
    public var descriptions: [Description]?
    
    public var starRating: Double?
    public var media: Media?
    
    /*<------------------------- 👆 All fields in built-in db ------------------------------>*/
    
    
    public var gmtOffset: String?
    public var attributes: [Attribute]?
    public var restaurants: [Restaurant]?

    // Search filters
    public var facets: Set<String>?
    public var messages: [Message]?
    public var airports: [Airport]?
    public var attractions: [Attraction]?
    public var facilitiesAndServices: [FacilitiesAndService]?
    public var fitness: [Fitness]?
    public var policy: Policy?
    public var spa: [Spa]?
    public var swimming: [Swimming]?
    public var transportation: [Transportation]?
    
    // Status and availability
    public var isMobileKeyEnabled: Bool?

    public init(
        id: String,
        name: String? = nil,
        currency: String? = nil,
        isBookable: Bool? = nil,
        isNewProperty: Bool? = nil,
        isParticipateRewards: Bool? = nil,
        hasSpa: Bool? = nil,
        hasGolf: Bool? = nil,
        hasFitness: Bool? = nil,
        hasUniqueLogo: Bool? = nil,
        maxNumberInRooms: Int? = nil,
        isMaxHotel: Bool? = nil,
        roomRenovation: String? = nil,
        brand: Brand? = nil,
        coordinate: LocationCoordinate2D? = nil,
        openingDate: String? = nil,
        reviews: [Review]? = nil,
        contact: Contact? = nil,
        descriptions: [Description]? = nil,
        starRating: Double? = nil,
        media: Media? = nil,
        gmtOffset: String? = nil,
        attributes: [Attribute]? = nil,
        restaurants: [Restaurant]? = nil,
        facets: Set<String>? = nil,
        messages: [Message]? = nil,
        airports: [Airport]? = nil,
        attractions: [Attraction]? = nil,
        facilitiesAndServices: [FacilitiesAndService]? = nil,
        fitness: [Fitness]? = nil,
        policy: Policy? = nil,
        spa: [Spa]? = nil,
        swimming: [Swimming]? = nil,
        transportation: [Transportation]? = nil,
        isMobileKeyEnabled: Bool? = nil
    ) {
        self.id = id.uppercased()
        self.name = name
        self.currency = currency
        self.isBookable = isBookable
        self.isNewProperty = isNewProperty
        self.isParticipateRewards = isParticipateRewards
        self.hasSpa = hasSpa
        self.hasGolf = hasGolf
        self.hasFitness = hasFitness
        self.hasUniqueLogo = hasUniqueLogo
        self.maxNumberInRooms = maxNumberInRooms
        self.isMaxHotel = isMaxHotel
        self.roomRenovation = roomRenovation
        self.brand = brand
        self.coordinate = coordinate
        self.openingDate = openingDate
        self.reviews = reviews
        self.contact = contact
        self.descriptions = descriptions
        self.starRating = starRating
        self.media = media
        self.gmtOffset = gmtOffset
        self.attributes = attributes
        self.restaurants = restaurants
        self.facets = facets
        self.messages = messages
        self.airports = airports
        self.attractions = attractions
        self.facilitiesAndServices = facilitiesAndServices
        self.fitness = fitness
        self.policy = policy
        self.spa = spa
        self.swimming = swimming
        self.transportation = transportation
        self.isMobileKeyEnabled = isMobileKeyEnabled
    }
}

extension Property {
    public var isRitzCarlton: Bool {
        brand?.id.isRitzCarlton ?? false
    }
    
    public var isInRitzCarltonSeries: Bool {
        brand?.id.isInRitzCarltonSeries ?? false
    }
}

public typealias BrandID = String
extension BrandID {
    public var isRitzCarlton: Bool {
        self == "RZ"
    }
    
    public var isInRitzCarltonSeries: Bool {
        self.uppercased().hasPrefix("RZ") ?? false
    }
}

extension Property {
    public struct LocationCoordinate2D: Codable {
        public let latitude: Double
        public let longitude: Double
        
        public init(latitude: Double, longitude: Double) {
            self.latitude = latitude
            self.longitude = longitude
        }
    }
}

extension Property {
    public struct Brand: Codable, Identifiable {
        public let id: String
        public let name: String
        
        public init(id: String, name: String) {
            self.id = id
            self.name = name
        }
    }
}

extension Property {
    public struct Review: Codable {
        let rating: Double
    }
}

extension Property {
    public struct Address: Codable, Equatable, Sendable, Hashable {
        public let country: Lookup?
        public let stateProvince: Lookup?
        public let city: String?
        public let line1: String?
        public let postalCode: String?
        
        public init(country: Lookup?, stateProvince: Lookup?, city: String?, line1: String?, postalCode: String?) {
            self.country = country
            self.stateProvince = stateProvince
            self.city = city
            self.line1 = line1
            self.postalCode = postalCode
        }
    }
    
    public struct Contact: Codable, Equatable, Sendable, Hashable {
        public struct Number: Codable, Equatable, Sendable, Hashable {
            public let code: String
            public let phoneNumber: String
            public let desc: String?
            
            public init(code: String, phoneNumber: String, desc: String?) {
                self.code = code
                self.phoneNumber = phoneNumber
                self.desc = desc
            }
        }
        
        public let address: Address?
        public let numbers: [Number]
        
        public init(address: Address?, numbers: [Number]) {
            self.address = address
            self.numbers = numbers
        }
        
        public init(
            country: String?,
            countryCode: String?,
            stateProvince: String?,
            stateProvinceCode: String?,
            city: String?,
            line1: String?,
            postalCode: String?,
            contactNumbers: [Number]
        ) {
            self.address = Address(
                country: Lookup(code: country, desc: countryCode),
                stateProvince: Lookup(code: stateProvince, desc: stateProvinceCode),
                city: city,
                line1: line1,
                postalCode: postalCode
            )
            self.numbers = contactNumbers
        }
    }
}

extension Property {
    public struct Image: Codable {
        public let name: String
        public let title: String
        public let marketingCaption: String
        public let alternateText: String
        public let urls: [AspectRatio: String]
        public let index: Int?
        
        public enum Category: String, Codable, Identifiable {
            public var id: Self { self }
            
            case preferred = "preferred"
            case hotelView = "hotel-view"
            case suites = "suites"
            case guestRooms = "guest-rooms"
            case features = "features"
            case dining = "dining"
            case recreationAndFitness = "recreation-and-fitness"
            case activities = "activities"
            case spa = "spa"
            case nearbyAttractions = "nearby-attractions"
            case eventsAndMeetings = "events-and-meetings"
            case services = "services"
            case guestRoomFloorPlan = "guest-room-floor-plan"
            case weddings = "weddings"
            
            /// Priority order for sorting images by category
            /// Lower values have higher priority
            public var sortPriority: Int {
                switch self {
                case .preferred: return 0
                case .hotelView: return 1
                case .guestRooms: return 2
                case .suites: return 3
                case .features: return 4
                case .dining: return 5
                case .recreationAndFitness: return 6
                case .spa: return 7
                case .activities: return 8
                case .eventsAndMeetings: return 9
                case .services: return 10
                case .nearbyAttractions: return 11
                case .guestRoomFloorPlan: return 12
                case .weddings: return 13
                }
            }
        }
        
        public enum AspectRatio: String, Codable, CaseIterable, Hashable, Sendable {
            case classic = "classic"
            case feature = "feature"
            case pano = "pano"
            case square = "square"
            case wide = "wide"
        }
    }
}

extension Property {
    public struct Description: Codable, Sendable, Equatable, Hashable {
        public let code: String
        public let text: String
        public let desc: String?
        
        public init(code: String, text: String, desc: String?) {
            self.code = code
            self.text = text
            self.desc = desc
        }
    }
}

extension Property {
    public struct Lookup: Codable, Equatable, Hashable, Sendable {
        public let code: String?
        public let desc: String?
        
        public init?(code: String?, desc: String?) {
            guard code != nil || desc != nil else { return nil }
            
            self.code = code
            self.desc = desc
        }
    }
}

extension Property {
    public struct Attribute: Codable {
        public struct Fee: Codable {
            public let fee: Int
            public let amount: String?
            public let currency: String
            public let decimalPoint: Int?
            public let description: String
            
            public var totalCost: Decimal? {
                guard let amount, let amountIntegerValue = Int(amount), let decimalPoint else {
                    return nil
                }
                let multipy = pow(0.1, decimalPoint)
                return Decimal(integerLiteral: amountIntegerValue) * multipy
            }
            
            /// Formatted total cost description for displaying monetary values
            public var totalCostDescription: String? {
                totalCost?
                    .formatted(
                        .number
                            .precision(.fractionLength(2))
                            .grouping(.automatic)
                    )
            }
        }
        
        public let name: String?
        public let attribute: String
        public let category: String?
        public let desc: String?
        public let fee: Fee?
        public let groupId: String?
        public let groupName: String?
        public let typeCode: String?
        public let typeDescription: String?
    }
}

extension Property {
    public struct Message: Codable, Equatable, Sendable {
        public let text: String
        public let title: String?
        public let image: String?
        public let alternateImageText: String?
        public let url: String?
        public let categoryTypes: [Lookup]
    }
}

extension Property {
    public struct Airport: Codable {
        public let id: String
        public let shuttlePhone: String?
        public let shuttleOperationHours: String?
    }
}

extension Property {
    public struct FacilitiesAndService: Codable {
        public let category: String?
        public let desc: String
        public let details: [Detail]
        
        public struct Detail: Codable {
            public let key: String?
            public let value: String?
            public let id: String?
        }
    }
}

extension Property {
    public struct SimpleContactInformation: Codable, Equatable {
        public let address: Address?
        public let emails: [String]
        public let phones: [String]
        
        public init(address: Address?, emails: [String], phones: [String]) {
            self.address = address
            self.emails = emails
            self.phones = phones
        }
    }
}

extension Property {
    public struct Distance: Codable {
        public let desc: String?
        public let value: Double?
        public let unit: Lookup?
        
        init?(desc: String?, value: Double?, unit: Lookup?) {
            guard let unit, let value else { return nil }
            
            self.desc = desc
            self.value = value
            self.unit = unit
        }
    }
    
    public struct Fitness: Codable, Identifiable {
        public struct Detail: Codable {
            public let cardioEquip: String?
            public let classes: String?
            public let equipment: String?
            public let freeWeights: String?
            public let guestPriv: String?
            public let services: String?
        }
        
        public let id: String
        public let name: String
        public let onProperty: Bool
        public let operationHours: String?
        public let contactInfo: SimpleContactInformation?
        public let url: String?
        public let category: Lookup?
        public let desc: String?
        public let fitnessDetails: [Detail]?
        public let distanceDetail: Distance?
    }
}

extension Property {
    public struct Spa: Codable, Identifiable {
        public let id: String
        public let name: String
        public let appointmentRequired: Bool?
        public let onProperty: Bool?
        public let operationHours: String?
        public let contact: SimpleContactInformation?
        public let url: String?
        public let distance: Distance?
        public let bookNowURL: String?
        public let spaServices: [String]
    }
}

extension Property {
    public struct Swimming: Codable, Identifiable {
        public let id: String
        public let name: String
        public let onProperty: Bool?
        public let operationHours: String?
        public let phones: [String]
        public let details: [String]
    }
}

extension Property {
    public struct Attraction: Codable, Identifiable {
        public let id: String
        public let name: String
        public let category: String
        public let url: String?
        public let contact: SimpleContactInformation
    }
}


extension Property {
    public struct Policy: Codable {
        public struct PetPolicy: Codable {
            public let refundableFee: Double?
            public let nonRefundableFee: Double?
            public let numberAllowed: Int?
            public let additionalPetFee: Double?
            public let maxWeight: Int?
            
            public init(refundableFee: Double?, nonRefundableFee: Double?, numberAllowed: Int?, additionalPetFee: Double?, maxWeight: Int?) {
                self.refundableFee = refundableFee
                self.nonRefundableFee = nonRefundableFee
                self.numberAllowed = numberAllowed
                self.additionalPetFee = additionalPetFee
                self.maxWeight = maxWeight
            }
        }
        
        public let checkInTime: String
        public let checkOutTime: String
        public let petsAllowed: Bool
        public let petsPolicyDescription: String?
        public let petsPolicies: [PetPolicy]
    }
}


extension Property {
    public struct Transportation: Codable {
        public let id: String
        public let type: Lookup?
        public let attribute: String?
        public let name: String?
        public let desc: String?
        public let url: String?
        
        public init(id: String, type: Lookup?, attribute: String?, name: String?, desc: String?, url: String?) {
            self.id = id
            self.type = type
            self.attribute = attribute
            self.name = name
            self.desc = desc
            self.url = url
        }
    }
}


extension Property {
    public struct Media: Codable, Equatable, Sendable {
        public struct Image: Codable, Equatable, Sendable {
            public let path: String
            public let title: String?
            
            public init(path: String, title: String?) {
                self.path = path
                self.title = title
            }
        }
        
        public enum Category: String, Codable, Identifiable, CaseIterable, Sendable {
            public var id: Self { self }
            
            case preferred = "preferred"
            case hotelView = "hotel-view"
            case suites = "suites"
            case guestRooms = "guest-rooms"
            case features = "features"
            case dining = "dining"
            case recreationAndFitness = "recreation-and-fitness"
            case activities = "activities"
            case spa = "spa"
            case nearbyAttractions = "nearby-attractions"
            case eventsAndMeetings = "events-and-meetings"
            case services = "services"
            case floorPlans = "guest-room-floor-plan"
            case weddings = "weddings"
            
            /// Priority order for sorting images by category
            /// Lower values have higher priority
            public var sortPriority: Int {
                switch self {
                case .preferred: return 0
                case .hotelView: return 1
                case .guestRooms: return 2
                case .suites: return 3
                case .features: return 4
                case .dining: return 5
                case .recreationAndFitness: return 6
                case .spa: return 7
                case .activities: return 8
                case .eventsAndMeetings: return 9
                case .services: return 10
                case .nearbyAttractions: return 11
                case .floorPlans: return 12
                case .weddings: return 13
                }
            }
        }
        public let primary: [Image]
        public let gallery: [Category: [Image]]
        
        public init(primary: [Image], gallery: [Category : [Image]]) {
            self.primary = primary
            self.gallery = gallery
        }
    }
}

extension Property {
    public static var mock: Property {
        Property(
            id: "WUXSS",
            name: "苏州阳澄湖喜来登酒店",
            brand: Brand(id: "SE", name: "SHERATON"),
            starRating: 4.5,
        )
    }
}
