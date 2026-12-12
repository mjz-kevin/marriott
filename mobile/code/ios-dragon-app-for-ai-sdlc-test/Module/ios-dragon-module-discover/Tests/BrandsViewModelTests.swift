//
//  File.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/12/3.
//  

import Testing
import Foundation
import Synchronization
@testable import MarriottDiscover

@Suite("BrandsViewModelTests")
struct BrandsViewModelTests {
    let contentService = MockContentService()
    
    @Test func `test parallel fetching call should be fenced to first one`() async {
        let brandCampaignsFetchingCount: Mutex<Int> = Mutex<Int>(0)
        
        contentService.brandCampaigns = {
            try await Task.sleep(for: .seconds(0.2))
            brandCampaignsFetchingCount.withLock { value in
                value += 1
            }
            return []
        }
        
        let viewModel = await BrandsViewModel(contentService: contentService)
        await withTaskGroup { group in
            for _ in 0..<5 {
                group.addTask {
                    await viewModel.fetch()
                }
            }
        }
        #expect(brandCampaignsFetchingCount.withLock(\.self) == 1)
    }
}
