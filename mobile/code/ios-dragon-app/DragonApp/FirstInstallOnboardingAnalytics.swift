//
//  FirstInstallOnboardingAnalytics.swift
//  DragonApp
//
//  Created by mhou516 on 2026/04/22.
//

import Common

enum FirstInstallOnboardingAnalytics: AnalyticsEvent {
    case screenViewed
    case loginCTA
    case joinCTA
    case continueAsGuestCTA
    
    var type: AnalyticsEventType {
        switch self {
        case .screenViewed:
            .state
        case .loginCTA:
            .action("Login")
        case .joinCTA:
            .action("Join")
        case .continueAsGuestCTA:
            .action("Continue as Guest")
        }
    }
    
    var pageName: String {
        "Onboarding|LandingVideo"
    }
    
    var properties: [AnalyticsIdentifier: any Codable]? {
        switch self {
        case .screenViewed:
            nil
        case .loginCTA:
            [
                "mhr.linkClicks": 1,
                "mhr.uri": "Onboarding|Landing|Login"
            ]
        case .joinCTA:
            [
                "mhr.linkClicks": 1,
                "mhr.uri": "Onboarding|Landing|Join"
            ]
        case .continueAsGuestCTA:
            [
                "mhr.linkClicks": 1,
                "mhr.uri": "Onboarding|Landing|ContinueAsGuest"
            ]
        }
    }
}
