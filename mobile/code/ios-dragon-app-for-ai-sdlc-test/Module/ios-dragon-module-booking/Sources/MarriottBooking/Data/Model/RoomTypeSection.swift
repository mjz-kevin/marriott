//
//  RoomTypeSection.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/8/4.
//

import Foundation
import Observation

struct RoomTypeItem: OptionalListItem {
    let id: String
    let title: String
    var isSelected: Bool = false

    init(id: String = UUID().uuidString, title: String, isSelected: Bool = false) {
        self.id = id
        self.title = title
        self.isSelected = isSelected
    }
}

@Observable
@MainActor
final class RoomTypeSection: OptionalListItem {
    let id: String
    let title: String
    var sectionList: [RoomTypeItem]
    
    var selectedItemsCount: Int {
        sectionList.filter { $0.isSelected }.count
    }
    
    init(id: String = UUID().uuidString, title: String, sectionList: [RoomTypeItem]) {
        self.id = id
        self.title = title
        self.sectionList = sectionList
    }
    
    nonisolated static func == (lhs: RoomTypeSection, rhs: RoomTypeSection) -> Bool {
        lhs.id == rhs.id
    }
    
    nonisolated func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }
}
