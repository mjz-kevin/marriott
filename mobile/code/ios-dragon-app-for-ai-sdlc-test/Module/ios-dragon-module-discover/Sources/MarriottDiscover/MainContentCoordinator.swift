//
//  File.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/11/17.
//  

import Foundation
import Observation
import UXL

@Observable
@MainActor
public class MainContentCoordinator {
    @ObservationIgnored let contentService: any (DiscoverContentService & DailyPosterContentService)
    let inspirationViewModel: InspirationViewModel
    @ObservationIgnored var loyaltyViewModel: LoyaltyViewModel
    @ObservationIgnored let brandsViewModel: BrandsViewModel
    @ObservationIgnored var customerId: String? {
        inspirationViewModel.customerId
    }
    
    public var containsNewContent: Bool {
        if inspirationViewModel.appeared {
            return false
        } else {
            let newItemsCount = (inspirationViewModel.topTravelInsSection + inspirationViewModel.bottomTravelInsSection)
                .count(where: \.isNew)
            return 0 < newItemsCount
        }
    }

    init(inspirationViewModel: InspirationViewModel, contentService: any (DiscoverContentService & DailyPosterContentService)) {
        self.inspirationViewModel = inspirationViewModel
        self.loyaltyViewModel = LoyaltyViewModel(service: LocalCMSService())
        self.brandsViewModel = BrandsViewModel(contentService: contentService)
        self.contentService = contentService
        Task.detached { [weak self] in await self?.fetch() }
    }
    
    public convenience init(customerId: String? = nil) {
        self.init(customerId: customerId, contentService: DiscoverMboxContentService())
    }
    
    convenience init(customerId: String? = nil, contentService: any (DiscoverContentService & DailyPosterContentService)) {
        self.init(
            inspirationViewModel: InspirationViewModel(
                customerId: customerId,
                contentService: contentService,
                userDefaults: UserDefaults.forUser(altCustomerId: customerId)
            ),
            contentService: contentService
        )
    }
    
    public convenience init(
        dailyPosterJson: @escaping @Sendable () async -> String = { "" },
        destinationsJson: @escaping @Sendable () async -> String = { "" },
        travelInJson: @escaping @Sendable () async -> String = { "" },
        brandCampignsJson: @escaping @Sendable () async -> String = { "" },
    ) {
        self.init(contentService: DiscoverJSONContentService(
            dailyPosterJson: dailyPosterJson,
            destinationsJson: destinationsJson,
            travelInJson: travelInJson,
            brandCampaignsJson: brandCampignsJson,
        ))
    }
    
    public func fetch() async {
        await inspirationViewModel.fetch()
    }
}
