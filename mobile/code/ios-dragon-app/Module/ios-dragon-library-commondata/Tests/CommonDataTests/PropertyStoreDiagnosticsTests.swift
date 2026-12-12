//
//  PropertyStoreDiagnosticsTests.swift
//  CommonDataTests
//  
//  Created by Bain Kennedy on 7/28/25.
//  Diagnostic tests to debug property loading issues

import Testing
import SwiftData
import CoreLocation
@testable import CommonData
import UXL
import Apollo

@MainActor
struct PropertyStoreDiagnosticsTests {
    
    @Test("PropertyDataManager initializes correctly")
    func propertyDataManagerInitialization() async throws {
        // Test if PropertyDataManager can initialize properly
        print("🧪 Testing PropertyDataManager initialization...")
        
        let dataManager = PropertyDataManager()
        await dataManager.waitUntilReady()
        
        print("✅ PropertyDataManager initialized")
        print("   - isReady: \(dataManager.isReady)")
        print("   - error: \(String(describing: dataManager.error))")
        print("   - modelContainer: \(dataManager.modelContainer != nil ? "✅ Present" : "❌ Nil")")
        
        #expect(dataManager.isReady, "PropertyDataManager should be ready")
        #expect(dataManager.error == nil, "PropertyDataManager should not have errors")
        #expect(dataManager.modelContainer != nil, "ModelContainer should be available")
    }
    
    @Test("PropertyCacheService initializes and functions correctly")
    func propertyCacheServiceInitialization() async throws {
        // Test if PropertyCacheService can be created and used
        print("🧪 Testing PropertyCacheService initialization...")
        
        let dataManager = PropertyDataManager()
        await dataManager.waitUntilReady()
        
        guard let container = await dataManager.modelContainer else {
            Issue.record("ModelContainer should be available")
            return
        }
        
        let cacheService = PropertyCacheService(container: container)
        print("✅ PropertyCacheService initialized")
        
        // Test basic functionality
        let totalCount = await cacheService.getTotalCount()
        print("   - Total properties in cache: \(totalCount)")
        
        // Test Shanghai search
        let shanghaiCenter = CLLocationCoordinate2D(latitude: 31.2304, longitude: 121.4737)
        let nearbyProperties = await cacheService.searchNearby(coordinate: shanghaiCenter, radiusMeters: 50000, limit: 100)
        print("   - Properties near Shanghai (50km): \(nearbyProperties.count)")
        
        // List some properties if found
        if !nearbyProperties.isEmpty {
            print("   - Sample properties:")
            for (index, property) in nearbyProperties.prefix(5).enumerated() {
                print("     \(index + 1). \(property.name) (\(property.id)) - \(property.city)")
            }
        }
        
        #expect(totalCount >= 0, "Should return valid count")
    }
    
    @Test("PropertyStore integration works correctly")
    func propertyStoreIntegration() async throws {
        // Test full PropertyStore initialization and functionality
        print("🧪 Testing PropertyStore integration...")
        
        let mockGraphQL = MockGraphQLProviderDiagnostics()
        let dataManager = PropertyDataManager()
        let propertyStore = PropertyStore(uxl: mockGraphQL, propertyDataManager: dataManager)
        
        // Wait for initialization
        await dataManager.waitUntilReady()
        
        print("✅ PropertyStore initialized")
        
        // Test if SwiftData is ready
        let isReady = await propertyStore.isSwiftDataReady()
        print("   - SwiftData ready: \(isReady)")
        
        // Test cache count
        let cacheCount = await propertyStore.getCachedPropertyCount()
        print("   - Cached property count: \(cacheCount)")
        
        // Test Shanghai search
        let shanghaiCenter = CLLocationCoordinate2D(latitude: 31.2304, longitude: 121.4737)
        let shanghaiProperties = await propertyStore.searchNearbyFast(coordinate: shanghaiCenter, radiusMeters: 50000)
        print("   - Shanghai area properties: \(shanghaiProperties.count)")
        
        // Test different cities
        let cities = ["Shanghai", "Beijing", "Guangzhou", "Shenzhen"]
        for city in cities {
            let cityProperties = await propertyStore.searchByCityFast(city)
            print("   - \(city) properties: \(cityProperties.count)")
        }
        
        // Test different brands
        let brands = ["RC", "JW", "WI", "LE", "AC", "MA"]
        for brand in brands {
            let brandProperties = await propertyStore.searchByBrandFast(brand)
            print("   - \(brand) brand properties: \(brandProperties.count)")
        }
        
        #expect(isReady, "SwiftData should be ready")
    }
    
    @Test("Bundled database contains expected data via PropertyDataManager")
    func bundledDatabaseContents() async throws {
        // Check if the bundled database has content via PropertyDataManager
        print("🧪 Checking bundled database contents via PropertyDataManager...")
        
        guard let bundledURL = Bundle.module.url(forResource: "Property", withExtension: "store") else {
            print("❌ Bundled Property.store not found in bundle")
            Issue.record("Bundled database should exist")
            return
        }
        
        print("✅ Found bundled Property.store at: \(bundledURL.path)")
        
        // Check file size
        let attributes = try FileManager.default.attributesOfItem(atPath: bundledURL.path)
        let fileSize = attributes[.size] as? Int64 ?? 0
        print("   - Bundled file size: \(fileSize) bytes (\(fileSize / 1024 / 1024) MB)")
        
        // Use PropertyDataManager to access the database (production code path)
        let dataManager = PropertyDataManager()
        await dataManager.waitUntilReady()
        
        guard let container = dataManager.modelContainer else {
            Issue.record("PropertyDataManager container should be available")
            return
        }
        
        print("✅ PropertyDataManager initialized successfully")
        
        // Count properties in production database
        let context = ModelContext(container)
        let descriptor = FetchDescriptor<PropertySwiftData>()
        let properties = try context.fetch(descriptor)
        
        print("   - Properties in production database: \(properties.count)")
        
        if properties.count > 9000 {
            print("✅ Database contains sufficient properties for testing (\(properties.count) > 9000)")
            
            // Show sample properties
            print("   - Sample properties:")
            for (index, property) in properties.prefix(5).enumerated() {
                print("     \(index + 1). \(property.name) (\(property.id)) - \(property.city), \(property.countryCode)")
            }
            
            // Show country distribution
            let countries = Dictionary(grouping: properties, by: \.countryCode)
            print("   - Countries represented: \(countries.keys.count)")
            print("   - Top countries by property count:")
            for (country, props) in countries.sorted(by: { $0.value.count > $1.value.count }).prefix(5) {
                print("     - \(country): \(props.count) properties")
            }
            
            #expect(properties.count > 9000, "Database should contain over 9000 properties")
        } else {
            print("⚠️  Database only contains \(properties.count) properties (expected > 9000)")
            
            if properties.count == 0 {
                print("⚠️  Zero properties suggests schema migration cleared data")
                print("🔧 TODO: Rebuild bundled database with PropertySwiftData schema")
            }
            
            #expect(properties.count > 9000, "Database should contain over 9000 properties for comprehensive testing")
        }
        
        // Verify PropertyDataManager is working correctly
        #expect(dataManager.isReady, "PropertyDataManager should be ready")
        #expect(dataManager.error == nil, "PropertyDataManager should have no errors")
    }
}

// MARK: - Mock GraphQL Provider for testing

class MockGraphQLProviderDiagnostics: GraphQLProvider, @unchecked Sendable {
    // MARK: - RestAsync methods
    func request<REQ, RES>(method: UXL.HTTPMethod, path: String, headers: [String : String]?, params: [String : String]?, body: REQ?) async -> Result<RES, UXL.EAPIError> where REQ : Decodable, REQ : Encodable, RES : Decodable, RES : Encodable {
        .failure(.requestFailed)
    }
    
    func request<RES: Codable>(method: HTTPMethod, path: String, params: [String: String]?) async -> Result<RES, EAPIError> {
        return .failure(.requestFailed)
    }
    
    func request<REQ: Codable, RES: Codable>(method: HTTPMethod, path: String, headers params: [String: String]?, params body: REQ?) async -> Result<RES, EAPIError> {
        return .failure(.requestFailed)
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
}
