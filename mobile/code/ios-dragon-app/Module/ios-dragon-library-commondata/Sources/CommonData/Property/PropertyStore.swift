//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 2/14/25.
//

import SwiftUI
import UXL
import SwiftData
import CoreLocation
import Apollo
import OSLog

let propertyStoreLogger = Logger(subsystem: Bundle.main.bundleIdentifier ?? "CommonData", category: "Property Store")

@Observable
@MainActor
public final class PropertyStore {

    fileprivate let uxl: GraphQLProvider
    fileprivate let propertyDataManager: PropertyDataManager?
    
    public private(set) var propertyData = [PropertyId: PropertyData]()
    public private(set) var propertyBrands = [PropertyBrand]()
    
    public init(uxl: GraphQLProvider, propertyDataManager: PropertyDataManager? = nil) {
        self.uxl = uxl
        self.propertyDataManager = propertyDataManager
    }
    
    /// Retrieves properties with provided caching strategies.
    /// Yields properties as they become available from cache or network.
    ///
    /// - Parameters:
    ///   - ids: Array of property IDs to fetch
    ///   - cachePolicy: Caching strategy to use (default: `.cacheFirst(refreshStrategy: .background)`)
    ///   - batchConfiguration: Batch size and execution strategy for network requests (default: 10 items, parallel)
    ///   - writeResultsToCache: Whether to write fetched results to PropertyStore and Apollo caches (default: `true`)
    /// - Returns: AsyncSequence that yields PropertyData as they are fetched. Throws PropertyStoreError.propertiesNotFound if any properties cannot be retrieved.
    ///
    /// - Note: Properties are yielded incrementally. The sequence completes when all properties are fetched or an error occurs.
    /// - SeeAlso: `PropertyCachePolicy` for available caching strategies
    public func properties(
        for ids: [PropertyId],
        cachePolicy: PropertyCachePolicy = .cacheFirst(refreshStrategy: .background),
        batchConfiguration: PropertyBatchFetchConfiguration = .default,
        writeResultsToCache: Bool = true
    ) -> some AsyncSequence<PropertyData, Error> {
        AsyncThrowingStream { continuation in
            let task = Task {
                await handlePropertiesContinuation(
                    ids: ids,
                    continuation: continuation,
                    cachePolicy: cachePolicy,
                    batchConfiguration: batchConfiguration,
                    writeResultsToCache: writeResultsToCache,
                )
            }

            continuation.onTermination = { reason in
                switch reason {
                case .cancelled:
                    task.cancel()
                default:
                    return
                }
            }
        }
    }

    /// Retrieves a single property with provided caching strategies.
    ///
    /// - Parameters:
    ///   - id: Property ID to fetch
    ///   - cachePolicy: Caching strategy to use (default: `.cacheFirst(refreshStrategy: .background)`)
    ///   - writeResultsToCache: Whether to write fetched result to PropertyStore and Apollo caches (default: `true`)
    /// - Returns: PropertyData for the requested property
    /// - Throws: PropertyStoreError.propertiesNotFound if the property cannot be retrieved
    ///
    /// - Note: This is a convenience method that calls `properties(for:)` and filters for the specific ID.
    public func property(
        for id: PropertyId,
        cachePolicy: PropertyCachePolicy = .cacheFirst(refreshStrategy: .background),
        writeResultsToCache: Bool = true
    ) async throws -> PropertyData {
        let property = try await properties(for: [id], cachePolicy: cachePolicy, writeResultsToCache: writeResultsToCache)
            .first { @Sendable property in property.id == id }
        guard let property else { throw PropertyStoreError.propertiesNotFound(ids: [id]) }
        return property
    }

    // MARK: - FetchBehavior Interface

    /// Retrieves properties using Apollo FetchBehavior directly.
    /// Bypasses PropertyCachePolicy complexity - caller controls cache behavior.
    ///
    /// - Parameters:
    ///   - ids: Array of property IDs to fetch
    ///   - fetchBehavior: Apollo FetchBehavior (.CacheFirst, .NetworkFirst, .NetworkOnly, .CacheOnly, .CacheAndNetwork)
    ///   - batchConfiguration: Batch size and execution strategy (default: 10 items, parallel)
    ///   - writeResultsToCache: Whether to write results to PropertyStore and Apollo caches (default: true)
    /// - Returns: AsyncSequence yielding PropertyData as fetched
    public func properties(
        for ids: [PropertyId],
        fetchBehavior: FetchBehavior,
        batchConfiguration: PropertyBatchFetchConfiguration = .default,
        writeResultsToCache: Bool = true
    ) -> some AsyncSequence<PropertyData, Error> {
        AsyncThrowingStream { continuation in
            let task = Task {
                await handlePropertiesContinuation(
                    ids: ids,
                    continuation: continuation,
                    fetchBehavior: fetchBehavior,
                    batchConfiguration: batchConfiguration,
                    writeResultsToCache: writeResultsToCache
                )
            }

            continuation.onTermination = { reason in
                switch reason {
                case .cancelled:
                    task.cancel()
                default:
                    return
                }
            }
        }
    }

    /// Retrieves a single property using Apollo FetchBehavior directly.
    ///
    /// - Parameters:
    ///   - id: Property ID to fetch
    ///   - fetchBehavior: Apollo FetchBehavior
    ///   - writeResultsToCache: Whether to write result to caches (default: true)
    /// - Returns: PropertyData for the requested property
    public func property(
        for id: PropertyId,
        fetchBehavior: FetchBehavior,
        writeResultsToCache: Bool = true
    ) async throws -> PropertyData {
        let property = try await properties(for: [id], fetchBehavior: fetchBehavior, writeResultsToCache: writeResultsToCache)
            .first { @Sendable property in property.id == id }
        guard let property else { throw PropertyStoreError.propertiesNotFound(ids: [id]) }
        return property
    }

//    public func updateProperty(_ property: PropertyData, with options: [PropertyDataOption]) async throws {
//        for option in options {
//            switch option {
//            case .basic:
//                _ = try await self.property(for: property.id, cachePolicy: .networkOnly)
//
//            case .attributes:
//                _ = try await propertyAttributes(propertyId: property.id)
//
//            case .restaurants(let limit, let offset):
//                let restaurants = try await propertyRestaurants(
//                    propertyId: property.id,
//                    limit: limit,
//                    offset: offset
//                )
//                property.setRestaurants(from: restaurants)
//
//            case .additionalInfo(let categories):
//                _ = try await additionalInformation(
//                    propertyId: property.id,
//                    categories: Set(categories)
//                )
//            }
//        }
//    }
    
}

extension PropertyStore {

    /// Retrieves property brands from local cache or from uxl
    /// Affects local cached data for brands
    /// - Returns: List of property brand data
    public func propertyBrands() async throws -> [PropertyBrand] {
        let existingBrandData = getPropertyBrands()
        guard existingBrandData.isEmpty else { return existingBrandData }
        
        try Task.checkCancellation()
        let query = UXLCommonGraph.IOSChinaBrandsQuery()
        let response = try await uxl.fetch(query: query, cachePolicy: .cacheFirst)
        let newBrandData = response.data?.mapToBrands() ?? []
        
        setPropertyBrands(newBrandData)
        return newBrandData
    }
    
    /// Retrieves attributes for the specified property; also retrieves required base property data if needed
    /// Affects local cached data for properties
    /// - Parameter propertyId: Property id to get attributes/base data for
    /// - Returns: Property data with attached attribute data for the specified property id
    @discardableResult
    public func propertyAttributes(propertyId: PropertyId) async throws -> PropertyData? {
        let property = try await property(for: propertyId)
        
        try Task.checkCancellation()
        let query = UXLCommonGraph.IOSChinaPropertyAttributesQuery(marshaCode: propertyId)
        let response = try await uxl.fetch(query: query, cachePolicy: .cacheFirst)
        let attributes = response.data?.mapToAttributes() ?? []
        
        property.setAttributes(from: attributes)
        return property
    }
    
    /// Validates contactless features for the property ids specified (mobile key enabled)
    /// No effect on local cache data
    /// - Parameter propertyIds: Property ids to check contactless features
    /// - Returns: List of property ids that have mobile key enabled - limited to the ids provided
    public func checkMobileKeyEnabled(for propertyIds: [PropertyId]) async throws -> [PropertyId] {
        let uniquePropertyIds = propertyIds.uniqued()
        let query = UXLCommonGraph.IOSChinaPropertyContactlessFeaturesQuery(propertyIds: Array(uniquePropertyIds))
        let response = try await uxl.fetch(query: query, cachePolicy: .cacheFirst)
        
        let enabledPropertyIds = response.data?.contactlessFeatures?.compactMap { data in
            if data?.mobileKeyEnabled == true {
                return data?.propertyCode
            } else {
                return nil
            }
        }
        
        return enabledPropertyIds ?? []
    }
    
    /// Retrieves restaurants for property
    /// No effect on local cache data
    /// - Parameters:
    ///   - propertyId: Property id for restaurants
    ///   - limit: result limit
    ///   - offset: result offset
    /// - Returns: Property restaurant results segment for provided limit and offset
    public func propertyRestaurants(propertyId: PropertyId, limit: Int, offset: Int) async throws -> [PropertyRestaurant] {
        let query = UXLCommonGraph.IOSChinaPropertyRestaurantsQuery(propertyId: propertyId, limit: .init(integerLiteral: Int32(limit)), offset: .init(integerLiteral: Int32(offset)))
        let response = try await uxl.fetch(query: query, cachePolicy: .cacheFirst)
        
        return response.data?.property?.mapToPropertyRestaurants(propertyId: propertyId) ?? []
    }
    
    /// Retrieves additional property information and associates it with the property; also retrieves required base property data if needed
    /// Affects local cached data for properties
    /// - Parameters:
    ///   - propertyId: Property id for additional information
    ///   - categories: Additional information categories to retrieve
    /// - Returns: AdditionalInformation with requested data.  The same object is associated with the property and updated, so the same object can be used while additional data is subsequently requested
    @discardableResult
    public func additionalInformation(propertyId: PropertyId, categories: Set<PropertyData.AdditionalInformationCategory>) async throws -> AdditionalInformation {
        let property = try await property(for: propertyId)

        let includeFacilities = categories.contains(.facilities) || categories.contains(.all)
        let includeFitness = categories.contains(.fitness) || categories.contains(.all)
        let includePolicies = categories.contains(.policies) || categories.contains(.all)
        let includeMessages = categories.contains(.messages) || categories.contains(.all)
        let includeSpa = categories.contains(.spa) || categories.contains(.all)
        let includeSwimming = categories.contains(.swimming) || categories.contains(.all)
        let includeTransportation = categories.contains(.transportation) || categories.contains(.all)
        let includeAirport = categories.contains(.airport) || categories.contains(.all)
        let includeAttraction = categories.contains(.attraction) || categories.contains(.all)
        
        try Task.checkCancellation()
        let query = UXLCommonGraph.IOSChinaAdditionalPropertyInformationQuery(
            propertyId: propertyId,
            includeFacilities: includeFacilities,
            includeFitness: includeFitness,
            includePolicies: includePolicies,
            includeMessages: includeMessages,
            includeSpa: includeSpa,
            includeSwimming: includeSwimming,
            includeTransportation: includeTransportation,
            includeAirport: includeAirport,
            includeAttraction: includeAttraction
        )
        let response = try await uxl.fetch(query: query, cachePolicy: .networkOnly)
        
        // Map data and update on additional information observable
        if includeFacilities, let data = response.data?.property?.mapFacilitiesInformation() {
            property.additionalInformation.updateFaciltiesInformation(data)
        }
        
        if includeFitness, let data = response.data?.property?.mapFitnessInformation() {
            property.additionalInformation.updateFitnessInformation(data)
        }
        
        if includePolicies, let data = response.data?.property?.mapPolicyInformation() {
            property.additionalInformation.updatePolicyInformation(data)
        }
        
        if includeMessages, let data = response.data?.property?.messages?.mapMessagesInformation() {
            property.additionalInformation.updateMessages(data)
        }
        
        if includeSpa, let data = response.data?.property?.mapSpaInformation() {
            property.additionalInformation.updateSpaInformation(data)
        }
        
        if includeSwimming, let data = response.data?.property?.mapSwimmingInformation() {
            property.additionalInformation.updateSwimmingInformation(data)
        }
        
        if includeTransportation, let data = response.data?.property?.mapTransportationInformation() {
            property.additionalInformation.updateTransportationInformation(data)
        }
        
        if includeAirport, let data = response.data?.property?.mapAirportInformation() {
            property.additionalInformation.updateAirportInformation(data)
        }
        
        if includeAttraction, let data = response.data?.property?.mapAttractionInformation() {
            property.additionalInformation.updateAttractionInformation(data)
        }
        
        return property.additionalInformation
    }
    
    // MARK: - SwiftData Fast Search Methods
    
    /// Search properties within radius using SwiftData (very fast, local-only)
    /// - Parameters:
    ///   - coordinate: Center coordinate for search
    ///   - radiusMeters: Search radius in meters (default 50km)
    ///   - limit: Maximum number of results (default 100)
    /// - Returns: Array of PropertySendable objects sorted by distance
    public func searchNearbyFast(coordinate: CLLocationCoordinate2D, radiusMeters: Double = 50000, limit: Int = 100) async -> [PropertySendable] {
        guard let cacheService = await getPropertyCacheService() else { return [] }
        return await cacheService.searchNearby(coordinate: coordinate, radiusMeters: radiusMeters, limit: limit)
    }
    
    /// Search properties by brand using SwiftData (very fast, local-only)
    /// - Parameter brand: Brand code to search for
    /// - Returns: Array of PropertySendable objects
    public func searchByBrandFast(_ brand: String) async -> [PropertySendable] {
        guard let cacheService = await getPropertyCacheService() else { return [] }
        return await cacheService.searchByBrand(brand)
    }
    
    /// Search properties by city using SwiftData (very fast, local-only)
    /// - Parameter city: City name to search for
    /// - Returns: Array of PropertySendable objects
    public func searchByCityFast(_ city: String) async -> [PropertySendable] {
        guard let cacheService = await getPropertyCacheService() else { return [] }
        return await cacheService.searchByCity(city)
    }
    
    /// Search properties by category using SwiftData (very fast, local-only)
    /// - Parameter category: Star rating category to search for
    /// - Returns: Array of PropertySendable objects
    public func searchByCategoryFast(_ category: Int) async -> [PropertySendable] {
        guard let cacheService = await getPropertyCacheService() else { return [] }
        return await cacheService.searchByCategory(category)
    }
    
    /// Get total number of cached properties
    /// - Returns: Total count of properties in SwiftData cache
    public func getCachedPropertyCount() async -> Int {
        guard let cacheService = await getPropertyCacheService() else { return 0 }
        return await cacheService.getTotalCount()
    }
    
    /// Check if SwiftData cache is ready
    /// - Returns: True if SwiftData caching is available
    public func isSwiftDataReady() async -> Bool {
        return await getPropertyCacheService() != nil
    }

    /// IANA timezone identifier from the bundled property stub (e.g. `Asia/Shanghai`).
    public func bundledTimeZoneIdentifier(for propertyId: String) async -> String? {
        guard !propertyId.isEmpty,
              let cacheService = await getPropertyCacheService() else { return nil }
        return await cacheService.bundledTimeZoneIdentifier(for: propertyId)
    }
}

extension PropertyStore {

    private func handlePropertiesContinuation(
        ids: [PropertyId],
        continuation: AsyncThrowingStream<PropertyData, Error>.Continuation,
        cachePolicy: PropertyCachePolicy,
        batchConfiguration: PropertyBatchFetchConfiguration,
        writeResultsToCache: Bool
    ) async {
        let uniqueIds = ids.uniqued()
        var remainingIds = uniqueIds
        
        switch cachePolicy {
        case .cacheOnly:
            getPropertiesData(ids: remainingIds)
                .forEach { property in
                    if remainingIds.contains(property.id) {
                        continuation.yield(property)
                        remainingIds.remove(property.id)
                    }
                }
        case .cacheFirst(let refreshStrategy):
            // yield in-memory properties first
            getPropertiesData(ids: remainingIds)
                .forEach { property in
                    if remainingIds.contains(property.id) {
                        continuation.yield(property)
                        remainingIds.remove(property.id)
                    }
                }
            
            switch refreshStrategy {
            case .await:
                // fetch/refresh all requested properties
                let properties = batchFetchProperties(ids: uniqueIds, batchConfiguration: batchConfiguration, cachePolicy: .networkOnly, writeResultsToCache: true)
                    .discardingError()
                    .flattened()
                
                // yield remaining properties
                for await property in properties {
                    if remainingIds.contains(property.id) {
                        continuation.yield(property)
                        remainingIds.remove(property.id)
                    }
                }
            case .background:
                let yieldedIds = uniqueIds.removing(contentsOf: remainingIds)

                // refresh yielded cached properties in background task
                if !yieldedIds.isEmpty {
                    Task {
                        // updates cached properties in background
                        await batchFetchProperties(ids: uniqueIds, batchConfiguration: batchConfiguration, cachePolicy: .networkOnly, writeResultsToCache: true)
                            .discardingError()
                            .collect()
                    }
                }

                // fetch/refresh remaining requested properties
                let properties = batchFetchProperties(ids: remainingIds, batchConfiguration: batchConfiguration, cachePolicy: .networkOnly, writeResultsToCache: true)
                    .discardingError()
                    .flattened()

                // yield remaining fetched properties
                for await property in properties {
                    if remainingIds.contains(property.id) {
                        continuation.yield(property)
                        remainingIds.remove(property.id)
                    }
                }
            case .none:
                break
            }
            
        case .networkOnly:
            let properties = batchFetchProperties(ids: uniqueIds, batchConfiguration: batchConfiguration, cachePolicy: .networkOnly, writeResultsToCache: true)
                .discardingError()
                .flattened()

            for await property in properties {
                if remainingIds.contains(property.id) {
                    continuation.yield(property)
                    remainingIds.remove(property.id)
                }
            }

        case .networkFirst:
            let properties = batchFetchProperties(ids: uniqueIds, batchConfiguration: batchConfiguration, cachePolicy: .networkFirst, writeResultsToCache: true)
                .discardingError()
                .flattened()
    
            for await property in properties {
                if remainingIds.contains(property.id) {
                    continuation.yield(property)
                    remainingIds.remove(property.id)
                }
            }

            getPropertiesData(ids: remainingIds)
                .forEach { property in
                    if remainingIds.contains(property.id) {
                        continuation.yield(property)
                        remainingIds.remove(property.id)
                    }
                }
        }
    
        if !remainingIds.isEmpty {
            continuation.finish(throwing: PropertyStoreError.propertiesNotFound(ids: remainingIds))
        } else {
            continuation.finish()
        }
    }
    
    @discardableResult
    private func batchFetchProperties(
        ids: [PropertyId],
        batchConfiguration: PropertyBatchFetchConfiguration,
        cachePolicy: CachePolicy.Query.SingleResponse,
        writeResultsToCache: Bool
    ) -> some AsyncSequence<[PropertyData], Error> {
        AsyncThrowingStream { continuation in
            let task = Task {
                do {
                    var remainingIds = ids.uniqued()
                    let chunks = ids.chunks(ofCount: batchConfiguration.size)

                    switch batchConfiguration.execution {
                    case .sequential:
                        for chunk in chunks {
                            let properties = try await fetchProperties(
                                for: Array(chunk),
                                cachePolicy: cachePolicy,
                                writeResultsToCache: writeResultsToCache
                            )
                            continuation.yield(properties)
                            remainingIds.remove(contentsOf: properties.map(\.id))
                        }
                        
                    case .parallel:
                        try await withThrowingTaskGroup(of: [PropertyData].self) { taskGroup in
                            chunks.forEach { chunk in
                                taskGroup.addTask {
                                    try await self.fetchProperties(
                                        for: Array(chunk),
                                        cachePolicy: cachePolicy,
                                        writeResultsToCache: writeResultsToCache
                                    )
                                }
                            }
                            
                            for try await properties in taskGroup {
                                continuation.yield(properties)
                                remainingIds.remove(contentsOf: properties.map(\.id))
                            }
                        }
                    }
                    
                    if remainingIds.isEmpty {
                        continuation.finish()
                    } else {
                        continuation.finish(throwing: PropertyStoreError.propertiesNotFound(ids: remainingIds))
                    }
                } catch {
                    continuation.finish(throwing: error)
                }
            }
            
            continuation.onTermination = { _ in task.cancel() }
        }
    }
    
    private func fetchProperties(
        for ids: [PropertyId],
        cachePolicy: CachePolicy.Query.SingleResponse,
        writeResultsToCache: Bool
    ) async throws -> [PropertyData] {
        try Task.checkCancellation()

        let uniqueIds = ids.uniqued()
        let query = UXLCommonGraph.IOSChinaPropertyBasicInformationListQuery(ids: uniqueIds)

        let result = try await uxl.fetch(
            query: query,
            cachePolicy: cachePolicy
        )
        let infos = Mapper(from: result).data.propertiesByIds.fragments.iOSChinaPropertyInformationFragment.getValues()
        if writeResultsToCache {
            return updateStoreProperties(with: infos)
        } else {
            return infos.compactMap(\.toPropertyData)
        }
    }

    // MARK: - FetchBehavior Private Methods

    private func handlePropertiesContinuation(
        ids: [PropertyId],
        continuation: AsyncThrowingStream<PropertyData, Error>.Continuation,
        fetchBehavior: FetchBehavior,
        batchConfiguration: PropertyBatchFetchConfiguration,
        writeResultsToCache: Bool
    ) async {
        let uniqueIds = ids.uniqued()
        var remainingIds = uniqueIds

        let properties = batchFetchProperties(
            ids: uniqueIds,
            batchConfiguration: batchConfiguration,
            fetchBehavior: fetchBehavior,
            writeResultsToCache: writeResultsToCache
        ).discardingError().flattened()

        for await property in properties {
            if remainingIds.contains(property.id) {
                continuation.yield(property)
                remainingIds.remove(property.id)
            }
        }

        if !remainingIds.isEmpty {
            continuation.finish(throwing: PropertyStoreError.propertiesNotFound(ids: remainingIds))
        } else {
            continuation.finish()
        }
    }

    private func batchFetchProperties(
        ids: [PropertyId],
        batchConfiguration: PropertyBatchFetchConfiguration,
        fetchBehavior: FetchBehavior,
        writeResultsToCache: Bool
    ) -> some AsyncSequence<[PropertyData], Error> {
        AsyncThrowingStream { continuation in
            let task = Task {
                do {
                    var remainingIds = ids.uniqued()
                    let chunks = ids.chunks(ofCount: batchConfiguration.size)

                    switch batchConfiguration.execution {
                    case .sequential:
                        for chunk in chunks {
                            let properties = try await fetchProperties(
                                for: Array(chunk),
                                fetchBehavior: fetchBehavior,
                                writeResultsToCache: writeResultsToCache
                            )
                            continuation.yield(properties)
                            remainingIds.remove(contentsOf: properties.map(\.id))
                        }

                    case .parallel:
                        try await withThrowingTaskGroup(of: [PropertyData].self) { taskGroup in
                            chunks.forEach { chunk in
                                taskGroup.addTask {
                                    try await self.fetchProperties(
                                        for: Array(chunk),
                                        fetchBehavior: fetchBehavior,
                                        writeResultsToCache: writeResultsToCache
                                    )
                                }
                            }

                            for try await properties in taskGroup {
                                continuation.yield(properties)
                                remainingIds.remove(contentsOf: properties.map(\.id))
                            }
                        }
                    }

                    if remainingIds.isEmpty {
                        continuation.finish()
                    } else {
                        continuation.finish(throwing: PropertyStoreError.propertiesNotFound(ids: remainingIds))
                    }
                } catch {
                    continuation.finish(throwing: error)
                }
            }

            continuation.onTermination = { _ in task.cancel() }
        }
    }

    private func fetchProperties(
        for ids: [PropertyId],
        fetchBehavior: FetchBehavior,
        writeResultsToCache: Bool
    ) async throws -> [PropertyData] {
        try Task.checkCancellation()

        let uniqueIds = ids.uniqued()
        let query = UXLCommonGraph.IOSChinaPropertyBasicInformationListQuery(ids: uniqueIds)

        let stream = try uxl.fetchStream(query: query, fetchBehavior: fetchBehavior)
        var allProperties: [PropertyData] = []

        for try await result in stream {
            let infos = Mapper(from: result).data.propertiesByIds.fragments.iOSChinaPropertyInformationFragment.getValues()
            let properties: [PropertyData]
            if writeResultsToCache {
                properties = updateStoreProperties(with: infos)
            } else {
                properties = infos.compactMap(\.toPropertyData)
            }
            allProperties.append(contentsOf: properties)
        }

        return allProperties
    }

    @discardableResult
    private func updateStoreProperties(with infos: [UXLCommonGraph.IOSChinaPropertyInformationFragment]) -> [PropertyData] {
        return infos.compactMap { info in
            if let property = propertyData[info.id] {
                do {
                    try property.update(from: info)
                } catch {
                    propertyStoreLogger.warning("Failed to update property \(info.id): \(error.localizedDescription)")
                }
                return property
            } else {
                guard let property = info.toPropertyData else {
                    return nil
                }
                propertyData[property.id] = property
                return property
            }
        }
    }
    
    /// Get or create property cache service
    private func getPropertyCacheService() async -> PropertyCacheService? {
        guard let propertyDataManager else { return nil }

        await propertyDataManager.waitUntilReady()
        guard let container = propertyDataManager.modelContainer else { return nil }
        return PropertyCacheService(container: container)
    }
    
}

fileprivate extension PropertyStore {
    /// Updates existing property data or stores new property data
    /// - Parameter property: new property data to update existing property with, or store as new
//    func setPropertyData(property: PropertyData) {
//        if propertyData[property.id] != nil {
//            propertyData[property.id]?.update(from: property)
//        } else {
//            propertyData[property.id] = property
//        }
//    }

    /// Updates existing properties data or stores new properties data
    /// - Parameter properties: array of new property data to update existing property with or store as new
//    func setPropertiesData(properties: [PropertyData]) {
//        properties.forEach { setPropertyData(property: $0) }
//    }

    /// Retrieves property data
    /// - Parameter id: Property id
    /// - Returns: Corresponding property if found, nil if unknown
    func getPropertyData(id: PropertyId) -> PropertyData? {
        propertyData[id]
    }
    
    /// Retrieves properties
    /// - Parameter ids: Property ids
    /// - Returns: Corresponding properties if found
    func getPropertiesData(ids: [PropertyId]) -> [PropertyData] {
        ids.compactMap { getPropertyData(id: $0) }
    }
    
    /// Get property data keys for checking unknown properties
    /// - Returns: Set of property IDs in cache
    func getPropertyDataKeys() -> Set<String> {
        Set(propertyData.keys)
    }
    
    /// Retrieves property brands
    /// - Returns: List of property brand data
    func getPropertyBrands() -> [PropertyBrand] {
        propertyBrands
    }
    
    /// Stores new property brand data
    /// - Parameter propertyBrands: property brand data to store
    func setPropertyBrands(_ propertyBrands: [PropertyBrand]) {
        self.propertyBrands = propertyBrands
    }
}

public enum PropertyStoreError: Error {
    case unexpectedError
    case swiftDataNotReady
    case propertiesNotFound(ids: [PropertyId])
    case mismatchedProperty(id: PropertyId)
}


/// Configuration for batch fetching properties from the network.
/// Controls how many properties to fetch per request and whether to execute batches sequentially or in parallel.
///
/// - Note: Default configuration uses 10 properties per batch with parallel execution
public struct PropertyBatchFetchConfiguration: Sendable {
    public let size: Int
    public let execution: Execution

    public enum Execution: Sendable {
        case sequential
        case parallel
    }

    public static let `default` = PropertyBatchFetchConfiguration(
        size: 10,
        execution: .parallel
    )

    public init(size: Int, execution: Execution) {
        self.size = size
        self.execution = execution
    }
}

/// Cache policy for property fetching operations.
public enum PropertyCachePolicy: Sendable {
    
    /// Strategy for refreshing cached data when using cache-first policy
    public enum CacheRefreshStrategy: Sendable {
        /// Do not refresh cached properties from network
        case none
        /// Refresh all properties from network and wait for completion before finishing the stream
        case await
        /// Refresh cached properties in background while immediately fetching missing properties from network
        case background
    }

    /// Only return properties from local cache. Does not fetch from network
    case cacheOnly
    /// Return cached properties immediately, then optionally refresh from network based on strategy.
    case cacheFirst(refreshStrategy: CacheRefreshStrategy)
    /// Fetch all properties from network, bypassing cache. Results are written to cache unless writeResultsToCache is false.
    case networkOnly
    /// Fetch all properties from network first, falling back to cache for any that fail.
    case networkFirst
}

public enum PropertyDataOption {
    case basic
    case attributes
    case restaurants(limit: Int, offset: Int)
    case additionalInfo([PropertyData.AdditionalInformationCategory])
//    case mobileKeyStatus
}

// query request auth configuration
extension UXLCommonGraph.IOSChinaPropertyBasicInformationQuery: BasicAuthOnlyOperation {}
extension UXLCommonGraph.IOSChinaPropertyBasicInformationListQuery: BasicAuthOnlyOperation {}
extension UXLCommonGraph.IOSChinaBrandsQuery: BasicAuthOnlyOperation {}
extension UXLCommonGraph.IOSChinaPropertyAttributesQuery: BasicAuthOnlyOperation {}
extension UXLCommonGraph.IOSChinaPropertyRestaurantsQuery: BasicAuthOnlyOperation {}
extension UXLCommonGraph.IOSChinaAdditionalPropertyInformationQuery: BasicAuthOnlyOperation {}
extension UXLCommonGraph.IOSChinaGetExchangeRatesByDateQuery: BasicAuthOnlyOperation {}
