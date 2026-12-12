//
//  Stay.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/28/25.
//

import Foundation
import Common

struct Stay {
    
    var checkIn: CheckIn = CheckIn()
    var checkOut: CheckOut = CheckOut()
    
//    var mobileKeyStatus: Lookup<MobileKeyStatus> = .init(code: .none, description: nil)
    
    var rooms: [AssignedRoom] = []
    
    // Stay preferences and options
    var housekeeping: HousekeepingInfo = HousekeepingInfo()
    var parking: ParkingInfo = .init()
    var currency: CurrencyInfo = .init()
    
    var isMobileDiningEnabled: Bool = false
    var isHouseKeepingServiceOffered: Bool = false
    var isDeviceRegistered: Bool = false
    
    var mobileKeyService: MobileKeyService = .init()

//    var isMobileKeyEligible: Bool = false
    
    var checkInStatus: CheckInStatus = .none
    var checkOutStatus: CheckOutStatus = .none
    
}



// MARK: - Nested Types

extension Stay {

    struct CheckIn: Equatable {
        var estimatedArrivalTime: LocalTime?
//        var estimatedArrivalDate: LocalDate?
//        var lateCheckOutRequestStatus: LateCheckOutRequestStatus = .none
    }
    
    struct CheckOut: Equatable {
//        var status: CheckOutStatus = .none
//        var departureTime: LocalTime?
        var estimatedDepartureTime: LocalTime?
        var lateCheckOutRequestStatus: LateCheckOutRequestStatus = .none
    }
    
    
    struct AssignedRoom: Equatable {
        var number: String
        var friendlyRoomName: String?
        var directions: String?
        var isPrimary: Bool
    }
}


// MARK: - Housekeeping Info

extension Stay {
    struct HousekeepingInfo {
        /// Frequency of housekeeping service, e.g., Daily, Every Other Day
        var frequency: Lookup<Frequency>?
        /// Code representing the selected option, e.g., J9 (accepted), J8 (declined)
        var option: Option?
        /// Details of the housekeeping service level
        /// Note: doesn't look like the global app uses this for any business logic
        var serviceLevel: Lookup<ServiceLevel>?
//        var source: String?
        var isModifiable: Bool = false
//        var plan: String?

        enum Option: String, Hashable, Sendable {
            /// Accept Housekeeping Service (J9 - Request Stayover Housekeeping)
            case accepted = "ACCEPTED"
            /// Decline Housekeeping Service (J8 - Housekeeping Strategy)
            case declined = "DECLINED"
            
            /// Convert to Apollo GraphQL enum
            func toHotelOpsHouseKeepingOption() -> TripsUXLGraph.HotelOpsHouseKeepingOption {
                switch self {
                case .accepted: return .ha
                case .declined: return .hd
                }
            }
            
            func toServiceRequestCode() -> String {
                switch self {
                case .accepted: return "J9"
                case .declined: return "J8"
                }
            }

            init(from code: String) throws {
                guard let value = Self(rawValue: code.uppercased()) else {
                    throw ParseError.invalidEnumValue(code, type: String(describing: Self.Type.self))
                }
                self = value
            }
            
            /// Initialize from Apollo GraphQL enum
            init(from apolloEnum: TripsUXLGraph.HotelOpsHouseKeepingOption) {
                switch apolloEnum {
                case .ha: self = .accepted
                case .hd: self = .declined
                }
            }
        }
        
        // According to the android definition, the raw value should be "Daily" & "Every Other Day"
        // Can also reference https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/1927086448/APP-44922+Housekeeping+Configuration+User+Journey+in+iOS+App#Return-of-User%27s-Housekeeping-Choice
        enum Frequency: String, Hashable, Sendable {
            case daily = "Daily"
            case everyOtherDay = "Every Other Day"
            case unknown = "UNKNOWN"
            
            init(from code: String) throws {
                guard let value = Self(rawValue: code.uppercased()) else {
                    throw ParseError.invalidEnumValue(code, type: String(describing: Self.Type.self))
                }
                self = value
            }
        }
        
        enum ServiceLevel: String, Hashable, Sendable {
            /// Indicates that housekeeping services have been declined
            case decline = "DECLINE"
            /// Indicates that full housekeeping services are provided
            case full = "FULL"
            /// Denotes limited housekeeping services
            case limited = "LIMITED"
            /// Indicates that no housekeeping services are provided
            case noService = "NO_SERVICE"
            /// Refers to housekeeping services aimed at refreshing the room
            case refresh = "REFRESH"
            
            init(from code: String) throws {
                guard let value = Self(rawValue: code) else {
                    throw ParseError.invalidEnumValue(code, type: String(describing: Self.Type.self))
                }
                self = value
            }
            
            /// Convert to Apollo GraphQL enum
            func toUXL() -> TripsUXLGraph.HotelOpsHouseKeepingService {
                switch self {
                case .decline: return .decline
                case .full: return .full
                case .limited: return .limited
                case .noService: return .noService
                case .refresh: return .refresh
                }
            }
            
            /// Initialize from Apollo GraphQL enum
            init(from apolloEnum: TripsUXLGraph.HotelOpsHouseKeepingService) {
                switch apolloEnum {
                case .decline: self = .decline
                case .full: self = .full
                case .limited: self = .limited
                case .noService: self = .noService
                case .refresh: self = .refresh
                @unknown default: self = .full // Default to full if unknown
                }
            }
        }
    }
}

// MARK: - Parking Info

extension Stay {
    
    struct ParkingInfo {
        /// Currently selected parking option
        var selected: Option?
        /// All available parking options at the property
        var options: [Option] = []
        /// Whether parking is offered at the property
        var isOfferedAtProperty: Bool = false
        
        struct Option: Equatable, Hashable {
            /// Unique parking code
            let code: String
            /// Parking description
            let description: String?
            /// Whether this parking option is selected or not
            let isSelected: Bool
            /// Parking location
            let location: String?
            /// Parking charge
            let price: String?
        }
    }
}

// MARK: - Currency Info

extension Stay {
    struct CurrencyInfo {
        /// Currently selected currency option
//        var selection: Option? = nil
//        /// All available currency options at the property
//        var options: [Option] = []
        var alternate: Option?
        var selected: Option?
        var isChangeAllowed: Bool = false

        typealias Option = Lookup<String>
        
    }
}

// MARK: - Fragment Initializers

extension Stay.ParkingInfo.Option {

    init(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsParkingOptionFragment) throws {
        guard let code = fragment.code else {
            throw ParseError.missingValue("IOSChinaTripsHotelOpsParkingOptionFragment.code")
        }
        self.code = code
        self.description = fragment.description
        self.isSelected = fragment.isSelected ?? false
        self.location = fragment.location
        self.price = fragment.price
    }

    static var noParking: Self {
        .init(
            code: "",
            description: nil,
            isSelected: false,
            location: String(
                localized: "parking_option_no_parking",
                table: "Check In",
                bundle: .module
            ),
            price: nil
        )
    }
}

extension Stay.CurrencyInfo.Option {
//    init(from fragment: TripsUXLGraph.CurrencyOptionFragment) throws {
//        let mapper = Mapper(from: fragment)
//        self.code = try mapper.code.getValue()
//        self.description = mapper.description.getOptionalValue()
//    }
    
    static var local: Self {
        .init(code: "LOC")
    }
    
    static var none: Self {
        .init(code: "NONE")
    }
}
