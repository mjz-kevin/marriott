//
//  File.swift
//  UXL
//
//  Created by Alan Downs on 11/15/24.
//

import Foundation
import Combine


/// Guest data/login state
public enum GuestDataState: Sendable {
    case unknown
    case signedOut
    
    case enrolling
    case authenticating
    case otpRequired(alternateCustomerId: String, securedCode: String, emailAddress: String?, phoneNumber: String?, mfaOptions: [String], sessionId: String)
    case passwordChangeRequired(alternateCustomerId: String, otpRequired: Bool, sessionId: String)
    case signedIn(guest: any GuestData)
    
    public var guestData: (any GuestData)? {
        switch self {
        case .signedIn(let guest):
            guest
        default:
            nil
        }
    }
}
