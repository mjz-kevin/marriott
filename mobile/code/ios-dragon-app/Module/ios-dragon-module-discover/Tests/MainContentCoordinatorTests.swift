//
//  MainContentCoordinatorTests.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/10/31.
//  

import Testing
import Foundation
import Synchronization
@testable import MarriottDiscover

@Suite("MainContentCoordinatorTests")
@MainActor struct MainContentCoordinatorTests {
    let dateFormatter: ISO8601DateFormatter = ISO8601DateFormatter()
    
    @Test func `test no-member should not see red dot`() async {
        let contentService = MockContentService()
        
        let travelIns: [DiscoverTravelInsModel.Content] = Array(
            repeating: .layered(
                DiscoverTravelInsModel.Content.LayeredItem.init(
                    tracking: nil,
                    layoutHint: .layered,
                    postDate: dateFormatter.date(from: "2022-12-03T18:13:00+08:00")!,
                    expirationDate: nil,
                    tag: nil,
                    image: nil,
                    title: nil,
                    subTitle: nil,
                    destination: nil
                )
            ),
            count: 4
        )

        contentService.dailyPosters = { return [] }
        contentService.discoverModel = {
            return DiscoverModel(
                destination: nil,
                travelIns: DiscoverTravelInsModel(content: travelIns)
            )
        }
        
        let viewModel = InspirationViewModel(
            customerId: nil,
            date: dateFormatter.date(from: "2022-12-04T18:13:00+08:00")!,
            contentService: contentService
        )
        
        let mainContentCoordinator = MainContentCoordinator(inspirationViewModel: viewModel, contentService: contentService)
        await viewModel.fetch()
        #expect(mainContentCoordinator.containsNewContent == false)
    }
    
    @Test func `test red dot should be gone when inspiration view appears`() async {
        let contentService = MockContentService()
        
        contentService.dailyPosters = { return [] }
        contentService.discoverModel = {
            return DiscoverModel(
                destination: nil,
                travelIns: DiscoverTravelInsModel(
                    content: Array(
                        repeating: .layered(
                            DiscoverTravelInsModel.Content.LayeredItem.init(
                                tracking: nil,
                                layoutHint: .layered,
                                postDate: dateFormatter.date(from: "2022-12-03T18:13:00+08:00")!,
                                expirationDate: nil,
                                tag: nil,
                                image: nil,
                                title: nil,
                                subTitle: nil,
                                destination: nil
                            )
                        ),
                        count: 4
                    )
                )
            )
        }
        
        let viewModel = InspirationViewModel(
            customerId: "test id",
            date: dateFormatter.date(from: "2022-12-04T18:13:00+08:00")!,
            contentService: contentService,
            userDefaults: UserDefaults(suiteName: UUID().uuidString)!
        )
        
        let mainContentCoordinator = MainContentCoordinator(inspirationViewModel: viewModel, contentService: contentService)
        await viewModel.fetch()
        #expect(mainContentCoordinator.containsNewContent)
        
        viewModel.appeared = true
        #expect(mainContentCoordinator.containsNewContent == false)
    }
    
    @Test func `test automatical fetch with construction`() async {
        let contentService = MockContentService()
        contentService.dailyPosters = {
            return []
        }
        contentService.discoverModel = {
            return DiscoverModel(
                destination: nil,
                travelIns: DiscoverTravelInsModel(content: [])
            )
        }
        contentService.brandCampaigns = {
            return []
        }
        
        let viewModel = InspirationViewModel(
            customerId: "test id",
            date: dateFormatter.date(from: "2022-12-04T18:13:00+08:00")!,
            contentService: contentService,
            userDefaults: UserDefaults(suiteName: UUID().uuidString)!
        )
        
        let fetched = await withCheckedContinuation { continuation in
            let mutex: Mutex<CheckedContinuation<Bool, Never>?> = Mutex(continuation)
            let coordinator = MainContentCoordinator(inspirationViewModel: viewModel, contentService: contentService)
            _ = withObservationTracking({ coordinator.inspirationViewModel.isLoading }) {
                mutex.withLock { continuation in
                    continuation?.resume(returning: true)
                    continuation = nil
                }
                
                print(coordinator)
            }
            Task { @MainActor in
                try await Task.sleep(for: .seconds(6))
                
                mutex.withLock { continuation in
                    continuation?.resume(returning: false)
                    continuation = nil
                }
            }
        }
        #expect(fetched)
    }
}
