//
//  Guest.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/28/25.
//

import Foundation

//struct Guest {
//    /// Guest given name
//    var givenName: String? = nil
//    /// Guest surname
//    var surname: String? = nil
//    
//    // TODO: can we just take the first address?
//    /// Guest physical addresses
//    var addresses: Address? = nil
//    // TODO: can we just take the first email?
//    /// Guest email address
//    var email: String? = nil
//    // TODO: can we just take the first phone number?
//    /// Guest phone numbers: number without country code, area city code and extension
////    var phoneNumber: [String] = []
//    /// Rewards number
//    var rewardsNumber: String? = nil
//}

struct GuestInfo {
    var rewardsNumber: String?
    var primaryGuest: PrimaryGuest = PrimaryGuest()
    var additionalGuests: [AdditionalGuest] = []
    var numberInParty: Int?
    var numberOfAdults: Int?
    var numberOfChildren: Int?
    var childAges: [Int] = []
}

struct PrimaryGuest {
    /// Guest given name
    var givenName: String? = nil
    /// Guest surname
    var surname: String? = nil
    /// Guest physical addresses
    var address: Address = Address()
    // TODO: can we just take the first email?
    /// Guest email address
    var email: String? = nil
    /// Guest phone numbers: number without country code, area city code and extension
    var phoneNumber: String? = nil
    /// Rewards number
    var rewardsNumber: String? = nil
}

struct AdditionalGuest: Equatable {
    /// Guest given name
    var givenName: String? = nil
    /// Guest surname
    var surname: String? = nil
}

struct Address: Sendable {
    /// Street address line (example: 123 Main St)
    var line1: String? = nil
    /// Apartment number/ PO box line (example: Suite 200)
    var line2: String? = nil
    /// Country code (example: US)
    var country: Lookup<String>? = nil
    /// City (example: Bethesda)
    var city: String? = nil
    /// State/province (example: MD)
    var stateProvince: Lookup<String>? = nil
    /// Postal code (example: 20814)
    var postalCode: String? = nil
    // TODO: string or enumeration?
    /// Address type - Home, business, etc.
    var type: Lookup<AddressType>? = nil
}

enum AddressType: String {
    case home = "HOME"
    case business = "BUSINESS"
    case destination = "DESTINATION"
    case other = "OTHER"
    
    init(from addressType: TripsUXLGraph.CommerceGuestAddressType) {
        switch addressType {
        case .home: self = .home
        case .business: self = .business
        case .destination: self = .destination
        case .other: self = .other
        }
    }
}



//extension Guest {
//    
//    struct Address: Sendable {
//        /// Street address line (example: 123 Main St)
//        var line1: String
//        /// Apartment number/ PO box line (example: Suite 200)
//        var line2: String?
//        /// Country code (example: US)
//        // TODO: - use Lookup
//        var countryCode: String
//        /// City (example: Bethesda)
//        var city: String
//        /// State/province (example: MD)
//        // TODO: - use Lookup
//        var stateProvinceCode: String
//        /// Postal code (example: 20814)
//        var postalCode: String
//        // TODO: string or enumeration?
//        /// Address type - Home, business, etc.
//        var type: String?
//    }
//}
