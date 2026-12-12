//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/24.
//  

import Foundation
import CommonData
import Synchronization

@Observable
final class RecentSearchStore: Sendable {
    static let _default = Mutex(RecentSearchStore(altCustomerId: nil))
    static var `default`: RecentSearchStore {
        _default.withLock(\.self)
    }
    
    struct Search: Codable, Sendable, Equatable {
        private let searchCriteria: NewSearchCriteria
        let timestamp: Date
        
        var searchCriteriaId: UUID {
            searchCriteria.id
        }
        var label: String {
            searchCriteria.label
        }
        var searchFactor: NewSearchCriteria.SearchFactor {
            searchCriteria.searchFactor
        }
        var dates: NewSearchCriteria.Dates {
            searchCriteria.dates
        }
        var roomsAndGuests: NewSearchCriteria.RoomsAndGuests {
            searchCriteria.roomsAndGuests
        }
        var sortOption: NewSearchCriteria.SortOption {
            searchCriteria.sortOption
        }
        var currency: String? {
            searchCriteria.currency
        }
        
        init(searchCriteria: NewSearchCriteria, timestamp: Date) {
            self.searchCriteria = searchCriteria
            self.timestamp = timestamp
        }
    }
    
    @MainActor private(set) var seaches: [Search] = []
    
    let altCustomerId: String?
    let fileName: String
    var fileManager: FileManager { FileManager.default }
    
    init(altCustomerId: String?) {
        self.altCustomerId = altCustomerId
        self.fileName = (altCustomerId ?? "Default") + ".json"
        
        Task { @MainActor in
            self.seaches = try await load()
        }
    }
    
    func add(_ searchCriteria: NewSearchCriteria) async throws {
        guard !searchCriteria.isNearbySearch else { return }
        
        var temp = await seaches
        let search = Search(searchCriteria: searchCriteria, timestamp: .now)
        if let index = await temp.firstIndex(where: { $0.searchCriteriaId == searchCriteria.id }) {
            temp[index] = search
        } else {
            temp.append(search)
        }
        temp.sort(by: { $0.timestamp > $1.timestamp })
        temp = Array(temp.prefix(5))
        
        try await store(temp)
        
        await MainActor.run {
            self.seaches = temp
        }
    }
    
    func add(_ searchCriteria: NewSearchCriteria) {
        Task.detached {
            try? await self.add(searchCriteria)
        }
    }
    
    @concurrent func store(_ searches: [Search]) async throws {
        try fileManager.createFile(atPath: fileURL().path(), contents: JSONEncoder().encode(searches))
    }
    
    @concurrent func remove(_ searchCriteriaId: UUID) async throws {
        var temp = await seaches
        temp.removeAll(where: { $0.searchCriteriaId == searchCriteriaId })
        
        try await store(temp)
        
        await MainActor.run {
            self.seaches = temp
        }
    }
    
    @concurrent func removeAll() async throws {
        try fileManager.removeItem(at: fileURL())
        
        await MainActor.run {
            self.seaches = []
        }
    }
    
    private func fileURL() throws -> URL {
        let cachesDirectory = try fileManager.url(for: .cachesDirectory, in: .userDomainMask, appropriateFor: nil, create: true)
        let recentSeaches = cachesDirectory.appending(path: "RecentSeaches")
        if fileManager.fileExists(atPath: recentSeaches.path()) == false {
            try fileManager.createDirectory(at: recentSeaches, withIntermediateDirectories: true)
        }
        return recentSeaches.appending(path: fileName)
    }
    
    func load() throws -> [Search] {
        return try load(from: fileURL())
    }
    
    func load(from url: URL) throws -> [Search] {
        let data = try Data(contentsOf: url)
        return try JSONDecoder().decode([Search].self, from: data)
    }
}

extension NewSearchCriteria {
    init(search: RecentSearchStore.Search) {
        self.init(
            id: search.searchCriteriaId,
            label: search.label,
            searchFactor: search.searchFactor,
            dates: search.dates,
            roomsAndGuests: search.roomsAndGuests,
            sortOption: search.sortOption,
            currency: search.currency
        )
    }
    
    @MainActor
    func isRecentlySearch(in store: RecentSearchStore) -> Bool {
        store.seaches.contains { $0.searchCriteriaId == id }
    }
}
