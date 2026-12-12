//
//  LoyaltyModuleDelegate.swift
//  Loyalty
//
//  Created by Claude on 1/8/25.
//

import Foundation
import Common
import CommonData
import SwiftUI
import MBoxes
import UXL

/// Protocol for communicating loyalty module events and data to other modules

@MainActor
public protocol LoyaltyModuleDelegate: AnyObject {
    /// Called when the guest information has been updated (after login or refresh)
    /// - Parameter loyaltyInfo: The updated loyalty information
    func loyaltyModuleDidUpdateGuestInfo(_ loyaltyInfo: SharedLoyaltyInfo)
    
    /// Called when the user has signed out
    func loyaltyModuleDidSignOut()
    
    /// Called when the user requests to navigate to the Trips experience
    func requestTripsExperience()
    
    /// called when the user requests to hotel detail page experience
    func requestHotelDetail(with propertyCode: String) -> any View
    
    func personalInfoUpdated()
    
    func cobrand(_ mboxName: Mbox.Name, mboxParameters: [Mbox.Parameter: String], prequalFilter: String) async throws -> CobrandModel?
    
    func switchToShopSuggestionScreen(useAwards: Bool)

    func loadRecentPropertyIds() -> [String]
    
    func appVersion() -> String
    
    func appBasicCredentail() -> BasicCredential
    
    func refreshGuestCredential() async
}

public extension LoyaltyModuleDelegate {
    func switchToShopSuggestionScreen(useAwards: Bool = false) {
        switchToShopSuggestionScreen(useAwards: useAwards)
    }
}
