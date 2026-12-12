//
//  File.swift
//  Loyalty
//
//  Created by Alan Downs on 12/5/24.
//

import Foundation
import UXL

protocol LoyaltyGuestDataProvider {
    func guestInformation() async throws -> any GuestData
    
    func guestAccountActivity() async throws -> [LoyaltyAccountActivity]
}
