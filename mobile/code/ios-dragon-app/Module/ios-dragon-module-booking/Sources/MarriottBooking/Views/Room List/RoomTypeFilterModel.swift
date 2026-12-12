//
//  RoomTypeFilterModel.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/8/6.
//
import Foundation

@MainActor
final class RoomTypeFilterModel: Sendable {
    var sections: [RoomTypeSection]
    var tempSelectedSections: [Int: RoomTypeSection] = [:]
    var sectionCount: Int {
        sections.count
    }
    
    var selectedFilterTypes: [RoomTypeSection] {
        sections
    }
    
    init(sections: [RoomTypeSection]) {
        self.sections = sections
    }
    
    func confirmSelectSections() {
        tempSelectedSections.forEach { (key, value) in
            sections[key] = value
        }
    }
    
    func clearFilters() {
        sections.forEach { section in
            section.sectionList = section.sectionList.compactMap { item in
                    .init(title: item.title, isSelected: false)
            }
        }
        tempSelectedSections = [:]
    }
}
