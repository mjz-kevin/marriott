//
//  PaginationInfo.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/30/26.
//

import Foundation

struct PaginationInfo {
    let hasNextPage: Bool
    let currentOffset: Int
    let nextOffset: Int?
    let lastItemId: String?
    
    init(hasNextPage: Bool, currentOffset: Int, nextOffset: Int?, lastItemId: String? = nil) {
        self.hasNextPage = hasNextPage
        self.currentOffset = currentOffset
        self.nextOffset = nextOffset
        self.lastItemId = lastItemId
    }
    
    /// Initialize from PageInfoFragment
    init(from pageInfo: TripsUXLGraph.IOSChinaTripsPageInfoFragment?, lastItemId: String? = nil) {
        self.hasNextPage = pageInfo?.hasNextPage ?? false
        self.currentOffset = pageInfo?.currentOffset ?? 0
        self.nextOffset = pageInfo?.nextOffset
        self.lastItemId = lastItemId
    }
    
    /// Default initial state
    static let initial = PaginationInfo(hasNextPage: true, currentOffset: 0, nextOffset: 0, lastItemId: nil)
}
