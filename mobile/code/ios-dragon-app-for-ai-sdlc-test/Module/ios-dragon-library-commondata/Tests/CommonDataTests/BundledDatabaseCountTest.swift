//
//  BundledDatabaseCountTest.swift
//  CommonDataTests
//
//  Created by Bain Kennedy on 7/28/25.
//  Test to count total properties using PropertyDataManager

import Testing
import SwiftData
import CoreLocation
@testable import CommonData

@MainActor
struct BundledDatabaseCountTest {
    
    @Test("Count total properties using PropertyDataManager")
    func countBundledDatabaseProperties() async throws {
        print("🔍 Testing PropertyDataManager database setup...")
        
        // Check if bundled database exists
        guard let bundledURL = Bundle.module.url(forResource: "Property", withExtension: "store") else {
            Issue.record("Bundled Property.store not found in bundle")
            return
        }
        
        print("✅ Found bundled Property.store at: \(bundledURL.path)")
        
        // Check file size
        let attributes = try FileManager.default.attributesOfItem(atPath: bundledURL.path)
        let fileSize = attributes[.size] as? Int64 ?? 0
        print("📁 Bundled file size: \(fileSize) bytes (\(fileSize / 1024 / 1024) MB)")
        
        // Create PropertyDataManager (this will setup the database)
        let dataManager = PropertyDataManager()
        await dataManager.waitUntilReady()
        
        // Check if initialization was successful
        if let error = dataManager.error {
            Issue.record("PropertyDataManager failed to initialize: \(error)")
            return
        }
        
        guard let container = dataManager.modelContainer else {
            Issue.record("PropertyDataManager container is nil")
            return
        }
        
        print("✅ PropertyDataManager initialized successfully")
        
        // Count properties using the production database path
        let context = ModelContext(container)
        let descriptor = FetchDescriptor<PropertySwiftData>()
        let allProperties = try context.fetch(descriptor)
        
        print("🏨 TOTAL PROPERTIES IN PRODUCTION DATABASE: \(allProperties.count)")
        
        // NOTE: The PropertyDataManager handles migration from the old bundled database.
        // After migration from Property -> PropertySwiftData entities, we expect 0 properties
        // until the bundled database is rebuilt with the new schema.
        
        // Verify PropertyDataManager setup is working correctly
        #expect(dataManager.isReady, "PropertyDataManager should be ready")
        #expect(dataManager.error == nil, "PropertyDataManager should have no errors")
        
        if allProperties.count > 9000 {
            print("✅ Database contains \(allProperties.count) properties (over 9000!)")
            
            // Count by country
            let countries = Dictionary(grouping: allProperties, by: \.countryCode)
            print("📊 Properties by country:")
            for (country, props) in countries.sorted(by: { $0.value.count > $1.value.count }).prefix(10) {
                print("   - \(country): \(props.count) properties")
            }
            
            // Count Shanghai specifically
            let shanghaiProperties = allProperties.filter { $0.city.lowercased() == "shanghai" }
            print("🏙️ Shanghai properties: \(shanghaiProperties.count)")
            
            // Count China properties
            let chinaProperties = allProperties.filter { $0.countryCode == "CN" }
            print("🇨🇳 China properties: \(chinaProperties.count)")
            
            // Show some sample property IDs
            print("📝 Sample property IDs:")
            for (index, property) in allProperties.prefix(10).enumerated() {
                print("   \(index + 1). \(property.id) - \(property.name) (\(property.city), \(property.countryCode))")
            }
            
            #expect(allProperties.count > 9000, "Database should contain over 9000 properties")
        } else {
            print("❌ Database only contains \(allProperties.count) properties (expected over 9000)")
            print("⚠️  This indicates the bundled database may be incomplete or corrupted")
            
            if allProperties.count == 0 {
                print("⚠️  Zero properties suggests schema migration issue")
                print("🔧 TODO: Rebuild bundled database with PropertySwiftData schema")
            }
            
            #expect(allProperties.count > 9000, "Database should contain over 9000 properties for comprehensive testing")
        }
    }
}
