//
//  TripCategory.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/30/26.
//

import SwiftUI
import CommonUI

enum TripCategory: String {
    case current
    case past
    case cancelled
    
    func toCommerceOrderSearchStatusInput() -> TripsUXLGraph.CommerceOrderSearchStatusInput {
        switch self {
        case .current:
            return .active
        case .past:
            return .fulfilled
        case .cancelled:
            return .cancelled
        }
    }
    
//    func toOrderStatus() -> TripsUXLGraph.OrderStatus {
//        switch self {
//        case .current:
//            return .active
//        case .past:
//            // TODO: -
//            return .active
//        case .cancelled:
//            return .cancelled
//        }
//    }
    
    // TODO: implement localization
//    var localized: LocalizedStringResource {
//        switch self {
//        case .current:
//            return "Current"
//        case .past:
//            return "Past"
//        case .canceled:
//            return "Canceled"
//        }
//    }
    
    var localized: LocalizedStringResource {
        switch self {
        case .current:
            return "\(Localizable.currentSegment)"
        case .past:
            return "\(Localizable.pastSegment)"
        case .cancelled:
            return "\(Localizable.canceledSegment)"
        }
    }
    
}

extension TripCategory: NavigationTabItem, CaseIterable {
    var title: LocalizedStringResource {
        localized
    }
    
    var label: LocalizedStringResource? {
        nil
    }
    
    var id: String {
        rawValue
    }
}

extension TripCategory {
    
    struct Localizable {
        static var currentSegment: LocalizedStringResource {
            .init(
                "trips_current_segment",
                defaultValue: "Current",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trips Current segment"
            )
        }

        static var pastSegment: LocalizedStringResource {
            .init(
                "trips_past_segment",
                defaultValue: "Past",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trips Past segment"
            )
        }

        static var canceledSegment: LocalizedStringResource {
            .init(
                "trips_canceled_segment",
                defaultValue: "Canceled",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trips Canceled segment"
            )
        }
    }
    
}
