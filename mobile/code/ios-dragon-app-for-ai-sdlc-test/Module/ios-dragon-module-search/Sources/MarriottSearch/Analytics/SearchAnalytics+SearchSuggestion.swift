//
//  SearchAnalytics+SearchSuggestion.swift
//  MarriottSearch
//
//  Created by Ethan on 03/26/25.
//

import Common

extension SearchAnalytics {
    enum SearchSuggestion: AnalyticsEvent {
        case screenViewed
        case cancelCTA
        case nearbyCTA
        case clearCTA
        case mapCTA
        case recentSearchSelected
        case deleteCTASelected
        case deleteRecentSearchSelected
        case clearAllRecentSearchsCTA
        case topCitiesOptionSelected
        case cityListOptionSelected
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .cancelCTA: .action("CancelClick")
            case .nearbyCTA: .action("CurrentLocationClick")
            case .clearCTA: .action("ClearSearch")
            case .mapCTA: .action("MapClick")
            case .recentSearchSelected: .action("RecentSearchesClick")
            case .deleteCTASelected: .action("EnableRecentSearchesDeleteMode")
            case .deleteRecentSearchSelected: .action("DeleteAnyRecentSearches")
            case .clearAllRecentSearchsCTA: .action("ClearAllRecentSearches")
            case .topCitiesOptionSelected: .action("TopCityClick")
            case .cityListOptionSelected: .action("CityListClick")
            }
        }
        
        var pageName: String {
            "Booking Path|Location Search"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .cancelCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=LocationSearch:linkDescription=Cancel"]
            case .nearbyCTA:
                [.AAnalyticsSearchType: "Nearby List Search"]
            case .clearCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=LocationSearch:linkDescription=Clear Search"]
            case .mapCTA:
                [.AAnalyticsSearchType: "Nearby Map Search"]
            case .recentSearchSelected:
                [.AAnalyticsSearchType: "Recent Search"]
            case .deleteCTASelected:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=LocationSearch:linkDescription=Recent Searches Delete Mode"]
            case .clearAllRecentSearchsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=LocationSearch:linkDescription=Clear Recent Searches"]
            case .deleteRecentSearchSelected:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=LocationSearch:linkDescription=Delete Any Recent Searches"]
            case .topCitiesOptionSelected:
                [.AAnalyticsSearchType: "City Search"]
            case .cityListOptionSelected:
                [.AAnalyticsSearchType: "City Search"]
            }
        }
    }
}
