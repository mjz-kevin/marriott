//
//  RoomListFilterModel.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/9/26.
//
import Foundation
import Observation

enum RoomListOfferScope {
    case allRooms
    case validOffers
}

@MainActor
@Observable
final class RoomListFilterModel: Sendable {
    //room type filter
    @ObservationIgnored var roomTypeSections: [RoomTypeSection] = []
    @ObservationIgnored var chosenRoomTypeFilters: [RoomTypeSection] = []
    // one copy of the room to keep the original room data
    @ObservationIgnored var allRooms: [Room] = []
    
    var rooms: [Room]?
    var offerScope: RoomListOfferScope = .allRooms
    
    var isRoomTypeVisible: Bool {
        !roomTypeSections.isEmpty
    }
    var filteredRoomTypeItemsCount: Int {
        chosenRoomTypeFilters.reduce(0) { partialResult, section in
            partialResult + section.sectionList.filter { $0.isSelected }.count
        }
    }
    
    func filterRooms(_ filters: [RoomTypeSection] = [], offerClusterCode: String = "") {
        chosenRoomTypeFilters = filters
        applyFilters(offerClusterCode: offerClusterCode)
    }
    
    func setOfferScope(_ scope: RoomListOfferScope, offerClusterCode: String = "") {
        offerScope = scope
        applyFilters(offerClusterCode: offerClusterCode)
    }

    func initializeRoomSections(
        with roomsList: [Room],
        isLoading: Bool = false,
        offerClusterCode: String = ""
    ) {
        allRooms = roomsList
        rooms = isLoading ? nil : filteredRooms(offerClusterCode: offerClusterCode)
        
        var allRoomTypes: [String: [(String, String)]] = [:]
        allRooms.forEach { room in
            allRoomTypes.merge(room.allRoomTypes ?? [:], uniquingKeysWith: { $0 + $1 })
        }
        let allRoomTypeDictionary: [String: [String]] = allRoomTypes.compactMapValues { values in
            Array(Set(values.compactMap { $0.1 })).sorted()
        }
        roomTypeSections = allRoomTypeDictionary.compactMap {
            .init(title: $0.key, sectionList:
                    $0.value.compactMap { .init(title: $0) })
        }.sorted(by: { lhs, rhs in
            lhs.title.compare(rhs.title) == .orderedDescending
        })
    }
    
    private func applyFilters(offerClusterCode: String = "") {
        rooms = filteredRooms(offerClusterCode: offerClusterCode)
    }

    private func filteredRooms(offerClusterCode: String) -> [Room] {
        allRooms.filter { room in
            room.filterRoomType(with: chosenRoomTypeFilters) && room.matchesOfferScope(offerScope, clusterCode: offerClusterCode)
        }
    }
}

private extension Room {
    func matchesOfferScope(_ scope: RoomListOfferScope, clusterCode: String) -> Bool {
        switch scope {
        case .allRooms:
            return true
        case .validOffers:
            guard !clusterCode.isEmpty else { return true }
            return hasOfferRate(matching: clusterCode)
        }
    }
}
