//
//  LoyaltyContentService.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/10.
//

import MBoxes
import CommonData

protocol LoyaltyContentService: Sendable {
    func fetchPromotionOffers() async throws -> [RecommendForYouModel]
    func fetchAmbassadorContact() async throws -> AmbassadorContactBoxPhoneInfo?
    func fetchMoreExperiences() async throws -> [MoreExperiencesItem]
    func fetchRedeemedPoints() async throws -> [OutSignedPointsItem]?
    func fetchEarnedPoints() async throws -> [OutSignedPointsItem]?
}
