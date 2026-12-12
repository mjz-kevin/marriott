//
//  SearchAnalytics+SearchResult.swift
//  MarriottSearch
//
//  Created by bma845 on 2026/3/18.
//

import Common

// MARK: - Search Results - List & Map
extension SearchAnalytics {
    enum ListAndMap: AnalyticsEvent {
        case screenViewed
        case rateAreaCTA
        case propertyImageOrInfoCTA
        case propertyImageCTA(ribbonType: String)
        case addToWishlistCTA
        case switchToMapCTA
        case mapViewCardsViewed
        case mapPropertyImageCTA
        case mapRateAreaCTA
        case switchToListCTA
        case filterCTA(source: String)
        case sortCTA(source: String)
        case usePointsCTA(source: String)
        
        case backCTA(source: String)
        case firstQuickFilterCTA(source: String)
        case secondQuickFilterCTA(source: String)
        case thirdQuickFilterCTA(source: String)
        case fourthQuickFilterCTA(source: String)
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .rateAreaCTA: .action(nil)
            case .propertyImageOrInfoCTA: .action("SERP Result Opened")
            case .propertyImageCTA: .action("HotelClick")
            case .addToWishlistCTA: .action(nil)
            case .switchToMapCTA: .action(nil)
            case .mapViewCardsViewed: .state
            case .mapPropertyImageCTA: .action("SERP Result Opened")
            case .mapRateAreaCTA: .action(nil)
            case .switchToListCTA: .action(nil)
            case .filterCTA: .action("CTAButtonClick")
            case .sortCTA: .action("CTAButtonClick")
            case .usePointsCTA: .action("EnablePointsTapped")
                
            case .backCTA: .action("BackButtonClick")
            case .firstQuickFilterCTA: .action("FirstQuickAccessFilter")
            case .secondQuickFilterCTA: .action("SecondQuickAccessFilter")
            case .thirdQuickFilterCTA: .action("ThirdQuickAccessFilter")
            case .fourthQuickFilterCTA: .action("FourthQuickAccessFilter")
            }
        }
        
        var pageName: String {
            switch self {
            case .screenViewed, .rateAreaCTA, .propertyImageOrInfoCTA, .propertyImageCTA, .addToWishlistCTA, .switchToMapCTA:
                "Booking Path|Search Results List"
            case .mapViewCardsViewed, .mapPropertyImageCTA, .mapRateAreaCTA, .switchToListCTA:
                "Booking Path|Search Results Map"
            case .filterCTA(let source), .sortCTA(let source), .usePointsCTA(let source), .backCTA(let source),  .firstQuickFilterCTA(let source), .secondQuickFilterCTA(let source), .thirdQuickFilterCTA(let source), .fourthQuickFilterCTA(let source):
                source
            }
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            switch self {
            case .screenViewed: nil
            case .rateAreaCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Search Result Selected"]
            case .propertyImageOrInfoCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Property Card Tapped"]
            case .propertyImageCTA(let ribbonType):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsRibbonType: ribbonType]
            case .addToWishlistCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Property Details Screen:linkDescription=Property Heart"]
            case .switchToMapCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=MapButton"]
            case .mapViewCardsViewed:
                nil
            case .mapPropertyImageCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Property Card Tapped"]
            case .mapRateAreaCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Search Result Selected"]
            case .switchToListCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=ListButton"]
            case .filterCTA(let source):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=筛选条件"]
            case .sortCTA(let source):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=排序"]
            case .usePointsCTA(let source):
                [.AAnalyticsToggleInteraction: 1,
                 .AAnalyticsToggleType: "Book with Points"]
            case .backCTA(let source):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Back Button"]
            case .firstQuickFilterCTA(let source):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=First Quick Access Filter"]
            case .secondQuickFilterCTA(let source):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Second Quick Access Filter"]
            case .thirdQuickFilterCTA(let source):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Third Quick Access Filter"]
            case .fourthQuickFilterCTA(let source):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Fourth Quick Access Filter"]
            }
        }
    }
}

extension SearchAnalytics {
    enum SearchCriteriaHeader: AnalyticsEvent {
        case locationCTA(source: String)
        case datesCTA(source: String)
        case roomGuestPetCTA(source: String)
        case specialPriceCTA(source: String)
        case usePointsCTA(source: String)
        case confirmCTA(source: String, usePoints: Bool)
        
        var type: AnalyticsEventType {
            switch self {
            case .locationCTA: .action("LocationClick")
            case .datesCTA: .action("DatesClick")
            case .roomGuestPetCTA: .action("RoomAndGuestClick")
            case .specialPriceCTA: .action("RateSelectionClick")
            case .usePointsCTA: .action("EnablePointsTapped")
            case .confirmCTA: .action("FindHotelsButtonClick")
            }
        }
        
        var pageName: String {
            switch self {
            case .locationCTA(let source), .datesCTA(let source), .roomGuestPetCTA(let source), .specialPriceCTA(let source), .usePointsCTA(let source), .confirmCTA(let source, _):
                source
            }
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            switch self {
            case .locationCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=ModifySearchSelection:linkDescription=Location",
                 .AAnalyticsModalView: 1,
                 .AAnalyticsModalName: "Location Modal"]
            case .datesCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=ModifySearchSelection:linkDescription=Calendar",
                 .AAnalyticsModalView: 1,
                 .AAnalyticsModalName: "Calendar Modal"]
            case .roomGuestPetCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=ModifySearchSelection:linkDescription=Room and Guest Selection",
                 .AAnalyticsModalView: 1,
                 .AAnalyticsModalName: "Room and Guest Selection Modal"]
            case .specialPriceCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=ModifySearchSelection:linkDescription=Rate Selection",
                 .AAnalyticsModalView: 1,
                 .AAnalyticsModalName: "Rate Selection Modal"]
            case .usePointsCTA:
                [.AAnalyticsToggleInteraction: 1,
                 .AAnalyticsToggleType: "Book with Points"]
            case .confirmCTA(_, let usePoints):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=ModifySearchSelection:linkDescription=Find Hotel",
                 .AAnalyticsToggleFinalState: 1,
                 .AAnalyticsBookWithPoints: usePoints ? "Enable" : "Disable"
                 ]
            }
        }
    }
}

extension SearchAnalytics {
    enum SearchFilter: AnalyticsEvent {
        case screenViewed
        case showResultsCTA(amenities: [String], brands: [String], propertyTypes: [String], includesTaxesAndFees: Bool)
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .showResultsCTA: .action(nil)
            }
        }
        
        var pageName: String {
            "Booking Path|Search Filters"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            switch self {
            case .screenViewed: nil
            case .showResultsCTA(let amenities, let brands, let properties, let includesTaxesAndFees):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Apply",
                 .AAnalyticsSearchFilterSelection: "Amenities = \(amenities.joined(separator: ",")) |Brands =\(brands.joined(separator: ","))|Property Types=\(properties.joined(separator: ","))",
                 .AAnalyticsSearchTaxesAndFeesToggle: includesTaxesAndFees ? "Enabled" : "Disabled",
                 .AAnalyticsToggleFinalState: 1]
            }
        }
    }
}
