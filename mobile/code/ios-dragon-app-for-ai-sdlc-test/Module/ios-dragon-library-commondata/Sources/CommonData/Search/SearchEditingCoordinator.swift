//
//  SearchEditingCoordinator.swift
//  CommonData
//
//  Created by Bain Kennedy on 2025-01-04.
//
//  Bidirectional coordinator for search editing that enables communication
//  between modules without circular dependencies

import Foundation
import SwiftUI

/// Coordinator that enables bidirectional communication for search editing
/// Both Shop and Booking modules can trigger and respond to edit requests
@Observable
@MainActor
public final class SearchEditingCoordinator {
    
    // MARK: - Properties
    
    /// The search criteria being edited
    public let criteria: SearchCriteria
    
    /// Types of edit requests that can be made
    public enum EditRequest: Equatable {
        case editDates
        case editRoomsAndGuests
        case editRateTypes
        case editLocation
    }
    
    /// Current pending edit request
    /// Shop module observes this and responds by showing appropriate sheets
    public private(set) var pendingEditRequest: EditRequest?
    
    // MARK: - Response Handlers
    
    /// Handler for date edit requests (set by Shop module)
    public var dateEditHandler: (() -> Void)?
    
    /// Handler for rooms/guests edit requests (set by Shop module)
    public var roomsEditHandler: (() -> Void)?
    
    /// Handler for rate types edit requests (set by Shop module)
    public var rateTypesEditHandler: (() -> Void)?
    
    /// Handler for location edit requests (set by Shop module)
    public var locationEditHandler: (() -> Void)?
    
    // MARK: - Completion Handlers
    
    /// Completion handler for date selection
    private var dateCompletionHandler: ((Date?, Date?) -> Void)?
    
    /// Completion handler for rooms/guests selection
    private var roomsCompletionHandler: ((RoomsAndGuestsData) -> Void)?
    
    /// Completion handler for rate types selection
    private var rateTypesCompletionHandler: ((Set<RateTypeData>) -> Void)?
    
    /// Completion handler for location selection
    private var locationCompletionHandler: ((SearchLocationData) -> Void)?
    
    // MARK: - Initialization
    
    /// Initialize with the search criteria to edit
    public init(criteria: SearchCriteria) {
        self.criteria = criteria
    }
    
    // MARK: - Request Methods (Called by Booking or other modules)
    
    /// Request to edit dates
    /// - Parameter completion: Called when date selection is complete
    public func requestDateEdit(completion: @escaping (Date?, Date?) -> Void) {
        dateCompletionHandler = completion
        pendingEditRequest = .editDates
        dateEditHandler?()
    }
    
    /// Request to edit rooms and guests
    /// - Parameter completion: Called when selection is complete
    public func requestRoomsAndGuestsEdit(completion: @escaping (RoomsAndGuestsData) -> Void) {
        roomsCompletionHandler = completion
        pendingEditRequest = .editRoomsAndGuests
        roomsEditHandler?()
    }
    
    /// Request to edit rate types
    /// - Parameter completion: Called when selection is complete
    public func requestRateTypesEdit(completion: @escaping (Set<RateTypeData>) -> Void) {
        rateTypesCompletionHandler = completion
        pendingEditRequest = .editRateTypes
        rateTypesEditHandler?()
    }
    
    /// Request to edit location
    /// - Parameter completion: Called when selection is complete
    public func requestLocationEdit(completion: @escaping (SearchLocationData) -> Void) {
        locationCompletionHandler = completion
        pendingEditRequest = .editLocation
        locationEditHandler?()
    }
    
    // MARK: - Response Methods (Called by Shop module after edit completes)
    
    /// Notify that date editing is complete
    public func didCompleteEditingDates(checkIn: Date?, checkOut: Date?) {
        criteria.checkInDate = checkIn
        criteria.checkOutDate = checkOut
        dateCompletionHandler?(checkIn, checkOut)
        clearPendingRequest()
    }
    
    /// Notify that rooms/guests editing is complete
    public func didCompleteEditingRoomsAndGuests(_ data: RoomsAndGuestsData) {
        criteria.roomsAndGuests = data
        roomsCompletionHandler?(data)
        clearPendingRequest()
    }
    
    /// Notify that rate types editing is complete
    public func didCompleteEditingRateTypes(_ rateTypes: Set<RateTypeData>) {
        criteria.rateTypes = rateTypes
        rateTypesCompletionHandler?(rateTypes)
        clearPendingRequest()
    }
    
    /// Notify that location editing is complete
    public func didCompleteEditingLocation(_ location: SearchLocationData) {
        criteria.location = location
        locationCompletionHandler?(location)
        clearPendingRequest()
    }
    
    /// Cancel the current edit request
    public func cancelEdit() {
        clearPendingRequest()
    }
    
    // MARK: - Private
    
    private func clearPendingRequest() {
        pendingEditRequest = nil
        dateCompletionHandler = nil
        roomsCompletionHandler = nil
        rateTypesCompletionHandler = nil
        locationCompletionHandler = nil
    }
}

// MARK: - SearchCriteriaEditingDelegate Conformance


extension SearchEditingCoordinator: SearchCriteriaEditingDelegate {
    
    public func roomsAndGuestView(
        isPetSelectable: Bool,
        roomsAndGuests: NewSearchCriteria.RoomsAndGuests,
        onApply: @escaping (NewSearchCriteria.RoomsAndGuests) -> Void,
        onDismiss: @escaping (NewSearchCriteria.RoomsAndGuests) -> Void
    ) -> any View {
        // TODO: Remove
        EmptyView()
    }
    
    public func presentDateSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (Date?, Date?) -> Void
    ) {
        requestDateEdit(completion: completion)
    }
    
    public func presentRoomsAndGuestsSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (RoomsAndGuestsData) -> Void
    ) {
        requestRoomsAndGuestsEdit(completion: completion)
    }
    
    public func presentRateTypeSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (Set<RateTypeData>) -> Void
    ) {
        requestRateTypesEdit(completion: completion)
    }
    
    public func presentLocationSelection(
        currentCriteria: SearchCriteria,
        completion: @escaping (SearchLocationData) -> Void
    ) {
        requestLocationEdit(completion: completion)
    }
    
    public func dateSelectionView(property: PropertyData, searchCriteria: SearchCriteria, offer: Offer? = nil, onDatesSelected: ((Date, Date, Bool) -> String?)? = nil) -> any View {
        // TODO: implement if needed
        EmptyView()
    }
    
    public func specialRateView(categories: [Rate.Category], onApply: @escaping ([Rate.Category]) -> Void) -> any View {
        // TODO: implement if needed
        EmptyView()
    }
    
    public func roomsAndGuestView(searchCriteria: SearchCriteria) -> any View {
        EmptyView()
    }
    
    public func addOrUpdateToRecentSearches(altCustomerId: String?) {
        // TODO: implement if needed
    }
}
