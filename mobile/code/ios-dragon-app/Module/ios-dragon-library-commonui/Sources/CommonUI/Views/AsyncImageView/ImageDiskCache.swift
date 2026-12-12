//
//  ImageDiskCache.swift
//  CommonUI
//
//  Created by Paul Kim on 7/2/25.
//

import Foundation
import CryptoKit

actor ImageDiskCache {
 
    private struct IndexEntry: Codable {
        let size: Int64
        let createdAt: Date
        let expiresAt: Date
    }
    
    private let storageURL: URL
    private let maxSizeInBytes: Int64
    private let defaultTTL: TimeInterval
    
    private var index: [URL: IndexEntry] = [:]
    private var lastAccessTimes: [URL: Date] = [:]
    
    private let indexFileName = "image_index.json"
    private var indexURL: URL {
        storageURL.appendingPathComponent(indexFileName)
    }
    
    // MARK: - Initialization
    
    /// Creates a new image disk cache with the specified configuration.
    /// - Parameters:
    ///   - directory: The name of the directory where images will be stored.
    ///   - maxSizeInBytes: Maximum total size of cached images in bytes.
    ///   - defaultTTL: Default time-to-live for cached images in seconds. Defaults to 30 days.
    public init(
        directory: String,
        maxSizeInBytes: Int64 = 500 * 1024 * 1024,
        defaultTTL: TimeInterval = 30 * 24 * 60 * 60 // 30 days
    ) throws {
        guard let cachesURL = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask).first else {
            throw CacheError.noCachesDirectory
        }
        self.storageURL = cachesURL.appendingPathComponent(directory)
        self.maxSizeInBytes = maxSizeInBytes
        self.defaultTTL = defaultTTL
        
        // Create directory if needed
        try? FileManager.default.createDirectory(
            at: storageURL,
            withIntermediateDirectories: true
        )
        
        Task {
            try? await loadIndex()
            try? await removeExpiredImages()
        }
    }
    
    public func store(_ data: Data, for url: URL, ttl: TimeInterval? = nil) async throws {
        try Task.checkCancellation()
        
        let fileURL = url.cacheFileURL(in: storageURL)
        
        let effectiveTTL = ttl ?? defaultTTL
        let expiresAt = Date.now.addingTimeInterval(effectiveTTL)
        
        try await write(data, to: fileURL)
        
        index[url] = IndexEntry(
            size: Int64(data.count),
            createdAt: .now,
            expiresAt: expiresAt
        )
        
        lastAccessTimes[url] = .now
        
        // Enforce storage policy if we're over the limit
        let currentSize = await totalSize()
        if currentSize > maxSizeInBytes {
            try await enforceStoragePolicy()
        }
        
        try await saveIndex()
    }
    
    /// Retrieve image data
    public func retrieve(for url: URL) async throws -> Data? {
        try Task.checkCancellation()
        
        guard let indexEntry = index[url] else { 
            return nil 
        }
        
        // Remove data if expired
        if .now > indexEntry.expiresAt {
            try await remove(for: url)
            return nil
        }
        
        let fileURL = url.cacheFileURL(in: storageURL)
        
        guard FileManager.default.fileExists(atPath: fileURL.path) else {
            index.removeValue(forKey: url)
            try await saveIndex()
            return nil
        }
        
        let data = try await read(from: fileURL)
        
        lastAccessTimes[url] = .now
        
        return data
    }
    
    /// Remove a cached image
    public func remove(for url: URL) async throws {
        try Task.checkCancellation()
        
        guard index[url] != nil else { return }
        
        let fileURL = url.cacheFileURL(in: storageURL)
        try? FileManager.default.removeItem(at: fileURL)
        
        index.removeValue(forKey: url)
        lastAccessTimes.removeValue(forKey: url)
        
        try await saveIndex()
    }
    
    /// Remove all cached images
    public func removeAll() async throws {
        try Task.checkCancellation()
        
        for (url, _) in index {
            try Task.checkCancellation()
            
            let fileURL = url.cacheFileURL(in: storageURL)
            try? FileManager.default.removeItem(at: fileURL)
        }
        
        index.removeAll()
        lastAccessTimes.removeAll()
        
        try await saveIndex()
    }
    
    /// Remove expired images
    public func removeExpiredImages() async throws {
        try Task.checkCancellation()
        
        let expiredKeys = index.compactMap { key, entry in
            entry.expiresAt < .now ? key : nil
        }
        
        for key in expiredKeys {
            try Task.checkCancellation()
            try await remove(for: key)
        }
    }
    
    /// Check if image exists and hasn't expired
    public func contains(_ url: URL) async -> Bool {
        guard let entry = index[url] else { return false }
        return .now < entry.expiresAt
    }
    
    /// Get total cache size in bytes
    public func totalSize() async -> Int64 {
        index.values.reduce(0) { $0 + $1.size }
    }
    
    /// Get number of cached images
    public func count() async -> Int {
        index.count
    }
    
}

// MARK: - Private Methods

extension ImageDiskCache {
    
    private func loadIndex() async throws {
        try Task.checkCancellation()
        
        guard FileManager.default.fileExists(atPath: indexURL.path) else { return }
        
        let data = try await read(from: indexURL)
        
        try Task.checkCancellation()
        
        index = try JSONDecoder().decode([URL: IndexEntry].self, from: data)
    }
    
    private func saveIndex() async throws {
        try Task.checkCancellation()
        
        let data = try JSONEncoder().encode(index)
        try await write(data, to: indexURL)
    }
    
    private func enforceStoragePolicy() async throws {
        while await totalSize() > maxSizeInBytes {
            try Task.checkCancellation()
            
            guard let urlToRemove = selectURLForEviction() else { break }
            try await remove(for: urlToRemove)
        }
    }
    
    private func selectURLForEviction() -> URL? {
        // Least Recently Used
        return lastAccessTimes.min(by: { $0.value < $1.value })?.key
    }
    
    private func write(_ data: Data, to url: URL) async throws {
        try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Void, Error>) in
            Task.detached(priority: .utility) {
                do {
                    try Task.checkCancellation()
                    try data.write(to: url, options: .atomic)
                    continuation.resume()
                } catch {
                    continuation.resume(throwing: error)
                }
            }
        }
    }
    
    private func read(from url: URL) async throws -> Data {
        return try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Data, Error>) in
            Task.detached(priority: .utility) {
                do {
                    try Task.checkCancellation()
                    let data = try Data(contentsOf: url)
                    continuation.resume(returning: data)
                } catch {
                    continuation.resume(throwing: error)
                }
            }
        }
    }
    
}

// MARK: - ImageDiskCache.CacheError

extension ImageDiskCache {
    public enum CacheError: Error {
        case noCachesDirectory
    }
}

extension URL {
    func cacheFileURL(in directory: URL) -> URL {
        // Hash the URL to create a filename
        let data = Data(self.absoluteString.utf8)
        let hash = SHA256.hash(data: data)
        let fileName = hash.map { String(format: "%02x", $0) }.joined()
        return directory.appendingPathComponent(fileName)
    }
}
