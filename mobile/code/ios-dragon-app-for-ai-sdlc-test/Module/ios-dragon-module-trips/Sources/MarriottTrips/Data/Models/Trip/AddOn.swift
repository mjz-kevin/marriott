//
//  AddOn.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/5/25.
//

import Foundation
import Common
import UXL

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
    let requestStatus: RequestStatus
    /// Start date for add-on request
    let startDate: LocalDate?
    /// End date for add-on request
    let endDate: LocalDate?
    
    let ordinal: Int?
}

extension AddOn {
    
    enum RequestStatus {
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

extension AddOn {

//    init(from fragment: TripsUXLGraph.IOSChinaLineItemAddOnFragment) throws {
//        let mapper = Mapper(from: fragment)
//
//        self.id = try mapper.id.getValue()
//        self.description = try mapper.description.getValue()
//        self.category = mapper.category.fragments.iOSChinaTripsLookupFragment.map(Lookup<String>.init).getOptionalValue()
//        self.requestCode = try mapper.id.getValue()
//        self.requestStatus = try mapper.status.fragments.iOSChinaTripsLookupFragment.code
//            .map { $0.toSnakeCase() }
//            .map(TripsUXLGraph.ProductAddOnRequestStatus.init)
//            .map(RequestStatus.init)
//            .getValue()
//
//        self.startDate = mapper.startDate.asLocalDate().getOptionalValue()
//        self.endDate = mapper.endDate.asLocalDate().getOptionalValue()
//        self.ordinal = mapper.ordinal.getOptionalValue()
//    }

    init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderAddOnFragment, ordinal: Int) throws {
        guard let id = fragment.id else {
            throw ParseError.missingValue("IOSChinaTripsCommerceOrderAddOnFragment.id")
        }
        guard let description = fragment.description else {
            throw ParseError.missingValue("IOSChinaTripsCommerceOrderAddOnFragment.description")
        }
        guard let requestCode = fragment.requestCode else {
            throw ParseError.missingValue("IOSChinaTripsCommerceOrderAddOnFragment.requestCode")
        }

        self.id = id
        self.description = description
        self.category = (fragment.category?.fragments.iOSChinaTripsLookupFragment).map(Lookup<String>.init(from:))
        self.requestCode = requestCode
        self.requestStatus = fragment.status?.value.map(RequestStatus.init) ?? .unknown
        self.startDate = try? fragment.startDate?.asLocalDate()
        self.endDate = try? fragment.endDate?.asLocalDate()
        self.ordinal = ordinal
    }
}

