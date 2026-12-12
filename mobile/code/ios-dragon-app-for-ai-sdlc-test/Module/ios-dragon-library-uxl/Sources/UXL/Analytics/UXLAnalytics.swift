//
//  UXLAnalytics.swift
//  UXL
//
//  Created by iwang632 on 2025/12/12.
//

import Common

extension AnalyticsIdentifier {
    static let AAnalyticsLoginVisits: AnalyticsIdentifier = "loginVisits"
    static let AAnalyticsRewardsEnrollments: AnalyticsIdentifier = "mhr.rewardsEnrollments"
    static let AAnalyticsUri: AnalyticsIdentifier = "mhr.uri"
    static let AAnalyticsLinkClicks: AnalyticsIdentifier = "mhr.linkClicks"
}

public struct UXLAnalytics {
    private init() {}
}

extension UXLAnalytics {
    public enum SignInModal: AnalyticsEvent {
        
        case screenViewed
        case signInCTA
        case joinCTA
        case activateAccountCTA
        case forgetMemberIDCTA
        
        public var pageName: String {
            switch self {
            case .screenViewed: "Sign In"
            case .joinCTA: "Join"
            case .activateAccountCTA: "Sign In"
            case .forgetMemberIDCTA: "Sign in|Need Help|Look Up Member Number"
            case .signInCTA: "Sign In"
            }
        }

        public var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .signInCTA: .action("SignInButtonClick")
            case .joinCTA: .action(nil)
            case .activateAccountCTA: .action("Activate Your Account CTA")
            case .forgetMemberIDCTA: .action(nil)
            }
        }

        public var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .signInCTA: [.AAnalyticsLoginVisits: 1]
            case .activateAccountCTA: [.AAnalyticsLinkClicks: 1, .AAnalyticsUri: "Sign In|Activate Your Account CTA"]
            case .joinCTA, .forgetMemberIDCTA, .screenViewed:
                nil
            }
        }
    }
}

extension UXLAnalytics {
    enum EnrollmentModal: AnalyticsEvent {
        case enrollmentSignInCTA
        case signInCTA
        case screenViewed
        
        var pageName: String {
            switch self {
            case .enrollmentSignInCTA: "Join"
            case .signInCTA: "Join"
            case .screenViewed: "Join"
            }
        }

        var type: AnalyticsEventType {
            switch self {
            case .enrollmentSignInCTA: .action("Join Button Click")
            case .signInCTA: .action("Login CTA")
            case .screenViewed: .state
            }
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .enrollmentSignInCTA: [
                .AAnalyticsLinkClicks: 1,
                .AAnalyticsUri: "uri=Join:loc=Footer:linkDescription=Join",
                .AAnalyticsRewardsEnrollments: 1]
            case .signInCTA: [.AAnalyticsLinkClicks: 1, .AAnalyticsUri: "Join|Login CTA"]
            case .screenViewed: nil
            }
        }
    }
}


extension UXLAnalytics {
    enum ActivateAccountModal: AnalyticsEvent {
        case screenViewed
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            }
        }
        
        var pageName: String {
            "Activate Account|1"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            nil
        }
    }
}
