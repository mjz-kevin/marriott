//
//  UXLService.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/19/24.
//

import Foundation
import Combine
import Common
import CommonData
import UXL
import Apollo
@_spi(Execution) @_spi(Unsafe) @_spi(Internal) import ApolloAPI

final class UXLService: UXLProvider, @unchecked Sendable {
    
    let uxl: GraphQLProvider
    var basicAuthUXL: GraphQLProvider? = nil

    var useCommerce: Bool = true
    var useHotelOps: Bool = true

    /// TTL metadata cache for managing cache policies
    let ttlCache = CachePolicyCoordinator()

    /// Property store for property data operations
    let propertyStore: PropertyStore?

    /// Device identifier for hotel operations (uses centralized BaseFoundation.deviceIdentifier)
    var deviceId: String { BaseFoundation.deviceIdentifier }

    /// Customer identifier (updated when auth changes)
    var customerId: String?

    init(uxl: GraphQLProvider, propertyStore: PropertyStore?) {
        self.uxl = uxl
        self.propertyStore = propertyStore
    }

    /// Returns the authenticated customer ID or throws if not authenticated.
    /// Used by actions that require authentication.
    func getAuthenticatedCustomerId() throws -> String {
        guard let customerId else {
            throw DataStoreError.requiresGuestData(context: nil, error: nil)
        }
        return customerId
    }
}

// MARK: - TTL Metadata Cache

/// Simple actor-based TTL cache for GraphQL queries
actor CachePolicyCoordinator {
    private var timestamps: [String: Date] = [:]

//    func determineCachePolicy(
//        for cacheKey: String,
//        ttl: TimeInterval,
//        force: Bool = false
//    ) -> CachePolicy.Query.SingleResponse {
//        if force {
//            return .networkFirst
//        }
//
//        if let timestamp = timestamps[cacheKey],
//           Date.now.timeIntervalSince(timestamp) < ttl {
//            return .cacheFirst
//        }
//
//        return .networkFirst
//    }

    func determineFetchBehavior(
        for cacheKey: String,
        ttl: TimeInterval,
        force: Bool = false
    ) -> FetchBehavior {
        if force {
            return .NetworkOnly
        }

        if let timestamp = self.timestamps[cacheKey] {
            let age = Date.now.timeIntervalSince(timestamp)
            if age < ttl {
                return .CacheFirst
            }
        }

        return .CacheAndNetwork
    }

    func recordFetch(for cacheKey: String) {
        timestamps[cacheKey] = .now
    }
}

extension GraphQLQuery {

    var cacheKey: String {
        let queryIdentifier: String
        if let operationId = Self.operationDocument.operationIdentifier {
            queryIdentifier = operationId
        } else if let definition = Self.operationDocument.definition {
            queryIdentifier = definition.queryDocument
        } else {
            queryIdentifier = Self.operationName
        }

        guard let variables = __variables, !variables.isEmpty else {
            return queryIdentifier
        }

        // Convert variables to JSON using Apollo's encoding, then serialize with sorted keys
        var jsonDict: [String: Any] = [:]
        for (key, value) in variables {
            if let jsonEncodable = value._jsonEncodableValue {
                jsonDict[key] = jsonEncodable._jsonValue
            }
        }

        if let data = try? JSONSerialization.data(withJSONObject: jsonDict, options: [.sortedKeys]),
           let json = String(data: data, encoding: .utf8) {
            return "\(queryIdentifier):\(json)"
        }

        // Fallback if JSON encoding fails
        let fallback = variables.keys.sorted().joined(separator: ",")
        return "\(queryIdentifier):\(fallback)"
    }

    var variablesDescription: String {
        (__variables ?? [:])
            .sorted { $0.key < $1.key }
            .map { "\($0.key):\($0.value)" }
            .joined(separator: ", ")
    }
}
