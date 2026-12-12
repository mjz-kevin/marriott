//
//  MobileKeyStatus.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/28/25.
//

import Foundation
import ApolloAPI

enum MobileKeyStatus: String, Equatable, Hashable {
    case none = "NONE"
    case eligible = "ELIGIBLE"
    case ready = "READY"
    case requested = "REQUESTED"
    case physicalCheckInRequired = "PHYSICAL_CHECK_IN_REQUIRED"
    case revokeRequested = "REVOKE_REQUESTED"
    case revoked = "REVOKED"
}

extension MobileKeyStatus {
    init(from graphQLStatus: GraphQLEnum<TripsUXLGraph.HotelOpsDigitalKeyInfoStatus>) {
        switch graphQLStatus {
        case .case(.none):
            self = .none
        case .case(.eligible):
            self = .eligible
        case .case(.requested):
            self = .requested
        case .case(.revokeRequested):
            self = .revokeRequested
        case .case(.revoked):
            self = .revoked
        case .case(.ready):
            // For now, create a placeholder mobile key
//            let mobileKey = MobileKey(
//                issuedAt: Date(),
//                vendor: .saflok,
//                isKeyLinkedToDevice: true,
//                roomNumber: nil // Will be populated from stay.rooms
//            )
            self = .ready //(mobileKey)
        default:
            self = .none
        }
    }
}
