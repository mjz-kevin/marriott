//
//  SearchAnalytics+SearchHub.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/3/18.
//

import Common

extension SearchAnalytics {
    enum SearchHub: AnalyticsEvent {
        case screenViewed(loggedIn: Bool)
        case expandCTA(loggedIn: Bool)
        case collapseCTA(loggedIn: Bool)
        case loyaltyCTA
        case joinMarriottBonvoyCTA
        case locationCTA(loggedIn: Bool)
        case nearbyCTA(loggedIn: Bool, locationAccessEnabled: Bool)
        case datesCTA(loggedIn: Bool)
        case roomsGuestsPetsCTA(loggedIn: Bool)
        case specialPriceCTA(loggedIn: Bool)
        case usePointsCTA(loggedIn: Bool)
        case findHotelsCTA(loggedIn: Bool, bookWithPoints: Bool)
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .expandCTA(let loggedIn): .action("ExpandClick")
            case .collapseCTA(let loggedIn): .action("CollapseClick")
            case .loyaltyCTA: .action("LoyaltyStripeClick")
            case .joinMarriottBonvoyCTA: .action(nil)
            case .locationCTA(let loggedIn): .action("LocationClick")
            case .nearbyCTA(let loggedIn, let locationAccessEnabled): .action("NearbyButtonClick")
            case .datesCTA(let loggedIn): .action("DatesClick")
            case .roomsGuestsPetsCTA(let loggedIn): .action("RoomAndGuestClick")
            case .specialPriceCTA(let loggedIn): .action("RateSelectionClick")
            case .usePointsCTA(let loggedIn): .action("EnablePointsTapped")
            case .findHotelsCTA(let loggedIn, let bookWithPoints): .action("FindHotelsButtonClick")
            }
        }
        
        var pageName: String {
            var signedIn = false
            
            switch self {
            case .screenViewed(let loggedIn),
                    .expandCTA(let loggedIn),
                    .collapseCTA(let loggedIn),
                    .locationCTA(let loggedIn),
                    .nearbyCTA(let loggedIn, _),
                    .datesCTA(let loggedIn),
                    .roomsGuestsPetsCTA(let loggedIn),
                    .specialPriceCTA(let loggedIn),
                    .usePointsCTA(let loggedIn),
                    .findHotelsCTA(let loggedIn, _):
                signedIn = loggedIn
            case .loyaltyCTA:
                signedIn = true
            default:
                break
            }
            
            return "Home\(signedIn ? "" : "|Signed Out")"
        }
        
        private func uri(for linkDescription: String) -> String {
            "\(pageName):loc=SearchHub:linkDescription=\(linkDescription)"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed: nil
            case .expandCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "Expand")]
            case .collapseCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "Collapse")]
            case .loyaltyCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "LoyaltyStripe")]
            case .joinMarriottBonvoyCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Join Marriott Bonvoy"]
            case .locationCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "Location"),
                 .AAnalyticsModalView: 1,
                 .AAnalyticsModalName: "Location Modal"]
            case .nearbyCTA(_, let locationAccessEnabled):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "NearbyButton"),
                 .AAnalyticsLocationAccess: locationAccessEnabled.description.capitalized]
            case .datesCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "Calendar"),
                 .AAnalyticsModalView: 1,
                 .AAnalyticsModalName: "Calendar Modal"]
            case .roomsGuestsPetsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "Room and Guest Selection"),
                 .AAnalyticsModalView: 1,
                 .AAnalyticsModalName: "Room and Guest Selection Modal"]
            case .specialPriceCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "Rate Selection"),
                 .AAnalyticsModalView: 1,
                 .AAnalyticsModalName: "Rate Selection Modal"]
            case .usePointsCTA:
                [.AAnalyticsToggleInteraction: 1,
                 .AAnalyticsToggleType: "Book with Points"]
            case .findHotelsCTA(_, let bookWithPoints):
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: uri(for: "Find Hotel"),
                 .AAnalyticsToggleFinalState: 1,
                 .AAnalyticsBookWithPoints: bookWithPoints ? "Enable" : "Disable"]
            }
        }
    }
}
