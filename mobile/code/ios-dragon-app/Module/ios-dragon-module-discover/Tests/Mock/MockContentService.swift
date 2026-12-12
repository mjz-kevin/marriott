//
//  MockContentService.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/22.
//  

import Testing
import Foundation
import MBoxes
@testable import MarriottDiscover

final class MockContentService: DiscoverContentService, DailyPosterContentService, @unchecked Sendable {
    let mbox: MBoxes.Mbox.Name = ""
    
    var campaignPage: (() async throws -> NativeCampainPageModel)!
    var discoverModel: (() async throws -> DiscoverModel)!
    var dailyPosters: (() async throws -> [DiscoverDailyPosterModel])!
    var brandCampaigns: (() async throws -> [BrandCampaignModel])!
    
    @concurrent func fetchNativeCampaignPage() async throws -> NativeCampainPageModel {
        return try await campaignPage()
    }
    
    @concurrent func fetchDiscover() async throws -> DiscoverModel {
        return try await discoverModel()
    }
    
    @concurrent func fetchBrandCampaigns() async throws -> [MarriottDiscover.BrandCampaignModel] {
        return try await brandCampaigns()
    }
    
    @concurrent func fetchDailyPosters() async throws -> [MarriottDiscover.DiscoverDailyPosterModel] {
        return try await dailyPosters()
    }
}
