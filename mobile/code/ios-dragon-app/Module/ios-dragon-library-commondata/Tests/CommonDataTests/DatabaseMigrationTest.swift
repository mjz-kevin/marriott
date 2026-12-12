//
//  DatabaseMigrationTest.swift
//  CommonDataTests
//
//  Created by Bain Kennedy on 7/28/25.
//  Test database migration from Core Data to SwiftData
//

import Testing
import SwiftData
import CoreLocation
@testable import CommonData

@MainActor
struct DatabaseMigrationTest {
    
    @Test("PropertyDataManager migrates bundled database successfully")
    func propertyDataManagerMigration() async throws {
        print("🧪 Testing PropertyDataManager migration...")
        
        // Force a fresh migration by resetting the version key
        UserDefaults.standard.removeObject(forKey: "bundled_db_version")
        
        let dataManager = PropertyDataManager()
        await dataManager.waitUntilReady()
        
        print("✅ PropertyDataManager migration completed")
        print("   - isReady: \(dataManager.isReady)")
        print("   - error: \(String(describing: dataManager.error))")
        print("   - modelContainer: \(dataManager.modelContainer != nil ? "✅ Present" : "❌ Nil")")
        
        #expect(dataManager.isReady, "PropertyDataManager should be ready after migration")
        #expect(dataManager.error == nil, "PropertyDataManager should not have errors: \(String(describing: dataManager.error))")
        #expect(dataManager.modelContainer != nil, "ModelContainer should be available")
        
        // Test that we can access migrated data
        guard let container = await dataManager.modelContainer else {
            Issue.record("ModelContainer should be available")
            return
        }
        
        let cacheService = PropertyCacheService(container: container)
        let totalCount = await cacheService.getTotalCount()
        print("   - Total properties after migration: \(totalCount)")
        
        #expect(totalCount > 9000, "Should have migrated 9000+ properties, got \(totalCount)")
        
        // Test Shanghai properties specifically
        let shanghaiCenter = CLLocationCoordinate2D(latitude: 31.2304, longitude: 121.4737)
        let shanghaiProperties = await cacheService.searchNearby(coordinate: shanghaiCenter, radiusMeters: 50000, limit: 100)
        print("   - Shanghai area properties: \(shanghaiProperties.count)")
        
        #expect(shanghaiProperties.count > 50, "Should have 50+ Shanghai properties, got \(shanghaiProperties.count)")
        
        // List some migrated properties
        if !shanghaiProperties.isEmpty {
            print("   - Sample migrated Shanghai properties:")
            for (index, property) in shanghaiProperties.prefix(5).enumerated() {
                print("     \(index + 1). \(property.name) (\(property.id)) - \(property.city)")
            }
        }
    }
}
