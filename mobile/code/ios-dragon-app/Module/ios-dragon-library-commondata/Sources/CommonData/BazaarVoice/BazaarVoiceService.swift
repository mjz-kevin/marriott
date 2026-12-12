//
//  BazaarVoiceService.swift
//  CommonData
//
//  Created by czhan767 on 2025/12/18.
//

import Foundation
import BVSDK
import Synchronization

@MainActor
public class BazaarVoiceService {
    
    public static let shared = BazaarVoiceService()
    
    private init() {}
    
    // MARK: - SDK Initialization (Objective-C BVSDK.xcframework)
    
    private static let initLock = NSLock()
    private static var isInitialized: Bool = false
    
    private let cache = Mutex<[String: (averageRating: Double, reviewCount: Int)]>([:])
    
    ///
    /// - Parameters:
    ///   - apiKeyConversations: Conversations API Key
    ///   - clientId: Bazaarvoice Client ID
    ///   - configType: `.prod` or `.staging`
    ///   - logLevel: BVSDK Log Level
    public static func initialize(
        apiKeyConversations: String = "cadgn4i4e5LKJ6wXD1Uxg78I7UuM19kdFO3a7BUYrbjbU",
        clientId: String = "marriott-2",
        configType: BVConfigurationType = .prod,
        logLevel: BVLogLevel = .fault
    ) {
        initLock.lock()
        defer { initLock.unlock() }
        
        guard !isInitialized else { return }
        
        let config: [String: Any] = [
            "apiKeyConversations": apiKeyConversations,
            "clientId": clientId
        ]
        
        BVSDKManager.configure(withConfiguration: config, configType: configType)
        BVSDKManager.shared().setLogLevel(logLevel)
        isInitialized = true
    }
    
    
    /// Public function to fetch property rating informations
    /// - Parameter propertyIds: An array of property Marsha code
    /// - Returns: Property rating & review count
    public func fetchRatings(for propertyIds: [String]) async -> [String: (averageRating: Double, reviewCount: Int)] {
        guard !propertyIds.isEmpty else {
            return [:]
        }
        
        // BVBulkRatingsRequest limit 50 productIds at most per request.
        let uniqueIds = Array(Set(propertyIds).subtracting(cache.withLock(\.keys)))
        var merged: [String: (averageRating: Double, reviewCount: Int)] = cache.withLock { dict in
            let cachedKeys = Set(propertyIds).intersection(dict.keys)
            return dict.filter { (key, _) in cachedKeys.contains(key) }
        }
        defer {
            cache.withLock { dict in dict.merge(merged) { _, new in new } }
        }
        
        for chunk in uniqueIds.chunks(ofCount: 50) {
            let partial = await fetchRatingsChunk(for: Array(chunk))
            merged.merge(partial, uniquingKeysWith: { _, new in new })
        }
        
        for propertyId in propertyIds where merged[propertyId] == nil {
            merged[propertyId] = Self.defaultRating
        }
        
        return merged
    }
    
    // MARK: - Private
    
    private static let defaultRating: (averageRating: Double, reviewCount: Int) = (0.0, 0)
    
    private func fetchRatingsChunk(for propertyIds: [String]) async -> [String: (averageRating: Double, reviewCount: Int)] {
        guard !propertyIds.isEmpty else { return [:] }
        
        guard Self.isInitialized else {
            var ratings: [String: (averageRating: Double, reviewCount: Int)] = [:]
            for propertyId in propertyIds { ratings[propertyId] = Self.defaultRating }
            return ratings
        }
        
        return await withCheckedContinuation { continuation in
            let request = BVBulkRatingsRequest(
                productIds: propertyIds,
                statistics: .bulkRatingReviews
            )
            
            request.load { response in
                var ratings: [String: (averageRating: Double, reviewCount: Int)] = [:]
                
                for product in response.results {
                    guard let productId = product.productId else { continue }
                    
                    if let stats = product.reviewStatistics,
                       let avg = stats.averageOverallRating?.doubleValue,
                       let count = stats.totalReviewCount?.intValue {
                        ratings[productId] = (averageRating: avg, reviewCount: count)
                    } else {
                        ratings[productId] = Self.defaultRating
                    }
                }
                
                for propertyId in propertyIds where ratings[propertyId] == nil {
                    ratings[propertyId] = Self.defaultRating
                }
                
                continuation.resume(returning: ratings)
            } failure: { errors in
                if let first = errors.first {
                    print("BazaarVoice API Error: \(first.localizedDescription)")
                }
                
                var ratings: [String: (averageRating: Double, reviewCount: Int)] = [:]
                for propertyId in propertyIds { ratings[propertyId] = Self.defaultRating }
                continuation.resume(returning: ratings)
            }
        }
    }
}

