//
//  NotificationNudges.swift
//  DragonApp
//
//  Created by Sebastian Dombrowski on 10/16/25.
//

import Foundation
import SwiftUI
import Common

enum PushOptInDualPresentation: Equatable {
    case bottomSheet
    case fullScreenJoin
}

enum NotificationNudge: Identifiable, Equatable {
    case welcome(userName: String)
    case birthday(userName: String, tier: LoyaltyTier)
    case tierWelcome(userName: String, tier: LoyaltyTier, memberRewardsNumber: String)
    case tierRenewed(userName: String, tier: LoyaltyTier, memberRewardsNumber: String)
    case profileRefresh(phoneNumber: String, emailAddress: String?)
    case annualElite(tier: LoyaltyTier)
    case pushOptInDual(countryCode: String, presentation: PushOptInDualPresentation, marketingOptIn: Bool)
    case pushOptInMarketingOnly
    
    var id: String { String(describing: self) }
}

extension NotificationNudge {
    @ViewBuilder
    var view: some View {
        switch self {
        case .welcome(let userName):
            WelcomeNotification(userName: userName)
        case .birthday(let userName, let tier):
            CelebrationNotification(type: .birthday(userName: userName, tier: tier))
        case .tierWelcome(let userName, let tier, let memberRewardsNumber):
            CelebrationNotification(type: .eliteWelcomeLevel(userName: userName, tier: tier, memberRewardsNumber: memberRewardsNumber))
        case .tierRenewed(let userName, let tier, let memberRewardsNumber):
            CelebrationNotification(type: .eliteRenewedLevel(userName: userName, tier: tier, memberRewardsNumber: memberRewardsNumber))
        case .profileRefresh(let phoneNumber, let emailAddress):
            ProfileRefreshNotification(phoneNumber: phoneNumber, emailAddress: emailAddress)
        case .annualElite(let tier):
            AnnualEliteProgramNotification(tier: tier)
        case .pushOptInDual(let countryCode, let presentation, let marketingOptIn):
            PushOptInDualNotification(countryCode: countryCode, presentation: presentation, marketingOptIn: marketingOptIn)
        case .pushOptInMarketingOnly:
            PushOptInMarketingNotification()
        }
    }
}
