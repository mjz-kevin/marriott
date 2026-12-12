//
//  SearchCriteriaEditingDelegate.swift
//  CommonData
//
//  Created by Bain Kennedy on 8/18/2025.
//

import Foundation
import SwiftUI

/// Protocol for managing search criteria editing across modules
/// Allows modules to request UI for editing search parameters without direct dependencies
@MainActor
public protocol SearchCriteriaEditingDelegate: AnyObject {
    
    // MARK: - UI Presentation Requests
    
    /// Request UI for editing check-in/check-out dates
    /// - Parameters:
    ///   - currentCriteria: Current search criteria for context
    ///   - completion: Called when user completes date selection
    @MainActor
    func presentDateSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (Date?, Date?) -> Void
    )
    
    /// Request UI for editing rooms and guests
    /// - Parameters:
    ///   - currentCriteria: Current search criteria for context  
    ///   - completion: Called when user completes selection
    @MainActor
    func presentRoomsAndGuestsSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (RoomsAndGuestsData) -> Void
    )
    
    /// Request UI for editing rate types
    /// - Parameters:
    ///   - currentCriteria: Current search criteria for context
    ///   - completion: Called when user completes rate selection
    @MainActor
    func presentRateTypeSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (Set<RateTypeData>) -> Void
    )
    
    // MARK: - Optional UI Requests
    
    /// Request UI for editing location (optional - not all flows support this)
    @MainActor
    func presentLocationSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (SearchLocationData) -> Void
    )
    
    func dateSelectionView(property: PropertyData, searchCriteria: SearchCriteria, offer: Offer?, onDatesSelected: ((Date, Date, Bool) -> String?)?) -> any View
    func specialRateView(categories: [Rate.Category], onApply: @escaping ([Rate.Category]) -> Void) -> any View
    func roomsAndGuestView(
        isPetSelectable: Bool,
        roomsAndGuests: NewSearchCriteria.RoomsAndGuests,
        onApply: @escaping (NewSearchCriteria.RoomsAndGuests) -> Void,
        onDismiss: @escaping (NewSearchCriteria.RoomsAndGuests) -> Void
    ) -> any View
    
    func addOrUpdateToRecentSearches(altCustomerId: String?)
}

// MARK: - Default Implementations
public extension SearchCriteriaEditingDelegate {
    
    /// Default implementation for location selection (does nothing)
    @MainActor
    func presentLocationSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (SearchLocationData) -> Void
    ) {
        // Optional - default does nothing
        // Only SearchResults flow typically allows location changes
    }
}
