//
//  PropertyStoreTests.swift
//  CommonDataTests
//
//  Created by Bain Kennedy on 7/28/25.
//

import Testing
import SwiftData
import CoreLocation
@testable import CommonData
import UXL
import Apollo

@MainActor
struct PropertyStoreTests {
    
    let propertyStore: PropertyStore
    let mockGraphQLProvider: MockGraphQLProviderForTesting
    let propertyDataManager: PropertyDataManager
    
    init() async throws {
        // Create a mock GraphQL provider
        mockGraphQLProvider = MockGraphQLProviderForTesting()
        
        // Create property data manager with in-memory container for testing
        propertyDataManager = PropertyDataManager()
        await propertyDataManager.initializeForTesting()
        
        // Create property store
        propertyStore = PropertyStore(uxl: mockGraphQLProvider, propertyDataManager: propertyDataManager)
    }
    
    // MARK: - SwiftData Cache Tests
    
    @Test("Search nearby with nowhere empty array")
    func searchNearbyFastWithNowhereCoordinate() async throws {
        // Given
        let nowhereCoordinate = CLLocationCoordinate2D(latitude: 0, longitude: 0)
        
        // When
        let results = await propertyStore.searchNearbyFast(coordinate: nowhereCoordinate, radiusMeters: 50000)
        
        // Then
        #expect(results.isEmpty, "Should return empty array when searching nowhere with empty cache")
    }
    
    @Test("Search nearby with empty cache returns empty array")
    func searchNearbyFastWithEmptyCache() async throws {
        // Given - Clean in-memory database (no properties added)
        let shanghaiCenter = CLLocationCoordinate2D(latitude: 31.2304, longitude: 121.4737)
        
        // When
        let results = await propertyStore.searchNearbyFast(coordinate: shanghaiCenter, radiusMeters: 50000)
        
        // Then
        #expect(results.isEmpty, "Should return empty array when cache is empty")
    }
    
    @Test("PropertyStore initializes correctly")
    func propertyStoreInitialization() async throws {
        // Given/When - propertyStore is created in init
        
        // Then
        let isReady = await propertyStore.isSwiftDataReady()
        #expect(isReady, "SwiftData should be ready after initialization")
        
        let count = await propertyStore.getCachedPropertyCount()
        #expect(count == 0, "Should start with empty cache")
    }
    
    @Test("Search nearby with Shanghai properties returns correct results")
    func searchNearbyFastWithShanghaiProperties() async throws {
        // Given - Add some test properties to the cache
        let shanghaiCenter = CLLocationCoordinate2D(latitude: 31.2304, longitude: 121.4737)
        
        // Create test properties in Shanghai area
        let testProperties = [
            PropertySwiftData(
                id: "SHAHO",
                name: "The Ritz-Carlton Shanghai, Pudong", 
                brand: "RC",
                category: 5,
                city: "Shanghai",
                countryCode: "CN",
                latitude: 31.2434,
                longitude: 121.5057
            ),
            PropertySwiftData(
                id: "SHAJW",
                name: "JW Marriott Hotel Shanghai at Tomorrow Square",
                brand: "JW", 
                category: 5,
                city: "Shanghai",
                countryCode: "CN",
                latitude: 31.2322,
                longitude: 121.4692
            ),
            PropertySwiftData(
                id: "SHASM",
                name: "The Westin Bund Center Shanghai",
                brand: "WI",
                category: 5, 
                city: "Shanghai",
                countryCode: "CN",
                latitude: 31.2307,
                longitude: 121.4921
            )
        ]
        
        // Add properties to cache
        if let cacheService = await getPropertyCacheService() {
            await cacheService.updateProperties(testProperties)
        }
        
        // When
        let results = await propertyStore.searchNearbyFast(coordinate: shanghaiCenter, radiusMeters: 50000)
        
        // Then
        #expect(results.count == 3, "Should return 3 properties in Shanghai area")
        
        let propertyIds = Set(results.map(\.id))
        #expect(propertyIds.contains("SHAHO"), "Should contain Ritz-Carlton Shanghai")
        #expect(propertyIds.contains("SHAJW"), "Should contain JW Marriott Shanghai") 
        #expect(propertyIds.contains("SHASM"), "Should contain Westin Bund Center")
        
        // Verify all results are in Shanghai
        for property in results {
            #expect(property.city == "Shanghai", "All results should be in Shanghai")
            #expect(property.countryCode == "CN", "All results should be in China")
        }
    }
    
    @Test("Search by brand returns correct properties")
    func searchByBrandFast() async throws {
        // Given - Add properties with different brands
        let testProperties = [
            PropertySwiftData(id: "RC001", name: "Ritz-Carlton Test", brand: "RC", category: 5, city: "Shanghai", countryCode: "CN", latitude: 31.2304, longitude: 121.4737),
            PropertySwiftData(id: "JW001", name: "JW Marriott Test", brand: "JW", category: 5, city: "Shanghai", countryCode: "CN", latitude: 31.2304, longitude: 121.4737),
            PropertySwiftData(id: "RC002", name: "Another Ritz-Carlton", brand: "RC", category: 5, city: "Beijing", countryCode: "CN", latitude: 39.9042, longitude: 116.4074)
        ]
        
        if let cacheService = await getPropertyCacheService() {
            await cacheService.updateProperties(testProperties)
        }
        
        // When
        let rcProperties = await propertyStore.searchByBrandFast("RC")
        
        // Then
        #expect(rcProperties.count == 2, "Should return 2 Ritz-Carlton properties")
        
        for property in rcProperties {
            #expect(property.brand == "RC", "All results should be Ritz-Carlton brand")
        }
    }
    
    @Test("Search by city returns correct properties")
    func searchByCityFast() async throws {
        // Given - Add properties in different cities
        let testProperties = [
            PropertySwiftData(id: "SHA001", name: "Shanghai Hotel 1", brand: "RC", category: 5, city: "Shanghai", countryCode: "CN", latitude: 31.2304, longitude: 121.4737),
            PropertySwiftData(id: "SHA002", name: "Shanghai Hotel 2", brand: "JW", category: 5, city: "Shanghai", countryCode: "CN", latitude: 31.2304, longitude: 121.4737),
            PropertySwiftData(id: "BEI001", name: "Beijing Hotel", brand: "RC", category: 5, city: "Beijing", countryCode: "CN", latitude: 39.9042, longitude: 116.4074)
        ]
        
        if let cacheService = await getPropertyCacheService() {
            await cacheService.updateProperties(testProperties)
        }
        
        // When
        let shanghaiProperties = await propertyStore.searchByCityFast("Shanghai")
        
        // Then
        #expect(shanghaiProperties.count == 2, "Should return 2 Shanghai properties")
        
        for property in shanghaiProperties {
            #expect(property.city == "Shanghai", "All results should be in Shanghai")
        }
    }
    
    // MARK: - Helper Methods
    
    private func getPropertyCacheService() async -> PropertyCacheService? {
        await propertyDataManager.waitUntilReady()
        guard let container = await propertyDataManager.modelContainer else { return nil }
        return PropertyCacheService(container: container)
    }
}

// MARK: - Mock GraphQL Provider

class MockGraphQLProviderForTesting: GraphQLProvider, @unchecked Sendable {
    
    func request<REQ, RES>(method: UXL.HTTPMethod, path: String, headers: [String : String]?, params: [String : String]?, body: REQ?) async -> Result<RES, UXL.EAPIError> where REQ : Decodable, REQ : Encodable, RES : Decodable, RES : Encodable {
        .failure(.requestFailed)
    }
    
    func fetch<Query>(query: Query, cachePolicy: Apollo.CachePolicy.Query.SingleResponse?, requestConfiguration: Apollo.RequestConfiguration?) async throws -> Apollo.GraphQLResponse<Query> where Query : ApolloAPI.GraphQLQuery, Query.ResponseFormat == ApolloAPI.SingleResponseFormat {
        return GraphQLResponse(data: nil, extensions: nil, errors: nil, source: .server, dependentKeys: nil)
    }
    
    func fetchStream<Query>(query: Query) throws -> AsyncThrowingStream<Apollo.GraphQLResponse<Query>, any Error> where Query : ApolloAPI.GraphQLQuery {
        AsyncThrowingStream { continuation in
            continuation.finish()
        }
    }
    
    func perform<Mutation>(mutation: Mutation, requestConfiguration: Apollo.RequestConfiguration?) async throws -> Apollo.GraphQLResponse<Mutation> where Mutation : ApolloAPI.GraphQLMutation, Mutation.ResponseFormat == ApolloAPI.SingleResponseFormat {
        return GraphQLResponse(data: nil, extensions: nil, errors: nil, source: .server, dependentKeys: nil)
    }
    
    // MARK: - RestAsync methods
    func request<RES: Codable>(method: HTTPMethod, path: String, params: [String: String]?) async -> Result<RES, EAPIError> {
        return .failure(.requestFailed)
    }
    
    func request<REQ: Codable, RES: Codable>(method: HTTPMethod, path: String, headers params: [String: String]?, params body: REQ?) async -> Result<RES, EAPIError> {
        return .failure(.requestFailed)
    }
}

// MARK: - Testing Note
// PropertyDataManager.initializeForTesting() and setModelContainer() are now implemented 
// in the main PropertyDataManager class for proper testing support
