//
//  RemoteConfigurationManager.swift
//  Common
//
//  Created by mhou516 on 2026/2/4.
//

import Foundation
import Synchronization

public enum RemoteConfigurationLoadPolicy: Sendable {
    case remoteThenFallback
    case bundleOnly
}

protocol RemoteConfigurationURLSessionProtocol: Sendable {
    func data(for request: URLRequest) async throws -> (Data, URLResponse)
}

extension URLSession: RemoteConfigurationURLSessionProtocol {
    func data(for request: URLRequest) async throws -> (Data, URLResponse) {
        try await data(for: request, delegate: nil)
    }
}

// MARK: - Remote Configuration Manager

@Observable
public class RemoteConfigurationManager<T: Codable & Sendable>: @unchecked Sendable {
    // MARK: - Properties
    
    public private(set) var configuration: T
    
    public let remoteURL: URL
    private let cacheKey: String
    private let bundleFileName: String?
    private let loadPolicy: RemoteConfigurationLoadPolicy
    private let urlSession: RemoteConfigurationURLSessionProtocol
    private let maxRemoteFetchAttempts: Int
    private let remoteFetchRetryDelay: Duration
    private let loadTask: Mutex<Task<Void, Never>?> = Mutex(nil)
    
    // MARK: - Initialization

    public init(
        defaultValue: T,
        remoteURL: URL,
        cacheKey: String,
        bundleFileName: String? = nil,
        loadPolicy: RemoteConfigurationLoadPolicy = .remoteThenFallback
    ) {
        self.remoteURL = remoteURL
        self.cacheKey = cacheKey
        self.bundleFileName = bundleFileName
        self.loadPolicy = loadPolicy
        
        var configuration = URLSessionConfiguration.default
        configuration.waitsForConnectivity = true
        configuration.timeoutIntervalForResource = 8
        self.urlSession = URLSession(configuration: configuration)
        self.maxRemoteFetchAttempts = 2
        self.remoteFetchRetryDelay = .milliseconds(500)
        self.configuration = Self.initialConfiguration(
            defaultValue: defaultValue,
            cacheKey: cacheKey,
            bundleFileName: bundleFileName,
            loadPolicy: loadPolicy
        )
    }

    init(
        defaultValue: T,
        remoteURL: URL,
        cacheKey: String,
        bundleFileName: String? = nil,
        loadPolicy: RemoteConfigurationLoadPolicy = .remoteThenFallback,
        urlSession: RemoteConfigurationURLSessionProtocol,
        maxRemoteFetchAttempts: Int = 2,
        remoteFetchRetryDelay: Duration = .milliseconds(500)
    ) {
        self.remoteURL = remoteURL
        self.cacheKey = cacheKey
        self.bundleFileName = bundleFileName
        self.loadPolicy = loadPolicy
        self.urlSession = urlSession
        self.maxRemoteFetchAttempts = max(maxRemoteFetchAttempts, 1)
        self.remoteFetchRetryDelay = remoteFetchRetryDelay
        self.configuration = Self.initialConfiguration(
            defaultValue: defaultValue,
            cacheKey: cacheKey,
            bundleFileName: bundleFileName,
            loadPolicy: loadPolicy
        )
    }

    private static func initialConfiguration(
        defaultValue: T,
        cacheKey: String,
        bundleFileName: String?,
        loadPolicy: RemoteConfigurationLoadPolicy
    ) -> T {
        if loadPolicy == .bundleOnly,
           let bundled = Self.loadFromBundle(bundleFileName: bundleFileName) {
            return bundled
        } else if let cached = Self.loadFromCache(cacheKey: cacheKey) {
            return cached
        } else if let bundled = Self.loadFromBundle(bundleFileName: bundleFileName) {
            return bundled
        } else {
            return defaultValue
        }
    }

    // MARK: - Remote Loading

    private func loadRemoteConfiguration() async {
        let task = loadTask.withLock { task in
            let resultTask: Task<Void, Never>
            
            if let task {
                resultTask = task
            } else {
                resultTask = Task.detached {
                    guard let loadedConfig = try? await self.fetchRemote() else { return }
                    await MainActor.run {
                        self.configuration = loadedConfig
                    }
                    self.saveToCache(loadedConfig)
                }
                task = resultTask
            }
            return resultTask
        }
        
        try? await task.value
    }

    public func waitForLoad() async {
        await loadRemoteConfiguration()
    }

    public func refresh() async {
        guard loadPolicy == .remoteThenFallback else { return }
        
        loadTask.withLock { task in
            task?.cancel()
            task = nil
        }
        await loadRemoteConfiguration()
    }

    public func fetchRawConfigurationData() async throws -> Data {
        NetworkDiagnostics.prepare()
        var lastError: Error?

        for attempt in 1...maxRemoteFetchAttempts {
            do {
                return try await fetchRawConfigurationDataOnce()
            } catch {
                lastError = error
                let willRetry = attempt < maxRemoteFetchAttempts && Task.isCancelled == false
                // Do not await diagnostics — keep retry timing unchanged.
                Task {
                    await self.logRemoteConfigurationFetchFailure(
                        error: error,
                        attempt: attempt,
                        willRetry: willRetry
                    )
                }
                guard willRetry else { throw error }
                try await Task.sleep(for: remoteFetchRetryDelay)
            }
        }

        throw lastError ?? URLError(.unknown)
    }

    private func fetchRawConfigurationDataOnce() async throws -> Data {
        var request = URLRequest(url: remoteURL)
        request.cachePolicy = .reloadIgnoringLocalCacheData
        request.timeoutInterval = 8

        let (data, response) = try await urlSession.data(for: request)

        guard let httpResponse = response as? HTTPURLResponse,
              200...299 ~= httpResponse.statusCode else {
            let statusCode = (response as? HTTPURLResponse)?.statusCode
            throw RemoteConfigurationFetchError.badServerResponse(statusCode: statusCode)
        }

        return data
    }

    private func logRemoteConfigurationFetchFailure(
        error: Error,
        attempt: Int,
        willRetry: Bool
    ) async {
        var attributes = await NetworkDiagnostics.diagnosticAttributes()
        attributes["attempt"] = attempt
        attributes["will_retry"] = willRetry

        let nsError = error as NSError
        attributes["error_domain"] = nsError.domain
        attributes["error_code"] = nsError.code
        attributes["error_description"] = nsError.localizedDescription

        if case let RemoteConfigurationFetchError.badServerResponse(statusCode) = error {
            attributes["http_status_code"] = statusCode.map(String.init) ?? "nil"
        }

        Log.error(
            "Remote configuration fetch failed: \(remoteURL.lastPathComponent)",
            attributes: attributes
        )
    }

    // MARK: - Network

    private func fetchRemote() async throws -> T {
        let data = try await fetchRawConfigurationData()
        return try JSONDecoder().decode(T.self, from: data)
    }

    // MARK: - Cache

    private static func loadFromCache(cacheKey: String) -> T? {
        guard let data = UserDefaults.standard.data(forKey: cacheKey) else { return nil }
        return try? JSONDecoder().decode(T.self, from: data)
    }

    private static func loadFromBundle(bundleFileName: String?) -> T? {
        guard let fileName = bundleFileName,
              let url = Bundle.module.url(forResource: fileName, withExtension: "json"),
              let data = try? Data(contentsOf: url)
        else { return nil }
        return try? JSONDecoder().decode(T.self, from: data)
    }

    private func saveToCache(_ config: T) {
        if let data = try? JSONEncoder().encode(config) {
            UserDefaults.standard.set(data, forKey: cacheKey)
        }
    }
}

// MARK: - Errors

private enum RemoteConfigurationFetchError: Error {
    case badServerResponse(statusCode: Int?)
}

// MARK: - Configuration Loader

public enum ConfigurationLoader {
    @MainActor
    public static func loadAllConfigurations() async {
        async let mobile: () = MobileConfigManager.shared.waitForLoad()
        async let appContent: () = AppContentConfigManager.shared.waitForLoad()
        async let featureFlags: () = FeatureFlagsManager.shared.waitForLoad()

        _ = await (mobile, appContent, featureFlags)
    }

    @MainActor
    public static func refreshAll() async {
        async let mobile: () = MobileConfigManager.shared.refresh()
        async let appContent: () = AppContentConfigManager.shared.refresh()
        async let featureFlags: () = FeatureFlagsManager.shared.refresh()

        _ = await (mobile, appContent, featureFlags)
    }
}
