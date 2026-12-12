import Foundation

// MARK: - URL Session Protocol

public protocol URLSessionProtocol: Sendable {
    func data(from url: URL) async throws -> (Data, URLResponse)
}

extension URLSession: URLSessionProtocol {}

// MARK: - App Configuration Service

public protocol AppConfigurationProviding<Configuration>: Sendable {
    associatedtype Configuration: Sendable, Codable
    func loadConfiguration() async throws -> Configuration
    func configuration() async -> Configuration?
}

@MainActor
@Observable
public final class AppConfigurationService<Configuration: Sendable & Codable>: AppConfigurationProviding {

    // MARK: - Properties
    
    private let configurationURL: URL
    private let bundleURL: URL?
    private let urlSession: URLSessionProtocol
    private var cacheKey: String?
    private let maxCacheAge: TimeInterval = 3600 // 1 hour
    
    public private(set) var currentConfiguration: Configuration?
    public private(set) var isLoading = false
    public private(set) var lastError: Error?
    public private(set) var lastUpdateDate: Date?
    
    // MARK: - Initialization
    
    public init(
        configurationURL: URL,
        bundleName: String,
        urlSession: URLSessionProtocol,
        cacheKey: String? = nil
    ) {
        self.configurationURL = configurationURL
        self.urlSession = urlSession
        self.bundleURL = Bundle.module.url(forResource: bundleName, withExtension: "json")
        self.cacheKey = cacheKey
    }
    
    // MARK: - Public Methods
    
    /// Loads configuration with remote fetch and local fallback
    public func loadConfiguration() async throws -> Configuration {
        isLoading = true
        defer { isLoading = false }
        
        // Try to load from remote first
        do {
            let configuration = try await fetchRemoteConfiguration()
            await MainActor.run {
                self.currentConfiguration = configuration
                self.lastUpdateDate = Date()
                self.lastError = nil
            }
            
            // Cache the successful configuration
            cacheConfiguration(configuration)
            return configuration
            
        } catch {
            await MainActor.run {
                self.lastError = error
            }
            
            // Try cached version if remote fails
            if let cachedConfiguration = loadCachedConfiguration() {
                await MainActor.run {
                    self.currentConfiguration = cachedConfiguration
                }
                return cachedConfiguration
            }
            
            // Fall back to bundled version
            if let bundledConfiguration = try loadBundledConfiguration() {
                await MainActor.run {
                    self.currentConfiguration = bundledConfiguration
                }
                return bundledConfiguration
            }
            
            // Re-throw the original error if all fallbacks fail
            throw error
        }
    }
    
    /// Returns current configuration or attempts to load if not available
    public func configuration() async -> Configuration? {
        if let current = currentConfiguration {
            return current
        }
        
        return try? await loadConfiguration()
    }
    
    /// Forces a refresh of the configuration from remote
    public func refreshConfiguration() async throws -> Configuration {
        return try await loadConfiguration()
    }
    
    /// Clears cached configuration
    public func clearCache() {
        guard let cacheKey = cacheKey else { return }
        UserDefaults.standard.removeObject(forKey: cacheKey)
        UserDefaults.standard.removeObject(forKey: "\(cacheKey)_timestamp")
    }
    
    // MARK: - Private Methods
    
    private func fetchRemoteConfiguration() async throws -> Configuration {
        let (data, response) = try await urlSession.data(from: configurationURL)
        
        guard let httpResponse = response as? HTTPURLResponse,
              200...299 ~= httpResponse.statusCode else {
            throw AppConfigurationError.invalidResponse
        }
        
        return try decodeConfiguration(from: data)
    }
    
    private func loadBundledConfiguration() throws -> Configuration? {
        guard let bundleURL = bundleURL else {
            throw AppConfigurationError.bundleResourceNotFound
        }
        
        let data = try Data(contentsOf: bundleURL)
        return try decodeConfiguration(from: data)
    }
    
    private func loadCachedConfiguration() -> Configuration? {
        guard let cacheKey = cacheKey, let timestamp = UserDefaults.standard.object(forKey: "\(cacheKey)_timestamp") as? Date,
              Date().timeIntervalSince(timestamp) < maxCacheAge,
              let data = UserDefaults.standard.data(forKey: cacheKey) else {
            return nil
        }
        
        return try? decodeConfiguration(from: data)
    }
    
    private func cacheConfiguration(_ configuration: Configuration) {
        guard let cacheKey = cacheKey else { return }
        do {
            let data = try JSONEncoder().encode(configuration)
            UserDefaults.standard.set(data, forKey: cacheKey)
            UserDefaults.standard.set(Date(), forKey: "\(cacheKey)_timestamp")
        } catch {
            print("Failed to cache configuration: \(error)")
        }
    }
    
    private func decodeConfiguration(from data: Data) throws -> Configuration {
        let decoder = JSONDecoder()
        
        do {
            return try decoder.decode(Configuration.self, from: data)
        } catch {
            throw AppConfigurationError.decodingFailed(error)
        }
    }
}

// MARK: - App Configuration Errors

public enum AppConfigurationError: Error, LocalizedError, Sendable {
    case invalidResponse
    case decodingFailed(Error)
    case bundleResourceNotFound
    case networkError(Error)
    
    public var errorDescription: String? {
        switch self {
        case .invalidResponse:
            return "Invalid response from configuration server"
        case .decodingFailed(let error):
            return "Failed to decode configuration: \(error.localizedDescription)"
        case .bundleResourceNotFound:
            return "Bundled configuration resource not found"
        case .networkError(let error):
            return "Network error: \(error.localizedDescription)"
        }
    }
}

// MARK: - App Link Service

public final class AppLinkService: Sendable {
    
    private let configurationService: any AppConfigurationProviding<AppConfiguration>
    private let defaultLocale: String
    
    public init(
        configurationService: any AppConfigurationProviding<AppConfiguration>,
        defaultLocale: String = Locale.current.language.languageCode?.identifier ?? "en"
    ) {
        self.configurationService = configurationService
        self.defaultLocale = defaultLocale
    }
    
    /// Builds a URL for the specified link name with locale support
    /// - Parameters:
    ///   - linkName: The app link name
    ///   - locale: Optional locale code, defaults to system locale
    ///   - program: Optional program identifier for program-specific links
    /// - Returns: URL if found, nil otherwise
    public func buildURL(
        for linkName: AppLinkName,
        locale: String? = nil,
        program: String? = nil
    ) async -> URL? {
        
        guard let configuration = await configurationService.configuration() else {
            return nil
        }
        
        let links = configuration.mobileNativeAppLinks
        let targetLocale = locale ?? defaultLocale
        
        // Try program-specific link first if program is provided
        if let program = program {
            let programSpecificName = "\(program)\(linkName.rawValue.capitalizingFirstLetter())"
            if let urlString = links.link(for: programSpecificName, locale: targetLocale),
               let url = URL(string: urlString) {
                return url
            }
        }
        
        // Try regular link with locale
        if let urlString = links.link(for: linkName, locale: targetLocale),
           let url = URL(string: urlString) {
            return url
        }
        
        return nil
    }
    
    /// Gets all available locales for a specific link
    /// - Parameter linkName: The app link name
    /// - Returns: Array of available locale codes
    public func availableLocales(for linkName: AppLinkName) async -> [String] {
        guard let configuration = await configurationService.configuration() else {
            return []
        }
        
        return configuration.mobileNativeAppLinks.availableLocales(for: linkName)
    }
    
    /// Checks if a link is available for the specified locale
    /// - Parameters:
    ///   - linkName: The app link name
    ///   - locale: The locale code to check
    /// - Returns: True if the link is available specifically in the specified locale (not fallback)
    public func isLinkAvailable(for linkName: AppLinkName, locale: String) async -> Bool {
        guard let configuration = await configurationService.configuration() else {
            return false
        }
        
        let links = configuration.mobileNativeAppLinks
        return links.hasLink(for: linkName, locale: locale)
    }
}

// MARK: - String Extension

private extension String {
    func capitalizingFirstLetter() -> String {
        return prefix(1).capitalized + dropFirst()
    }
}
