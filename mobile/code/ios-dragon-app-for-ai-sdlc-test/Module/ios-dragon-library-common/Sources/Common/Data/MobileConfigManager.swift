import SwiftUI

// MARK: - Mobile Config Manager

public final class MobileConfigManager: RemoteConfigurationManager<MobileConfiguration> {
    public static let shared = MobileConfigManager()

    private static var remoteURL: URL {
        URL(string: "\(GatewayEnvironment.configBaseURL)/mobileconfig_cn.json")!
    }

    private init() {
        super.init(
            defaultValue: MobileConfiguration(),
            remoteURL: Self.remoteURL,
            cacheKey: "cached_mobile_config",
            bundleFileName: "mobileconfig_cn"
        )
    }
}

// MARK: - EnvironmentValues Extension


public extension EnvironmentValues {
    /// Access to the mobile configuration through the environment
    /// Usage: @Environment(\.mobileConfig) var mobileConfig
    @Entry var mobileConfig: MobileConfiguration = MobileConfiguration()
}

// MARK: - View Extension for Setting mobileConfiguration

public extension View {
    /// Sets the mobile configuration in the environment
    /// - Parameter configuration: The mobileConfiguration to inject into the environment
    /// - Returns: A view with the mobile configuration available in its environment
    func mobileConfiguration(_ configuration: MobileConfiguration) -> some View {
        environment(\.mobileConfig, configuration)
    }
}

