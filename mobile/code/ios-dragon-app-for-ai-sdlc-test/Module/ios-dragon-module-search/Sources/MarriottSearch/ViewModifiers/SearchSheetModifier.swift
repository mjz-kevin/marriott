//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/2/27.
//  

import SwiftUI
import Common

struct SearchSheetModifier: ViewModifier {
    @Environment(SearchEnvironment.self) var searchEnvironment
    
    func body(content: Content) -> some View {
        @Bindable var environment = searchEnvironment
        content
            .sheetAdaptable(item: $environment.sheet) { sheet in
                switch sheet {
                case let .location(searchCriteriaEnvironment, onSelected):
                    SearchSuggestion.Screen(
                        recentSearchStore: searchEnvironment.recentSeachStore,
                        onSelected: onSelected
                    )
                    .environment(searchCriteriaEnvironment)
                    .containerValue(\.isAdaptableSheetEnabled, false)
                    .trackViewAnalytics(for: .onAppear, {
                        SearchAnalytics.SearchSuggestion.screenViewed
                    })
                case let .calendar(propertyId, onDatesSelected, searchCriteriaEnvironment, offer):
                    if let searchCriteriaEnvironment {
                        CalendarDayRatePicker(
                            propertyId: propertyId,
                            offer: offer,
                            calendarService: searchEnvironment.calendarService,
                            rateService: searchEnvironment.rateService,
                            onDatesSelected: onDatesSelected
                        )
                        .snackbarContainer()
                        .environment(searchCriteriaEnvironment)
                        .containerValue(\.isAdaptableSheetEnabled, false)
                    } else {
                        CalendarDayRatePicker(
                            propertyId: propertyId,
                            offer: offer,
                            calendarService: searchEnvironment.calendarService,
                            rateService: searchEnvironment.rateService,
                            onDatesSelected: onDatesSelected
                        )
                        .snackbarContainer()
                        .containerValue(\.isAdaptableSheetEnabled, false)
                    }
                case let .roomsAndGuests(roomsAndGuests, isPetSelectable, onApply, onDismiss):
                    SearchHome.RoomGuestSelectionView(
                        isPetSelectable: isPetSelectable,
                        roomsAndGuests: roomsAndGuests,
                        onApply: onApply,
                        onDismiss: onDismiss
                    )
                case let .specialRates(selectedCategories, onApply):
                    SpecialRate.SheetView(
                        selectedCategories: selectedCategories,
                        onApply: onApply
                    )
                case .freeNightAwards:
                    if let delegate = searchEnvironment.searchDelegate {
                        AnyView(delegate.sharedFreeNightAwardsView())
                            .presentationCornerRadius(30)
                    } else {
                        EmptyView()
                    }
                }
            }
    }
}
