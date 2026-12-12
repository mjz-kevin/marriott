//
//  PropertyDataManager.swift
//  CommonData
//
//  SwiftData database lifecycle management for property caching
//

import Foundation
import SwiftData
import SQLite3

@Observable
@MainActor
public class PropertyDataManager {
    private let bundledDBName = "Property.store"
    private let dbVersion = "v2.0" // Increment when you update the bundled DB - v2.0 includes migration
    private let versionKey = "bundled_db_version"
    
    public private(set) var modelContainer: ModelContainer?
    public private(set) var isReady = false {
        didSet {
            if isReady {
                readyContinuation?.resume(returning: ())
                readyContinuation = nil
            }
        }
    }
    public private(set) var error: Error?
    
    // MARK: - Deal with waiting till ready
    private var readyContinuation: CheckedContinuation<Void, Never>?
    
    public init() {
        
    }
    
    public func waitUntilReady() async {
        guard !isReady else { return }
        
        Task {
            await setupDatabase()
        }
        
        await withCheckedContinuation { continuation in
            readyContinuation = continuation
        }
    }
    
    private func setupDatabase() async {
        do {
            let container = try await createOrCopyDatabase()
            await MainActor.run {
                self.modelContainer = container
                self.isReady = true
            }
        } catch {
            await MainActor.run {
                print("PropertyDataManager Error: \(error)")
                self.error = error
            }
        }
    }
    
    private func createOrCopyDatabase() async throws -> ModelContainer {
        let documentsURL = FileManager.default.urls(for: .documentDirectory,
                                                   in: .userDomainMask).first!
        let storeURL = documentsURL.appendingPathComponent(bundledDBName)
        
        // Check if we need to copy/update the bundled database
        if shouldCopyBundledDatabase(to: storeURL) {
            try await copyAndMigrateBundledDatabase(to: storeURL)
        }
        
        // Create container with the database
        let config = ModelConfiguration(url: storeURL)
        return try ModelContainer(for: PropertySwiftData.self, configurations: config)
    }
    
    private func shouldCopyBundledDatabase(to storeURL: URL) -> Bool {
        let currentVersion = UserDefaults.standard.string(forKey: versionKey)
        
        // Copy if database doesn't exist or version is different
        return !FileManager.default.fileExists(atPath: storeURL.path) ||
               currentVersion != dbVersion
    }
    
    private func copyAndMigrateBundledDatabase(to destinationURL: URL) async throws {
        guard let bundledURL = Bundle.module.url(forResource: "Property", withExtension: "store") else {
            throw DatabaseError.bundledDatabaseNotFound
        }
        
        print("Migrating bundled database from Core Data to SwiftData...")
        
        // Remove existing database and associated files if they exist
        let filesToRemove = [
            destinationURL,
            destinationURL.appendingPathExtension("shm"),
            destinationURL.appendingPathExtension("wal")
        ]
        
        for fileURL in filesToRemove {
            if FileManager.default.fileExists(atPath: fileURL.path) {
                try FileManager.default.removeItem(at: fileURL)
            }
        }
        
        // Create new SwiftData container
        let config = ModelConfiguration(url: destinationURL)
        let newContainer = try ModelContainer(for: PropertySwiftData.self, configurations: config)
        let context = ModelContext(newContainer)
        
        // Migrate data from bundled Core Data database
        try await migratePropertiesFromCoreData(bundledURL: bundledURL, to: context)
        
        // Update version
        UserDefaults.standard.set(dbVersion, forKey: versionKey)
        
        print("Database migration completed successfully")
    }
    
    private func migratePropertiesFromCoreData(bundledURL: URL, to context: ModelContext) async throws {
        
        var db: OpaquePointer?
        
        // Open the bundled Core Data SQLite database
        guard sqlite3_open(bundledURL.path, &db) == SQLITE_OK else {
            throw DatabaseError.migrationFailed("Cannot open bundled database")
        }
        
        defer {
            sqlite3_close(db)
        }
        
        let query = """
            SELECT ZID, ZNAME, ZBRAND, ZCATEGORY, ZCITY, ZCOUNTRYCODE, ZREGION,
                   ZLATITUDE, ZLONGITUDE, ZTIMEZONE, ZMAXINROOMS, ZOPENDATE,
                   ZIMAGEURL, ZPRIMARYIMAGEURL, ZIMAGECOLOR, ZFLAGS,
                   ZLASTUPDATED, ZCACHEVERSION
            FROM ZPROPERTY
        """
        
        var statement: OpaquePointer?
        guard sqlite3_prepare_v2(db, query, -1, &statement, nil) == SQLITE_OK else {
            throw DatabaseError.migrationFailed("Cannot prepare query")
        }
        
        defer {
            sqlite3_finalize(statement)
        }
        
        var migratedCount = 0
        
        while sqlite3_step(statement) == SQLITE_ROW {
            // Extract data from Core Data format
            let id = String(cString: sqlite3_column_text(statement, 0))
            let name = String(cString: sqlite3_column_text(statement, 1))
            let brand = String(cString: sqlite3_column_text(statement, 2))
            let category = Int(sqlite3_column_int(statement, 3))
            let city = String(cString: sqlite3_column_text(statement, 4))
            let countryCode = String(cString: sqlite3_column_text(statement, 5))
            let latitude = sqlite3_column_double(statement, 7)
            let longitude = sqlite3_column_double(statement, 8)
            
            // Create PropertySwiftData object
            let property = PropertySwiftData(
                id: id,
                name: name,
                brand: brand,
                category: category,
                city: city,
                countryCode: countryCode,
                latitude: latitude,
                longitude: longitude
            )
            
            // Set optional fields
            if let regionText = sqlite3_column_text(statement, 6) {
                property.region = String(cString: regionText)
            }
            if let timeZoneText = sqlite3_column_text(statement, 9) {
                property.timeZone = String(cString: timeZoneText)
            }
            if sqlite3_column_type(statement, 10) != SQLITE_NULL {
                property.maxInRooms = Int(sqlite3_column_int(statement, 10))
            }
            if let openDateText = sqlite3_column_text(statement, 11) {
                property.openDate = String(cString: openDateText)
            }
            if let imageURLText = sqlite3_column_text(statement, 12) {
                property.imageURL = String(cString: imageURLText)
            }
            if let primaryImageURLText = sqlite3_column_text(statement, 13) {
                property.primaryImageURL = String(cString: primaryImageURLText)
            }
            if let imageColorText = sqlite3_column_text(statement, 14) {
                property.imageColor = String(cString: imageColorText)
            }
            if sqlite3_column_type(statement, 15) != SQLITE_NULL {
                property.flags = sqlite3_column_int64(statement, 15)
            }
            
            // Set cache metadata
            let lastUpdatedTimestamp = sqlite3_column_double(statement, 16)
            property.lastUpdated = Date(timeIntervalSinceReferenceDate: lastUpdatedTimestamp)
            
            if sqlite3_column_type(statement, 17) != SQLITE_NULL {
                property.cacheVersion = Int(sqlite3_column_int(statement, 17))
            }
            
            // Insert into SwiftData context
            context.insert(property)
            migratedCount += 1
            
            // Batch save every 1000 records
            if migratedCount % 1000 == 0 {
                try context.save()
                print("Migrated \(migratedCount) properties...")
            }
        }
        
        // Final save
        try context.save()
        print("Successfully migrated \(migratedCount) properties from Core Data to SwiftData")
    }
}

// MARK: - Testing Support

extension PropertyDataManager {
    
    /// Initialize PropertyDataManager with an in-memory database for testing
    @MainActor
    public func initializeForTesting() async {
        do {
            // Create in-memory model container for testing
            let config = ModelConfiguration(isStoredInMemoryOnly: true)
            let container = try ModelContainer(for: PropertySwiftData.self, configurations: config)
            await setModelContainer(container)
        } catch {
            print("Failed to create test model container: \(error)")
            self.error = error
        }
    }
    
    /// Set the model container directly (for testing purposes)
    @MainActor
    public func setModelContainer(_ container: ModelContainer) async {
        self.modelContainer = container
        self.isReady = true
        self.error = nil
    }
}

// MARK: - Error Types

enum DatabaseError: LocalizedError {
    case bundledDatabaseNotFound
    case copyFailed(Error)
    case migrationFailed(String)
    
    var errorDescription: String? {
        switch self {
        case .bundledDatabaseNotFound:
            return "Bundled database file not found in app bundle"
        case .copyFailed(let error):
            return "Failed to copy database: \(error.localizedDescription)"
        case .migrationFailed(let message):
            return "Database migration failed: \(message)"
        }
    }
}
