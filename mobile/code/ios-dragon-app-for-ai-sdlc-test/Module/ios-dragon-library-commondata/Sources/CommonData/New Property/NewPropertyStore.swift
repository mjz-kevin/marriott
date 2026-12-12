//
//  NewPropertyStore.swift
//  CommonData
//
//  Created by Nobel on 2026/1/14.
//

import Foundation
import SwiftData
import UXL

public actor NewPropertyStore: ModelActor {
    let propertyService: NewPropertyService
    public nonisolated let modelExecutor: any SwiftData.ModelExecutor
    public nonisolated let modelContainer: SwiftData.ModelContainer
    
    public init(fetcher: FetcherAsync) {
        let modelContainer = try! ModelContainer(for: Property.self, configurations: .init())
        let modelContext = ModelContext(modelContainer)
        
        self.propertyService = NewPropertyService(fetcher: fetcher)
        self.modelExecutor = DefaultSerialModelExecutor(modelContext: modelContext)
        self.modelContainer = modelContainer
    }
    
    public func persistentIdentifier(for id: String) throws -> PersistentIdentifier {
        let uppercased = id.uppercased()
        let fetchDescriptor = FetchDescriptor<Property>(
            predicate: #Predicate { $0.id == uppercased }
        )
        
        if let id = try? modelContext.fetchIdentifiers(fetchDescriptor).first {
            return id
        } else {
            let property = Property(id: id)
            try insert(property)
            return property.persistentModelID
        }
    }
    
    // Return data bit by bit
    public func persistentIdentifieres(for ids: [String]) throws -> [PersistentIdentifier] {
        let idIndexes: [String: Int] = Dictionary(ids.enumerated().map({ ($0.element, $0.offset) })) { first, _ in first }
        return try ids.map(persistentIdentifier(for:))
    }
    
    func insert(_ property: Property) throws {
        modelContext.insert(property)
        try modelContext.save()
    }
    
    // Return data bit by bit
    public func persistentIdentifieres(for ids: Set<String>) throws -> Set<PersistentIdentifier> {
        let targetIds = Set(ids.map { $0.uppercased() })
        // 1. Fetch data remotely
//         fetchBasicInfo(for: targetIds)
        
        // 2. Check database
        let fetchDescriptor = FetchDescriptor<Property>(
            predicate: #Predicate { property in
                targetIds.contains { property.id.localizedStandardContains($0) }
            }
        )
        let storedProperties = try modelContext.fetch(fetchDescriptor)
        let notStoredPropertyIds = targetIds.subtracting(
            Set(storedProperties.map(\.id).map { $0.uppercased() })
        )
        if notStoredPropertyIds.isEmpty {
            return Set(storedProperties.map(\.persistentModelID))
        } else {
            // Create new property for not stored property id
            // Once fetched data remotely, refresh the data
            _ = notStoredPropertyIds.map { modelContext.insert(Property(id: $0)) }
            try modelContext.save()
            return try Set(modelContext.fetch(fetchDescriptor).map(\.persistentModelID))
        }
    }
    
    public func updateRestaurants(for id: String, limit: Int, offset: Int) async throws {
        let restaurants = try await propertyService.propertyRestaurants(propertyId: id, limit: limit, offset: offset)
        try Task.checkCancellation()
        
        let property = try property(for: id)
        property.restaurants = restaurants.restaurants(propertyId: property.id)
        try modelContext.save()
    }
    
    public func updateAdditionalInformation(for id: String, categories: [Property.AdditionalInformationCategory]) async throws {
        let fragment = try await propertyService.additionalInfo(for: id, categories: categories)
        try Task.checkCancellation()
        let property = try property(for: id)
        property.update(from: fragment)
        try modelContext.save()
    }
    
    public func updateAttributes(for id: String) async throws {
        let attributes = try await propertyService.attributes(propertyId: id)
        try Task.checkCancellation()
        
        let property = try property(for: id)
        property.attributes = attributes.compactMap { $0.mapToPropertyAttribute() }
        try modelContext.save()
    }
    
    public func fetchBasicInfo(for id: String) async throws {
        try await fetchBasicInfo(for: [id])
    }
    
    public func fetchStarRating(for id: String) async throws {
        try await fetchStarRating(for: [id])
    }
    
    public func fetchStarRating(for ids: Set<String>) async throws {
        let result = await BazaarVoiceService.shared.fetchRatings(for: Array(ids))
        for propertyId in ids {
            let property = try property(for: propertyId)
            property.starRating = result[propertyId]?.averageRating
        }
        try modelContext.save()
    }
    
    public func fetchBasicInfo(for ids: Set<String>) async throws {
        Task {
            try? await self.fetchStarRating(for: ids)
        }
        
        let propertyInfos = try await propertyService.propertyBasicInfo(for: Array(ids))
        for propertyInfo in propertyInfos {
            let propertyId: String = propertyInfo.id
            let property = try await self.property(for: propertyId)
            property.update(from: propertyInfo)
            if let media = propertyInfo.asHotel?.media {
                property.update(from: media, shouldUpdateGallery: true)
            }
        }
        try modelContext.save()
    }
}

extension NewPropertyStore {
    private func properties(for ids: Set<String>) throws -> Set<Property> {
        try Set(
            ids.map { id -> Property in
                try property(for: id)
            }
        )
    }
    
    private func property(for id: String) throws -> Property {
        let result = try persistentIdentifier(for: id)
        guard let property = modelContext.model(for: result) as? Property else {
            let property = Property(id: id)
            try insert(property)
            return property
        }
        return property
    }
}

extension NewPropertyStore {
    @MainActor public func updateBasicInfo(for property: Property) async throws {
        Task { @MainActor in
            await updateStarRate(for: property)
        }
        
        guard let propertyInfo = try await propertyService
            .propertyBasicInfo(for: [property.id])
            .first(where: { $0.id == property.id }) else {
            return
        }
        
        property.update(from: propertyInfo)
        if let media = propertyInfo.asHotel?.media {
            property.update(from: media, shouldUpdateGallery: true)
        }
    }

    @MainActor func updateStarRate(for property: Property) async {
        let result = await BazaarVoiceService.shared.fetchRatings(for: [property.id])
        if let averageRating = result[property.id]?.averageRating {
            property.starRating = averageRating
        }
    }
    
    @MainActor public func updateAttributes(for property: Property) async throws {
        let attributes = try await propertyService.attributes(propertyId: property.id)
        try Task.checkCancellation()

        property.attributes = attributes.compactMap { $0.mapToPropertyAttribute() }
    }

    @MainActor public func updateAdditionalInformation(
        for property: Property,
        categories: [Property.AdditionalInformationCategory]
    ) async throws {
        let fragment = try await propertyService.additionalInfo(for: property.id, categories: categories)
        try Task.checkCancellation()

        property.update(from: fragment)
    }

    @MainActor public func updateRestaurants(for property: Property, limit: Int, offset: Int) async throws {
        let restaurants = try await propertyService.propertyRestaurants(
            propertyId: property.id,
            limit: limit,
            offset: offset
        )
        try Task.checkCancellation()

        property.restaurants = restaurants.restaurants(propertyId: property.id)
    }
}

extension NewPropertyStore {
    @MainActor
    public func propertiesOnMainContext(for ids: [String]) async throws -> [Property] {
        let persistentIds = try await persistentIdentifieres(for: ids)
        return try propertiesOnMainContext(for: persistentIds)
    }
    
    @MainActor
    public func propertiesOnMainContext(for persistentIds: [PersistentIdentifier]) throws -> [Property] {
        let properties = try propertiesOnMainContext(for: Set(persistentIds))
        let indexes = Dictionary.init(persistentIds.enumerated().map { ($0.element, $0.offset) }, uniquingKeysWith: { first, _ in first })
        return properties.sorted { p0, p1 in
            (indexes[p0.persistentModelID] ?? 0) < (indexes[p1.persistentModelID] ?? 0)
        }
    }
    
    @MainActor
    public func propertiesOnMainContext(for persistentIds: Set<PersistentIdentifier>) throws -> Set<Property> {
        return Set(
            try modelContainer.mainContext.fetch(FetchDescriptor<Property>(
                predicate: #Predicate { persistentIds.contains($0.persistentModelID) }
            ))
        )
    }

    @MainActor
    public func propertyOnMainContext(for id: String) async throws -> Property {
        let persistentId = try await persistentIdentifier(for: id)
        return try propertyOnMainContext(for: persistentId)
    }
    
    @MainActor
    public func propertyOnMainContext(for persistentId: PersistentIdentifier) throws -> Property {
        guard let property = modelContainer.mainContext.model(for: persistentId) as? Property else {
            throw NSError(domain: "Invalid Model", code: -1)
        }
        return property
    }
}
