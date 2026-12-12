//
//  RewardInfo.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/18/25.
//

import SwiftUI
import Common

enum RewardInfo: String, Hashable, CaseIterable {
    case freeNightAwards
    case nightlyUpgradeAwards
    case annualChoiceBenefit
    case marriottGiftCards
    
    var id: String { "tile_\(rawValue)" }
    
    @ViewBuilder
    var image: some View {
        Image("Rewards/\(imageName)", bundle: .module)
            .resizable()
            .scaledToFit()
    }
    
    var title: LocalizedStringResource {
        switch self {
        case .freeNightAwards: .Rewards.rewardsInfoTitleFreeNight
        case .nightlyUpgradeAwards: .Rewards.rewardsInfoTitleNightlyUpgrade
        case .annualChoiceBenefit: .Rewards.rewardsInfoTitleAnnualChoice
        case .marriottGiftCards: .Rewards.rewardsInfoTitleMarriottGiftcards
        }
    }
    
    var infoDescription: LocalizedStringResource {
        switch self {
        case .freeNightAwards: .Rewards.rewardsDescFreeNightAwards
        case .nightlyUpgradeAwards: .Rewards.rewardsDescNightlyUpgradeAwards
        case .annualChoiceBenefit: .Rewards.rewardsDescAnnualChoiceBenefit
        case .marriottGiftCards: .Rewards.rewardsDescMarriottGiftCards
        }
    }
    
    var instructionHeader: LocalizedStringResource? {
        switch self {
        case .freeNightAwards: LocalizedStringResource.Rewards.rewardsInstructionHowToEarn
        case .nightlyUpgradeAwards: LocalizedStringResource.Rewards.rewardsInstructionHowToEarnPoints
        case .annualChoiceBenefit: LocalizedStringResource.Rewards.rewardsInstructionHowToOperate
        default: nil
        }
    }
    
    var instructionDescription: LocalizedStringResource? {
        switch self {
        case .freeNightAwards:
            return .Rewards.rewardsInstructionFreeNightAwards
        case .nightlyUpgradeAwards:
            return .Rewards.nightlyUpgradeAwardsTopOffInfoNote
        case .annualChoiceBenefit:
            return .Rewards.annualChoiceBenefitTopOffInfoNote
        default:
            return nil
        }
    }
    
    var ctaTitle: LocalizedStringResource {
        switch self {
        case .marriottGiftCards:
            return .Rewards.rewardsCtaBrowseGiftcards
        default:
            return .Rewards.rewardsCtaLearnMore
        }
    }
    
    private var applinkURL: AppLinkName {
        switch self {
        case .freeNightAwards: .freeNightAwardsHelpUrl
        case .nightlyUpgradeAwards: .nightlyUpgradeAwardsHelpUrl
        case .annualChoiceBenefit: .annualChoiceBenefitHelpUrl
        case .marriottGiftCards: .marriottGiftCardsHelpUrl
        }
    }
    
    func webNav(from appConfig: AppConfiguration) -> WebNav {
        .externalWebView(url: appConfig.link(for: applinkURL) ?? "https://www.marriott.com")
    }
    
    var tileTitle: LocalizedStringResource {
        switch self {
        case .freeNightAwards: .Rewards.rewardsInfoTitleFreeNight
        case .nightlyUpgradeAwards: .Rewards.rewardsInfoTitleNightlyUpgrade
        case .annualChoiceBenefit: .Rewards.rewardsInfoTitleAnnualChoice
        case .marriottGiftCards: .Rewards.rewardsInfoTitleMarriottGiftcards
            
        }
    }
    
    private var imageName: String {
        switch self {
        case .freeNightAwards: "FreeNightAwards"
        case .nightlyUpgradeAwards: "NightlyUpgradeAwards"
        case .annualChoiceBenefit: "AnnualChoiceBenefit"
        case .marriottGiftCards: "MarriottGiftCards"
        }
    }
}
