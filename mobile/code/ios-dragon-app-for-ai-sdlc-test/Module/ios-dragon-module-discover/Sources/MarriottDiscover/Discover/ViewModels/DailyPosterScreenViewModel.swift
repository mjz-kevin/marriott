//
//  File.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/22.
//  

import Foundation
import Observation
import CommonUI
import MBoxes
import UIKit
import Common
import CommonData

@MainActor
@Observable
class DailyPosterScreenViewModel {
    @ObservationIgnored let dateFormatter: DateFormatter = {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy.M.d"
        return dateFormatter
    }()
    
    let fetchDailyPosters: OnceAction<DiscoverDailyPosterModel?, Error>
    let viewManager: DailyPosterPresentationViewManager
    let service: any DailyPosterContentService
    
    let date: Date
    
    var dailyPoster: DiscoverDailyPosterModel
    var dateString: String {
        dateFormatter.string(from: date)
    }
    
    var isLoading: Bool = true
    var showWishlistModal: Bool = false
    var isInWishlist: Bool = false
    var isCheckingWishlist: Bool = false
    
    private(set) var isViewed: Bool = false
    
    @ObservationIgnored weak var wishlistManager: PropertyWishlistManager? {
        didSet {
            guard let mashaCode = dailyPoster.mashaCode, let wishlistManager else { return }
            Task {
                isInWishlist = await wishlistManager.isPropertyInWishlist(propertyId: mashaCode)
            }
        }
    }
    
    init(
        date: Date = .now,
        customerId: String?,
        userDefaults: UserDefaults = .standard,
        service: any DailyPosterContentService = DiscoverMboxContentService()
    ) {
        self.date = date
        self.dailyPoster = Self.fallbackDailyPoster()
        self.viewManager = DailyPosterPresentationViewManager(customerId: customerId, userDefaults: userDefaults)
        self.service = service
        self.fetchDailyPosters = OnceAction<DiscoverDailyPosterModel?, Error> {
            func matchDailyPoster(in dailyPosters: [DiscoverDailyPosterModel]) -> DiscoverDailyPosterModel? {
                let day = Calendar.current.component(.day, from: date)
                return dailyPosters.first { $0.dayOfMonth == day }
            }
            
            let dailyPosters = try await service.fetchDailyPosters()
            return matchDailyPoster(in: dailyPosters)
        }
        
        isViewed = viewManager.isCheckedout(date)
    }
    
    func fetch() async {
        isLoading = true
        defer { isLoading = false }
        
        let dailyPoster = try? await fetchDailyPosters.perform()
        guard let dailyPoster else { return }
        
        if let mashaCode = dailyPoster.mashaCode {
            self.isInWishlist = await wishlistManager?.isPropertyInWishlist(propertyId: mashaCode) ?? false
        }
        self.dailyPoster = dailyPoster
    }
    
    func recordPresentation(date: Date = Date.now) {
        guard viewManager.isCheckedout(date) == false else { return }
        viewManager.record(date: date)
        
        isViewed = viewManager.isCheckedout(date)
    }
}

extension DailyPosterScreenViewModel {
    static func fallbackDailyPoster() -> DiscoverDailyPosterModel {
        return DiscoverDailyPosterModel(
            tracking: Tracking(
                analyticsName: "jzhrzEvergreen",
                analyticsCategory: "booking",
                metaTags: "CN-jzhrzEvergreen"
            ),
            dayOfMonth: 0,
            mashaCode: "JZHRZ",
            brandCode: "JZHRZ",
            description: "在日赛谷的云雾与山影间，遇见一段静谧而奢雅的时光。",
            image: URL(string: "bundleimage:///Fallback/fallback_image_rz-rcr-rissai-valley-39668-18383"),
            hotelName: "日赛谷丽思卡尔顿隐世酒店",
            destination: URL(string: "marriottcn://mobile?fid=HI&m=jzhrz"),
            aiContent: nil
        )
    }
}
