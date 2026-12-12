//
//  ContentService.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/4.
//

import MBoxes

protocol CampaignContentService: Sendable {
    var mbox: Mbox.Name { get }
    func fetchNativeCampaignPage() async throws -> NativeCampainPageModel
}

protocol DailyPosterContentService: Sendable {
    func fetchDailyPosters() async throws -> [DiscoverDailyPosterModel]
}

protocol DiscoverContentService: Sendable {
    func fetchDiscover() async throws -> DiscoverModel
    func fetchBrandCampaigns() async throws -> [BrandCampaignModel]
}

protocol CMSService: Sendable {
    func fetch(query: DiscoverUXLGraph.IOSChinaLoyaltySubTabQuery) async -> LoyaltySubPageModel?
}

//protocol ContentService: CampaignContentService, DiscoverContentService { }
