//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 2/19/25.
//

import Foundation
import UXL

extension UXL.AuthState: Equatable {
    public static func == (lhs: UXL.AuthState, rhs: UXL.AuthState) -> Bool {
        switch (lhs, rhs) {
        case (.unknown, .unknown):
            return true
        case (.loggedOut, .loggedOut):
            return true
        case (.authenticating, .authenticating):
            return true
        case (.loggedIn, .loggedIn):
            return true
        default:
            return false
        }
    }
    
    var guestData: GuestData? {
        switch self {
            case .loggedIn(let guestData):
            return guestData
        default:
            return nil
        }
    }
}
