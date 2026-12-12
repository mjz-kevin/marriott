//
//  PropertyCacheService.swift
//  CommonData
//
//  Actor-based SwiftData property cache operations for thread-safe access
//

import Foundation
import SwiftData
import CoreLocation

public actor PropertyCacheService {
    let modelContainer: ModelContainer
    let modelContext: ModelContext
    
    nonisolated let executor: any ModelExecutor
    
    public init(container: ModelContainer) {
        self.modelContainer = container
        
        let context = ModelContext(modelContainer)
        
        self.modelContext = context
        self.executor = DefaultSerialModelExecutor(modelContext: context)
    }
    
    /// Get property by ID - instant since data is already loaded
    public func getProperty(id: String) -> PropertySwiftData? {
        let descriptor = FetchDescriptor<PropertySwiftData>(
            predicate: #Predicate { $0.id == id }
        )
        return try? modelContext.fetch(descriptor).first
    }

    /// IANA timezone identifier from bundled property stub.
    public func bundledTimeZoneIdentifier(for propertyId: String) -> String? {
        getProperty(id: propertyId)?.timeZone
    }
    
    /// Get multiple properties by IDs
    public func getProperties(ids: [String]) -> [PropertySwiftData] {
        let descriptor = FetchDescriptor<PropertySwiftData>(
            predicate: #Predicate { property in
                ids.contains(property.id)
            }
        )
        return (try? modelContext.fetch(descriptor)) ?? []
    }
    
    /// Add/update individual properties (for server updates)
    public func updateProperty(_ property: PropertySwiftData) {
        if let existing = getProperty(id: property.id) {
            // Update existing
            updateExisting(existing, with: property)
        } else {
            // Insert new
            modelContext.insert(property)
        }
        
        try? modelContext.save()
    }
    
    /// Add/update multiple properties
    public func updateProperties(_ properties: [PropertySwiftData]) {
        for property in properties {
            if let existing = getProperty(id: property.id) {
                updateExisting(existing, with: property)
            } else {
                modelContext.insert(property)
            }
        }
        
        try? modelContext.save()
    }
    
    /// Search properties within radius
    public func searchNearby(coordinate: CLLocationCoordinate2D,
                      radiusMeters: Double = 50000, // 50km default
                      limit: Int = 100) -> [PropertySendable] {
        // Bounding box for initial filter (convert meters to degrees)
        let latitude = coordinate.latitude
        let longitude = coordinate.longitude
        
        let radiusKm = radiusMeters / 1000.0
        let latDelta = radiusKm / 111.0
        let lonDelta = radiusKm / (111.0 * cos(latitude * .pi / 180))
        
        let predicate = #Predicate<PropertySwiftData> { property in
            property.latitude >= latitude - latDelta &&
            property.latitude <= latitude + latDelta &&
            property.longitude >= longitude - lonDelta &&
            property.longitude <= longitude + lonDelta
        }
        
        let descriptor = FetchDescriptor<PropertySwiftData>(
            predicate: predicate,
            sortBy: [SortDescriptor(\.name)]
        )
        
        let properties = (try? modelContext.fetch(descriptor)) ?? []
        
        // Filter by actual distance and sort by distance
        return properties
            .filter { $0.distance(from: coordinate) <= radiusMeters }
            .sorted { $0.distance(from: coordinate) < $1.distance(from: coordinate) }
            .prefix(limit)
            .map { $0.sendableCopy }
    }
    
    /// Search properties by brand
    public func searchByBrand(_ brand: String) -> [PropertySendable] {
        let descriptor = FetchDescriptor<PropertySwiftData>(
            predicate: #Predicate { $0.brand == brand },
            sortBy: [SortDescriptor(\.name)]
        )
        return ((try? modelContext.fetch(descriptor)) ?? [])
            .map { $0.sendableCopy }
    }
    
    /// Search properties by city
    public func searchByCity(_ city: String) -> [PropertySendable] {
        let descriptor = FetchDescriptor<PropertySwiftData>(
            predicate: #Predicate { $0.city == city },
            sortBy: [SortDescriptor(\.name)]
        )
        return ((try? modelContext.fetch(descriptor)) ?? [])
            .map { $0.sendableCopy }
    }
    
    /// Search properties by category (star rating)
    public func searchByCategory(_ category: Int) -> [PropertySendable] {
        let descriptor = FetchDescriptor<PropertySwiftData>(
            predicate: #Predicate { $0.category == category },
            sortBy: [SortDescriptor(\.name)]
        )
        return ((try? modelContext.fetch(descriptor)) ?? [])
            .map { $0.sendableCopy }
    }
    
    /// Get total property count
    public func getTotalCount() -> Int {
        let descriptor = FetchDescriptor<PropertySwiftData>()
        return (try? modelContext.fetchCount(descriptor)) ?? 0
    }
    
    /// Clear all cached properties (for testing/debugging)
    public func clearAll() {
        let descriptor = FetchDescriptor<PropertySwiftData>()
        let allProperties = (try? modelContext.fetch(descriptor)) ?? []
        
        for property in allProperties {
            modelContext.delete(property)
        }
        
        try? modelContext.save()
    }
    
    private func updateExisting(_ existing: PropertySwiftData, with new: PropertySwiftData) {
        existing.name = new.name
        existing.brand = new.brand
        existing.category = new.category
        existing.city = new.city
        existing.countryCode = new.countryCode
        existing.latitude = new.latitude
        existing.longitude = new.longitude
        existing.region = new.region
        existing.maxInRooms = new.maxInRooms
        existing.openDate = new.openDate
        existing.phone = new.phone
        existing.imageURL = new.imageURL
        existing.primaryImageURL = new.primaryImageURL
        existing.imageColor = new.imageColor
        existing.imageFP = new.imageFP
        existing.imageSize = new.imageSize
        existing.locales = new.locales
        existing.localNames = new.localNames
        existing.flags = new.flags
        existing.timeZone = new.timeZone
        existing.lastUpdated = Date()
    }
}