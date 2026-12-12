//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/21.
//  

import Foundation
import MBoxes

extension Mbox.Name {
#if DEBUG
    static let CNAPP_HomeHero_iOS: Self = "CNAPP_HomeHero_iOS_Dev"
    static let CNAPP_Home_AltSearch_iOS: Self = "CNAPP_Home_AltSearch_iOS_Dev"
    static let CNAPP_RecommendForYou_iOS: Self = "CNAPP_Home_MarriottPromo_iOS_Dev"
#else
    static let CNAPP_HomeHero_iOS: Self = "CNAPP_HomeHero_iOS_Prod"
    static let CNAPP_Home_AltSearch_iOS: Self = "CNAPP_Home_AltSearch_iOS_Prod"
    static let CNAPP_RecommendForYou_iOS: Self = "CNAPP_Home_MarriottPromo_iOS_Prod"
#endif
}
