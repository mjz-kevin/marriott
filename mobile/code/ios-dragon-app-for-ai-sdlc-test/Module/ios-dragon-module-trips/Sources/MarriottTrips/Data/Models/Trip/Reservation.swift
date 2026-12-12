//
//  Reservation.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/28/25.
//

import Foundation

struct Reservation {
    // MARK: - Identifiers
    var confirmationNumber: String
    var cancellationNumber: String?

    // MARK: - Dates
    var arrivalDate: LocalDate
    var departureDate: LocalDate

    // MARK: - Stay Information
    var lengthOfStay: Int = 0
//    var inHouse: Bool = false
    
    var creationDate: Date?
    
    // Revision number for modification operations
    var revisionNumber: Int = 1
    
    // MARK: - Reservation Metadata
    var isCancellable: Bool = false
    var isModifiable: Bool = false
    var isRedemption: Bool = false
    var isCertificateAttached: Bool = false
    var isInHouse: Bool = false
//    var isOTA: Bool = false
    var isOnlineTravelAgent: Bool = false
//    var isSvoOwner: Bool = false
    var isVistanaOwnerWeek: Bool = false
    var isPlatinumOverride: Bool = false
    
    // MARK: - Booking Information
//    var agentID: String?
    var creator: Creator = .unknown
//    var creatorID: String?
//    var creatorChannelId: String?
    
    var rateSource: RateSource = .unknown
    var bookingLanguage: String?
    
    // MARK: - Award Information
//    var awardNumber: String?
//    var rewardsNumber: String?
    
    var reservationType: ReservationType?
    
    // MARK: - Terms and Conditions
//    var termsAndConditions: TermsAndConditions = TermsAndConditions()
}


enum ReservationType: String {
    case individual = "INDIVIDUAL"
    case group = "GROUP"
}

extension Reservation {
    
    struct AddOn: Equatable, Identifiable {
        /// Sequence number representing id of this object, example: SPR001
        let id: String
        /// Description of add-on
        let description: String
        /// Add-on category, i.e. kitchen type, bed type, accessibility, etc.
        let category: Lookup<String>?
        /// Request code of special request preference or add-on
        let requestCode: String
        /// Status of add-on request, i.e. guaranteed, denied, requested, etc
        let requestStatus: AddOnRequestStatus
        /// Start date for add-on request
        let startDate: LocalDate?
        /// End date for add-on request
        let endDate: LocalDate?
    }

    enum AddOnRequestStatus {
        /// Request has been denied
        case denied
        /// Request is guaranteed as part of this reservation
        case guaranteed
        case miosRecommended
        /// Request is noted but not offered at the property
        case notOffered
        /// The request cannot be guaranteed
        case onRequest
        case purchased
        case noted
        case unknown
        
        init(from value: TripsUXLGraph.ProductAddOnRequestStatus) {
            switch value {
            case .denied:
                self = .denied
            case .guaranteed:
                self = .guaranteed
            case .miosRecommended:
                self = .miosRecommended
            case .notOffered:
                self = .notOffered
            case .onRequest:
                self = .onRequest
            case .purchased:
                self = .purchased
            case .noted:
                self = .noted
            }
        }
    }
}

// MARK: - Rate Source

extension Reservation {
    enum RateSource {
        /// Amadeus Central Reservation System
        case acrs
        /// Distributed Shopping Platform
        case dsp
        /// Marriott's MARSHA CRS
        case marsha
        case unknown
        
        init(from rateSource: TripsUXLGraph.CommerceProductRateSource) {
            switch rateSource {
            case .acrs:
                self = .acrs
            case .dsp:
                self = .dsp
            case .marsha:
                self = .marsha
            }
        }
    }
}

// MARK: - Terms and Conditions

extension Reservation {
    struct TermsAndConditions {
        var mustAcceptTermsAndConditions: Bool = false
        var verificationRequired: Bool = false
        var policies: [Policy] = []
        
        struct Policy: Identifiable {
            let id: String
            var category: Lookup<String>
            var descriptions: [String] = []
            var nonRefundable: Bool = false
        }
    }
}

extension Reservation {
    enum Creator: String {
        case fliggy = "WWWFL"
        case alibaba = "WWWAP"
        case smb = "WWWSP"
        case wmp = "WWWDS"
        case marriott = "Marriott"
        case unknown
    }

    var blocksReservationChanges: Bool {
        isPlatformManaged
    }

    var isFliggy: Bool {
        creator == .fliggy || creator == .alibaba
    }

    var isPlatformManaged: Bool {
        isFliggy || creator == .wmp
    }
}

extension Reservation.RateSource {
    
    /// Converts RateSource to NUA special request code
    /// - ACRS uses UR code (for ACRS backend)
    /// - MARSHA, DSP, and unknown use N2 code (for MARSHA/DSP backend)
    func toNuaSpecialRequestCode() -> NuaSpecialRequestCode {
        switch self {
        case .acrs:
            return .ur
        case .dsp, .marsha, .unknown:
            return .n2
        }
    }
    
}
