//
//  SearchCriteriaRoomsAndGuests+Additional.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/18.
//

import SwiftUI
import CommonData

extension NewSearchCriteria.RoomsAndGuests {
    func formatted() -> String {
        var localizedStringResources: [LocalizedStringResource] = [
            .searchCriteriaRooms(count: roomsCount),
            .searchCriteriaGuests(count: totalGuestsCount)
        ]
        if hasPets {
            localizedStringResources.append(.searchCriteriaPet)
        }
        return localizedStringResources.map { String(localized: $0) }.joined(separator: "，")
    }
}
