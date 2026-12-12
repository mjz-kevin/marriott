//
//  TripContentService.swift
//  MarriottTrips
//
//  Created by mhou516 on 2026/3/6.
//

import MBoxes
import CommonData

protocol TripContentService: Sendable {
    func fetchTripExclusiveOffers() async throws -> [RecommendForYouModel]
}

enum TripMBoxName: String {
    case tripExclusiveOffers = "CNAPP_Trips_Promotions_iOS"

    var name: Mbox.Name {
#if DEBUG
        var suffix: String = "_Dev"
#else
        var suffix: String = "_Prod"
#endif
        return .init(stringLiteral: rawValue.appending(suffix))
    }
}

final class TripContentServiceImpl: TripContentService {
    func fetchTripExclusiveOffers() async throws -> [RecommendForYouModel] {
        let models: ContentBaseModel<RecommendForYouModel> = try await Mbox.shared.fetchMBox(with: .init(name: TripMBoxName.tripExclusiveOffers.name))
        return (models.lineupItems?.first?.sourceContent ?? []).filter {
            !$0.isExpired
        }
    }
}
