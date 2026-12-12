//
//  DiscoverDailyPosterModel.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/15.
//

import Foundation
import MBoxes
import Common

struct DiscoverDailyPosterModel: MboxComponent {
    let tracking: Tracking?
    let dayOfMonth: Int?
    let mashaCode: String?
    let brandCode: String?
    let description: String?
    let image: URL?
    let hotelName: String?
    let destination: URL?
    let aiContent: Bool?
}

extension DiscoverDailyPosterModel: Identifiable {
    var id: Int {
        dayOfMonth ?? 0
    }
}
