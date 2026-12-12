//
//  SearchAnalytics+SpecialRate.swift
//  MarriottSearch
//
//  Created by Ethan on 03/26/25.
//

import Common
import CommonData

extension SearchAnalytics {
    
    enum Hero: AnalyticsEvent {
        case merchandising(lane: String, tracking: Tracking?, position: Int, type: DynamicContentType, loggedIn: Bool)
        case clickCategoryButton(loggedIn: Bool, linkDescription: String)
        
        var type: AnalyticsEventType {
            switch self {
            case .merchandising: .state
            case .clickCategoryButton: .action("Home Search Category Button")
            }
        }
        
        var pageName: String {
            let signedIn =
            switch self {
            case .merchandising(_, _, _, _, let loggedIn): loggedIn
            case .clickCategoryButton(let loggedIn, _): loggedIn
            }
            
            return "Home\(signedIn ? "" : "|Signed Out")"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case let .merchandising(lane, tracking, position, type, _):
                dynamicContent(lane: lane, tracking: tracking, position: position, type: type)
            case let .clickCategoryButton(_, linkDescription):
                [.AAnalyticsLinkClicks: 1, .AAnalyticsUri: "\(pageName):loc=heroBottom:linkDescription=\(linkDescription)"]
            }
        }
    }
}
