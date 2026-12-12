//
//  SearchAnalytics+RecommendForYou.swift
//  MarriottSearch
//
//  Created by Ethan on 03/26/25.
//

import Common
import CommonData

extension SearchAnalytics {
    
    enum RecommendForYou: AnalyticsEvent {
        case merchandising(lane: String, tracking: Tracking?, position: Int, type: DynamicContentType, loggedIn: Bool)
        
        var type: AnalyticsEventType {
            switch self {
            case .merchandising: .state
            }
        }
        
        var pageName: String {
            let signedIn =
            switch self {
            case .merchandising(_, _, _, _, let loggedIn): loggedIn
            }
            
            return "Home\(signedIn ? "" : "|Signed Out")"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case let .merchandising(lane, tracking, position, type, _):
                dynamicContent(lane: lane, tracking: tracking, position: position, type: type)
            }
        }
    }
}
