//
//  SearchSearchEditingCoordinator.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/1/28.
//

import Foundation
import CommonData
import SwiftUI

public final class SearchSearchEditingCoordinator: SearchCriteriaEditingDelegate {

    let searchEnvironment: SearchEnvironment
    
    public func presentDateSelection(currentCriteria: CommonData.SearchCriteria, completion: @escaping (Date?, Date?) -> Void) {
        // TODO
    }
    
    public func presentRoomsAndGuestsSelection(currentCriteria: CommonData.SearchCriteria, completion: @escaping (CommonData.RoomsAndGuestsData) -> Void) {
        // TODO
    }
    
    public func presentRateTypeSelection(currentCriteria: CommonData.SearchCriteria, completion: @escaping (Set<CommonData.RateTypeData>) -> Void) {
        // TODO
    }
    
    public func dateSelectionView(property: CommonData.PropertyData,
                                  searchCriteria: CommonData.SearchCriteria,
                                  offer: Offer? = nil,
                                  onDatesSelected: ((Date, Date, Bool) -> String?)?) -> any View {
        CalendarDayRatePicker(propertyId: property.id,
                              offer: offer,
                              calendarService: searchEnvironment.calendarService,
                              rateService: searchEnvironment.rateService,
                              onDatesSelected: onDatesSelected)
            .snackbarContainer()
    }
    
    public func specialRateView(categories: [Rate.Category], onApply: @escaping ([Rate.Category]) -> Void) -> any View {
        return SpecialRate.SheetView(selectedCategories: categories, onApply: {
            onApply($0)
        })
    }
    
    public func roomsAndGuestView(
        isPetSelectable: Bool,
        roomsAndGuests: CommonData.NewSearchCriteria.RoomsAndGuests,
        onApply: @escaping (CommonData.NewSearchCriteria.RoomsAndGuests) -> Void,
        onDismiss: @escaping (CommonData.NewSearchCriteria.RoomsAndGuests) -> Void
    ) -> any View {
        SearchHome.RoomGuestSelectionView(
            isPetSelectable: isPetSelectable,
            roomsAndGuests: roomsAndGuests,
            onApply: {
                onApply($0)
            },
            onDismiss: onDismiss
        )
    }
    
    public func addOrUpdateToRecentSearches(altCustomerId: String?) {
        // TODO
    }
    
    init(searchEnvironment: SearchEnvironment) {
        self.searchEnvironment = searchEnvironment
    }
}

public extension SearchModule {

    @MainActor
    func editingCoordinator() -> SearchSearchEditingCoordinator {
        SearchSearchEditingCoordinator(searchEnvironment: environment)
    }
}

struct RoomGuestSelectionViewModifier: ViewModifier {
    
    @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
    
    func body(content: Content) -> some View {
        content.environment(searchCriteriaEnvironment)
    }
}
