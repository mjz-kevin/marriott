//
//  File.swift
//  Loyalty
//
//  Created by Alan Downs on 12/2/24.
//

import Foundation

enum LoginState {
    case loggedOut
    case authenticating
    case authenticated(customerId: String, altCustomerId: String)
    case loggedIn(guest: GuestInformation)
    
    var guestInformation: GuestInformation? {
        switch self {
        case .loggedIn(let guestInformation):
            return guestInformation
        default:
            return nil
        }
    }
    
    var programPartners: LoyaltyProgramPartners? {
        switch self {
        default:
            return nil
        }
    }
}
