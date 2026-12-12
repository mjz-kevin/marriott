//
//  DiscoverAnalytics+SignedOutToast.swift
//  MarriottDiscover
//
//  Created by mhou516 on 2026/4/15.
//

import Common
import CommonData

extension DiscoverAnalytics {
    
    enum SignedOutToast: AnalyticsEvent {
        case joinCTA
        case loginCTA
        
        var type: AnalyticsEventType {
            switch self {
            case .joinCTA: .action("Join CTA Click")
            case .loginCTA: .action("Login CTA Click")
            }
        }
        
        var pageName: String {
            "DiscoverSignedOut"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .joinCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "DiscoverSignedOut| SignInToast| Join CTA"]
            case .loginCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "DiscoverSignedOut| SignInToast| Login CTA"]
            }
        }
    }
}
