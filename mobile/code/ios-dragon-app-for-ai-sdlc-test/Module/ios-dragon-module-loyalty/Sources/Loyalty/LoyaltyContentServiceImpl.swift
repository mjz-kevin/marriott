//
//  LoyaltyContentServiceImpl.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/10.
//

import MBoxes
import CommonData

enum LoyaltyMBoxName: String {
    case trendingOffers = "CNAPP_Home_MarriottPromo_iOS"
    case ambassadorContact = "CNAPP_AmbassadorContact"
    case moreExperiences = "CNAPP_Account_ExpMore_iOS"
    case redeemPoints = "CNAPP_Account_Signout_Redeem"
    case earnPoints = "CNAPP_Account_Signout_Earn"
    
    var name: Mbox.Name {
#if DEBUG
        var suffix: String = "_Dev"
#else
        var suffix: String = "_Prod"
#endif
        return .init(stringLiteral: rawValue.appending(suffix))
    }
}

final class LoyaltyContentServiceImpl: LoyaltyContentService {
    private enum Constants {
        static let maxMoreExperiencesTiles = 7
    }
    
    func fetchPromotionOffers() async throws -> [RecommendForYouModel] {
        let models: ContentBaseModel<RecommendForYouModel> = try await Mbox.shared.fetchMBox(with: .init(name: LoyaltyMBoxName.trendingOffers.name))
        return (models.lineupItems?.first?.sourceContent ?? []).filter {
            !$0.isExpired
        }
    }
    
    func fetchAmbassadorContact() async throws -> AmbassadorContactBoxPhoneInfo? {
        let models: ContentBaseModel<AmbassadorContactBoxPhoneInfo> = try await Mbox.shared.fetchMBox(with: .init(name: LoyaltyMBoxName.ambassadorContact.name))
        return models.lineupItems?.first?.sourceContent?.first
    }
    
    func fetchMoreExperiences() async throws -> [MoreExperiencesItem] {
        let models: ContentBaseModel<MoreExperiencesItem> = try await Mbox.shared.fetchMBox(with: .init(name: LoyaltyMBoxName.moreExperiences.name))
        return (models.lineupItems?.first?.sourceContent ?? [])
            .filter { !$0.isExpired }
            .prefix(Constants.maxMoreExperiencesTiles)
            .map { $0 }
    }
    
    func fetchRedeemedPoints() async throws -> [OutSignedPointsItem]? {
        let models: ContentBaseModel<OutSignedPointsItem> = try await Mbox.shared.fetchMBox(with: .init(name: LoyaltyMBoxName.redeemPoints.name))
        return models.lineupItems?.first?.sourceContent
    }
    
    func fetchEarnedPoints() async throws -> [OutSignedPointsItem]? {
        let models: ContentBaseModel<OutSignedPointsItem> = try await Mbox.shared.fetchMBox(with: .init(name: LoyaltyMBoxName.earnPoints.name))
        return models.lineupItems?.first?.sourceContent
    }
}


