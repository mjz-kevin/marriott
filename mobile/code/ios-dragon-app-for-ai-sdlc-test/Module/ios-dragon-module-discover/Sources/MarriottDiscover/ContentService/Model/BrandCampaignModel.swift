//
//  BrandCampaignModel.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/28.
//  

import Foundation
import MBoxes
import Common

struct BrandCampaignModel: MboxComponent {
    let tracking: Tracking?
    let image: URL?
    let headline: String?
    let body: String?
    let destination: URL?
    let expirationDate: Date?
}

extension Array: @retroactive MboxComponent where Element == BrandCampaignModel {
    
}
