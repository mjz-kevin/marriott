//
//  MboxName.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/16.
//

import MBoxes

extension Mbox.Name {
    
#if DEBUG
    static let CNAPP_DailyPoster_iOS: Self = "CNAPP_DailyPoster_iOS_Dev"
    static let CNAPP_Destination_iOS: Self = "CNAPP_Destination_iOS_Dev"
    static let CNAPP_TravelIns_iOS: Self = "CNAPP_TravelIns_iOS_Dev"
    static let CNAPP_Discover_Brand_iOS: Self = "CNAPP_Discover_Brand_iOS_Dev"
#else
    static let CNAPP_DailyPoster_iOS: Self = "CNAPP_DailyPoster_iOS_Prod"
    static let CNAPP_Destination_iOS: Self = "CNAPP_Destination_iOS_Prod"
    static let CNAPP_TravelIns_iOS: Self = "CNAPP_TravelIns_iOS_Prod"
    static let CNAPP_Discover_Brand_iOS: Self = "CNAPP_Discover_Brand_iOS_Prod"
#endif
}
