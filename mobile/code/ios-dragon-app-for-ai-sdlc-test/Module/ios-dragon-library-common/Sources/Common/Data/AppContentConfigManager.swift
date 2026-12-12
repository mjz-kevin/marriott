import SwiftUI

// MARK: - App Content Config Manager

public final class AppContentConfigManager: RemoteConfigurationManager<AppConfiguration> {
    public static let shared = AppContentConfigManager()

    private static var remoteURL: URL {
        URL(string: "\(GatewayEnvironment.configBaseURL)/mobilecontent_cn.json")!
    }

    private init() {
        super.init(
            defaultValue: AppConfiguration(),
            remoteURL: Self.remoteURL,
            cacheKey: "cached_app_content_config",
            bundleFileName: "mobilecontent_cn",
            loadPolicy: .remoteThenFallback
        )
    }
}

// MARK: - EnvironmentValues Extension

public extension EnvironmentValues {
    @Entry var appConfig: AppConfiguration = AppConfiguration()
}

// MARK: - View Extension

public extension View {
    func appConfiguration(_ configuration: AppConfiguration) -> some View {
        environment(\.appConfig, configuration)
    }
}

