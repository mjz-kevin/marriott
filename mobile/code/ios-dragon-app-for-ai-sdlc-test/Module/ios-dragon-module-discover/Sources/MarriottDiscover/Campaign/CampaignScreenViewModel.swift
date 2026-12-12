//
//  CampaignScreenViewModel.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/16.
//

import Observation

@MainActor
@Observable
class CampaignScreenViewModel {
    let service: any CampaignContentService
    
    var campaign: NativeCampainPageModel?
    var isLoading: Bool { campaign == nil }
    
    init(service: any CampaignContentService) {
        self.service = service
    }
    
    func fetchData() async throws {
        campaign = try await service.fetchNativeCampaignPage()
    }
}
