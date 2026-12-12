//
//  DailyPosterScreenViewModel.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/15.
//  

import Testing
import Foundation
@testable import MarriottDiscover

@Suite("DailyPosterScreenViewModelTest")
struct DailyPosterScreenViewModelTest {
    let dateFormatter: ISO8601DateFormatter = ISO8601DateFormatter()
    let contentService = MockContentService()
    
    @Test("Post Date String")
    @MainActor func dateStringFormat() throws {
        let `2022-12-02` = dateFormatter.date(from: "2022-12-02T18:13:00+08:00")!
        let `2022-08-11` = dateFormatter.date(from: "2022-08-11T18:13:00+08:00")!
        
        contentService.dailyPosters = { return [] }
        
        #expect(
            DailyPosterScreenViewModel(
                date: `2022-12-02`,
                customerId: "test id",
                service: contentService
            ).dateString == "2022.12.2"
        )
        #expect(DailyPosterScreenViewModel(
            date: `2022-08-11`,
            customerId: "test id",
            service: contentService
        ).dateString == "2022.8.11")
    }
    
    @Test func `test daily poster not match case`() async {
        let `2022-12-03` = dateFormatter.date(from: "2022-12-03T18:13:00+08:00")!
        contentService.dailyPosters = {
            return [
                DiscoverDailyPosterModel(
                    tracking: nil,
                    dayOfMonth: 2,
                    mashaCode: nil,
                    brandCode: "SZ",
                    description: "",
                    image: nil,
                    hotelName: "上海外滩瑞吉酒店",
                    destination: nil,
                    aiContent: nil
                ),
                DiscoverDailyPosterModel(
                    tracking: nil,
                    dayOfMonth: 4,
                    mashaCode: nil,
                    brandCode: "AK",
                    description: "",
                    image: nil,
                    hotelName: "上海外滩瑞吉酒店",
                    destination: nil,
                    aiContent: nil
                )
            ]
        }
        
        let viewModel = await DailyPosterScreenViewModel(
            date: `2022-12-03`,
            customerId: "test id",
            service: contentService
        )
        await viewModel.fetch()
        
        #expect(await viewModel.dailyPoster.dayOfMonth == 0)
        #expect(await viewModel.dailyPoster.mashaCode == "JZHRZ")
    }
    
}
