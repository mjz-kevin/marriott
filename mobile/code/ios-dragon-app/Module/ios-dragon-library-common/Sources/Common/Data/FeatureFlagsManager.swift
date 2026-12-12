//
//  FeatureFlagsManager.swift
//  Common
//
//  Created by mhou516 on 2026/2/2.
//

import Foundation
import SwiftUI

// MARK: - Feature Flags Manager

public final class FeatureFlagsManager: RemoteConfigurationManager<FeatureFlagConfiguration> {
    public static let shared = FeatureFlagsManager()

    private static var remoteURL: URL {
        URL(string: "\(GatewayEnvironment.configBaseURL)/featureflags_ios_cn_v2.json")!
    }

    private init() {
        super.init(
            defaultValue: FeatureFlagConfiguration(),
            remoteURL: Self.remoteURL,
            cacheKey: FeatureFlagConfiguration.cachedKey,
            bundleFileName: "featureflags_ios_cn_v2"
        )
    }
}

// MARK: - EnvironmentValues Extension

public extension EnvironmentValues {
    @Entry var featureFlags: FeatureFlags = FeatureFlags()
}

// MARK: - View Extension

public extension View {
    func featureFlags(_ flags: FeatureFlags) -> some View {
        environment(\.featureFlags, flags)
    }
}
