//
//  PluginCapabilities.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/3/25.
//

import Foundation

/// Capabilities supported by a vendor plugin
public struct PluginCapabilities: Sendable {
    public let supportsProximityUnlock: Bool
    public let supportsSeamlessUnlock: Bool
    public let supportsBLEBeacons: Bool
    public let requiresNetworkForUnlock: Bool

    public init(
        supportsProximityUnlock: Bool,
        supportsSeamlessUnlock: Bool,
        supportsBLEBeacons: Bool,
        requiresNetworkForUnlock: Bool
    ) {
        self.supportsProximityUnlock = supportsProximityUnlock
        self.supportsSeamlessUnlock = supportsSeamlessUnlock
        self.supportsBLEBeacons = supportsBLEBeacons
        self.requiresNetworkForUnlock = requiresNetworkForUnlock
    }
}

// MARK: - Mock Data for Testing
extension PluginCapabilities {
    public static let vingCapabilities = PluginCapabilities(
        supportsProximityUnlock: true,
        supportsSeamlessUnlock: true,
        supportsBLEBeacons: false,
        requiresNetworkForUnlock: false
    )

    public static let onityCapabilities = PluginCapabilities(
        supportsProximityUnlock: true,
        supportsSeamlessUnlock: false,
        supportsBLEBeacons: true,
        requiresNetworkForUnlock: true
    )
}
