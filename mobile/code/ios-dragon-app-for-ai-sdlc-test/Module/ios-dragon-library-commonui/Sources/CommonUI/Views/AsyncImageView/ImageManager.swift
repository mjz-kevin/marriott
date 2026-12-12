//
//  ImageManager.swift
//  CommonUI
//
//  Created by Paul Kim on 7/2/25.
//

import Foundation
import SwiftUI
import UIKit

// MARK: - Image Sizing

public enum ImageDimension: Int, CaseIterable {
    /// Image size for 1/3-screen width assets - 150pts
    case small = 150
    /// Image size for half-screen width assets - 250pts
    case medium = 250
    /// Image size for full-screen width assets - 450pts
    case large = 450
    
    public static func closest(to dimension: CGFloat) -> ImageDimension {
        let targetDimension = Int(dimension)
        // Find the smallest size that's >= targetDimension
        return allCases.first(where: { $0.rawValue >= targetDimension }) ?? .large
    }
    
    /// The dimension value in points
    public var pointValue: Int { return rawValue }
}

// MARK: - Image Manager

public actor ImageManager {
    private let memoryCache: ImageMemoryCache
    private let diskCache: ImageDiskCache?
    private let urlSession: URLSession
    private var memoryPressureTask: Task<Void, Never>?
    
    private struct InFlightEntry {
        let id: UUID
        let task: Task<(UIImage, ImageSource), Error>
    }
    private var inFlight: [URL: InFlightEntry] = [:]
    
    public enum CachePolicy: Sendable {
        /// Memory only
        case memory
        /// Disk + memory for persistence between launches
        case disk
        /// Skip all caches
        case none
    }
    
    public enum ImageSource: Sendable {
        /// Image loaded from in-memory cache (fastest)
        case memory
        /// Image loaded from disk cache
        case disk
        /// Image downloaded from network
        case network
    }
    
    private let memoryCacheSize: Int
    private let diskCacheSize: Int
    private let defaultMaxAge: TimeInterval
    
    public static let defaultMemoryLimitBytes = 400 * 1024 * 1024
    public static let defaultDiskLimitBytes: Int64 = 250 * 1024 * 1024
    public static let defaultTTLDays = 30
    
    public struct CacheSnapshot: Sendable {
        public let diskUsageBytes: Int64
        public let diskEntryCount: Int
        public let diskLimitBytes: Int64
        public let memoryLimitBytes: Int
        public let defaultTTLDays: Int
    }
    
    public init(
        memoryCacheSize: Int = defaultMemoryLimitBytes,
        diskCacheSize: Int = Int(defaultDiskLimitBytes),
        defaultMaxAge: TimeInterval = TimeInterval(defaultTTLDays * 24 * 60 * 60)
    ) {
        self.memoryCacheSize = memoryCacheSize
        self.diskCacheSize = diskCacheSize
        self.defaultMaxAge = defaultMaxAge
        
        // Initialize memory cache
        self.memoryCache = ImageMemoryCache(totalCostLimit: memoryCacheSize)
        
        let urlSessionConfig = URLSessionConfiguration.default
        urlSessionConfig.urlCache = nil
        urlSessionConfig.httpMaximumConnectionsPerHost = 6
        urlSessionConfig.timeoutIntervalForRequest = 20
        urlSessionConfig.timeoutIntervalForResource = 60
        self.urlSession = URLSession(configuration: urlSessionConfig)
        
        // Initialize disk cache - optional in case caches directory is unavailable
        self.diskCache = try? ImageDiskCache(
            directory: "ImageCache",
            maxSizeInBytes: Int64(diskCacheSize),
            defaultTTL: defaultMaxAge
        )
        
        Task {
            await setupMemoryPressureHandling()
        }
    }
    
    /// Load an image from the given URL with the specified cache policy
    /// Returns the image and its source (memory, disk, or network)
    public func loadImage(from url: URL, policy: CachePolicy = .disk) async throws -> (UIImage, ImageSource) {
        // Check memory cache first
        if policy != .none, let cached = memoryCache[url] {
            return (cached, .memory)
        }
        
        if policy == .disk {
            if let data = try? await diskCache?.retrieve(for: url),
               let uiImage = UIImage(data: data) {
                // Promote to memory cache
                memoryCache[url] = uiImage
                return (uiImage, .disk)
            }
        }

        if let existing = inFlight[url] {
            return try await existing.task.value
        }

        let entryID = UUID()
        let task = Task<(UIImage, ImageSource), Error> {
            let data = try await self.downloadImageData(from: url)
            guard let uiImage = UIImage(data: data) else {
                throw LoadError.invalidImageData
            }
            await self.storeInCache(data: data, uiImage: uiImage, url: url, policy: policy)
            return (uiImage, .network)
        }
        inFlight[url] = InFlightEntry(id: entryID, task: task)

        Task {
            try? await task.value
            await self.clearInFlight(for: url, id: entryID)
        }

        return try await task.value
    }

    private func clearInFlight(for url: URL, id: UUID) {
        guard let current = inFlight[url], current.id == id else { return }
        inFlight[url] = nil
    }
    
    
    private func retrieveFromCache(url: URL, policy: CachePolicy) async -> UIImage? {
        switch policy {
        case .none:
            return nil
            
        case .memory:
            return memoryCache[url]
            
        case .disk:
            // Check memory first
            if let cached = memoryCache[url] {
                return cached
            }
            
            // Check disk
            if let data = try? await diskCache?.retrieve(for: url),
               let uiImage = UIImage(data: data) {
                // Promote to memory cache
                memoryCache[url] = uiImage
                return uiImage
            }
            
            return nil
        }
    }
    
    private func storeInCache(data: Data, uiImage: UIImage, url: URL, policy: CachePolicy) async {
        switch policy {
        case .none:
            break
            
        case .memory:
            memoryCache[url] = uiImage
            
        case .disk:
            memoryCache[url] = uiImage
            Task {
                try? await diskCache?.store(data, for: url)
            }
        }
    }
    
    private func downloadImageData(from url: URL) async throws -> Data {
        let (data, response): (Data, URLResponse)
        do {
            (data, response) = try await urlSession.data(from: url)
        } catch {
            throw LoadError.invalidResponse
        }
        
        guard let httpResponse = response as? HTTPURLResponse,
              (200...299).contains(httpResponse.statusCode) else {
            throw LoadError.invalidResponse
        }
        
        return data
    }
    
    // MARK: - Cache Management
    
    public func clearMemoryCache() {
        memoryCache.removeAll()
    }
    
    public func clearDiskCache() async throws {
        try await diskCache?.removeAll()
    }
    
    public func clearAllCaches() async throws {
        clearMemoryCache()
        try await clearDiskCache()
    }
    
    public func cacheSnapshot() async -> CacheSnapshot {
        CacheSnapshot(
            diskUsageBytes: await diskCache?.totalSize() ?? 0,
            diskEntryCount: await diskCache?.count() ?? 0,
            diskLimitBytes: Int64(diskCacheSize),
            memoryLimitBytes: memoryCacheSize,
            defaultTTLDays: Int(defaultMaxAge / (24 * 60 * 60))
        )
    }

    private static let legacyURLCacheClearedKey = "image_url_cache_cleared_v1"

    /// Clears unbounded `URLCache.shared` entries left by legacy image loaders once after upgrade.
    public static func clearLegacyURLCacheIfNeeded() {
        Task(priority: .utility) {
            let defaults = UserDefaults.standard
            guard !defaults.bool(forKey: legacyURLCacheClearedKey) else { return }
            URLCache.shared.removeAllCachedResponses()
            defaults.set(true, forKey: legacyURLCacheClearedKey)
        }
    }
    
    // MARK: - Memory Pressure Handling
    
    private func setupMemoryPressureHandling() {
        memoryPressureTask = Task { [weak self] in
            for await _ in NotificationCenter.default.notifications(
                named: UIApplication.didReceiveMemoryWarningNotification
            ) {
                await self?.handleMemoryPressure()
            }
        }
    }
    
    private func handleMemoryPressure() {
        memoryCache.removeAll()
    }
    
    deinit {
        memoryPressureTask?.cancel()
    }
}

// MARK: - ImageManager.LoadError

extension ImageManager {
    public enum LoadError: Error {
        case invalidURL
        case invalidResponse
        case invalidImageData
        case deallocated
        case notCached
    }
}
