//
//  SearchEnvironment.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import SwiftUI
import Observation
import UXL
import CommonData

@Observable
final class SearchEnvironment: @unchecked Sendable {
    let rateService: RateService
    let offerService: OfferService
    let calendarService: CalendarService
    let suggestionService: SuggestionService
    let cobrandService: CobrandService
    let groupBookingService: GroupBookingService

    var searchDelegate: SearchModuleDelegate?
    var sheet: Sheet?
    
    var selectedItem: SearchResults.Item? = nil
    var selectLocation: SelectLocationAction?
    
    var recentViewedStore: RecentlyViewedProperties.Store {
        RecentlyViewedProperties.Store.default
    }
    var specialRateOptionsStore: SpecialRate.OptionsStore {
        SpecialRate.OptionsStore.default
    }
    var recentSeachStore: RecentSearchStore {
        RecentSearchStore.default
    }
    
    init(fetcher: FetcherAsync) {
        let suggestionService = UXLSuggestionService(fetcher: fetcher)
        rateService = RateService(fetcher: fetcher)
        self.offerService = UXLOfferService(uxl: fetcher)
        self.calendarService = UXLCalendarService(fetcher: fetcher)
        self.suggestionService = suggestionService
        self.cobrandService = CobrandService(fetcher: fetcher)
        self.groupBookingService = GroupBookingService(fetcher: fetcher)
    }
    
    func resetStores(altCustomerId: String?) {
        RecentlyViewedProperties.Store._default.withLock { store in
            store = RecentlyViewedProperties.Store(altCustomerId: altCustomerId)
        }
        SpecialRate.OptionsStore._default.withLock { store in
            store = SpecialRate.OptionsStore(altCustomerId: altCustomerId)
        }
        RecentSearchStore._default.withLock { store in
            store = RecentSearchStore(altCustomerId: altCustomerId)
        }
    }
}

extension SearchEnvironment {
    struct SelectLocationAction: Equatable {
        let id: UUID
        let updateSearchCriteria: (NewSearchCriteria) -> NewSearchCriteria
        
        init(
            id: UUID = UUID(),
            updateSearchCriteria: @escaping (NewSearchCriteria) -> NewSearchCriteria = { $0 }
        ) {
            self.id = id
            self.updateSearchCriteria = updateSearchCriteria
        }
        
        static func == (lhs: Self, rhs: Self) -> Bool { lhs.id == rhs.id }
    }
    enum Sheet: Identifiable, Equatable {
        case location(
            searchCriteriaEnvironment: SearchCriteriaEnvironment,
            onSelected: () -> Void = { }
        )
        case calendar(
            propertyId: String? = nil,
            onDatesSelected: ((Date, Date, Bool) -> String?)? = nil,
            searchCriteriaEnvironment: SearchCriteriaEnvironment? = nil,
            offer: Offer? = nil
        )
        case roomsAndGuests(
            roomsAndGuests: NewSearchCriteria.RoomsAndGuests,
            isPetSelectable: Bool = true,
            onApply: (NewSearchCriteria.RoomsAndGuests) -> Void = { _ in },
            onDismiss: (NewSearchCriteria.RoomsAndGuests) -> Void = { _ in },
        )
        case specialRates(
            selectedCategories: [Rate.Category],
            onApply: ([Rate.Category]) -> Void
        )
        case freeNightAwards
        
        var id: String {
            switch self {
            case .location:
                "location"
            case .calendar:
                "calendar"
            case .roomsAndGuests:
                "roomsAndGuests"
            case .specialRates:
                "specialRates"
            case .freeNightAwards:
                "freeNightAwards"
            }
        }
        
        static func == (lhs: Sheet, rhs: Sheet) -> Bool {
            switch (lhs, rhs) {
            case (.location, .location):
                true
            case (.calendar, .calendar):
                true
            case (.roomsAndGuests, .roomsAndGuests):
                true
            case (.specialRates, .specialRates):
                true
            case (.freeNightAwards, .freeNightAwards):
                true
            default:
                false
            }
        }
    }
}
