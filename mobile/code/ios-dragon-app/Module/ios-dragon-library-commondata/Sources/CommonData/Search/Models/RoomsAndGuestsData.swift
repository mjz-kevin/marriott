//
//  RoomsAndGuestsData.swift
//  CommonData
//
//  Created by Bain Kennedy on 8/18/25.
//

import Foundation

/// Lightweight data structure for rooms and guests information
/// Used for cross-module data sharing without Observable dependencies
public struct RoomsAndGuestsData: Codable, Equatable, Hashable, Sendable {
    public var roomsCount: Int
    public var adultsCount: Int
    public var childrenCount: Int
    public var childrenAges: [Int]
    public var hasPets: Bool
    
    public init(
        roomsCount: Int = 1,
        adultsCount: Int = 1,
        childrenCount: Int = 0,
        childrenAges: [Int] = [],
        hasPets: Bool = false
    ) {
        self.roomsCount = roomsCount
        self.adultsCount = adultsCount
        self.childrenCount = childrenCount
        self.childrenAges = childrenAges
        self.hasPets = hasPets
    }
    
    public var totalGuestsCount: Int {
        childrenCount + adultsCount
    }
}
