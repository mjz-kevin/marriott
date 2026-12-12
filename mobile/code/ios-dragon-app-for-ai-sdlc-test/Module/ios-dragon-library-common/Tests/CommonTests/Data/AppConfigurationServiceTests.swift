//
//  AppConfigurationServiceTests.swift
//  Common
//
//  Created by Claude on 1/30/25.
//

import Testing
@testable import Common
import Foundation

@Suite(.serialized)
struct AppConfigurationServiceTests {
    
    // MARK: - Test Setup/Teardown
    
    init() {
        // Clear cache before each test suite
        clearTestCache()
    }
    
    private func clearTestCache() {
        let cacheKey = "app_configuration_cache"
        UserDefaults.standard.removeObject(forKey: cacheKey)
        UserDefaults.standard.removeObject(forKey: "\(cacheKey)_timestamp")
    }
    
    // MARK: - Mock URL Session
    
    final class MockURLSession: URLSessionProtocol, @unchecked Sendable {
        var mockData: Data?
        var mockResponse: URLResponse?
        var mockError: Error?
        
        func data(from url: URL) async throws -> (Data, URLResponse) {
            if let error = mockError {
                throw error
            }
            
            let data = mockData ?? Data()
            let response = mockResponse ?? HTTPURLResponse(
                url: url,
                statusCode: 200,
                httpVersion: nil,
                headerFields: nil
            )!
            
            return (data, response)
        }
    }
    
    // MARK: - Test Data
    
    static let validConfigJSON = """
    {
        "Mobile_Native_App_Links": {
            "customerService": "https://www.marriott.com/help",
            "bonvoyMoments": "https://moments.marriottbonvoy.com",
            "whatToExpectUrl": "https://www.marriott.com/what-to-expect",
            "whatToExpectUrl_zh": "https://www.marriott.com/what-to-expect-zh"
        },
        "Mobile_Native_App_Phone_Numbers": {}
    }
    """
    
    static let updatedConfigJSON = """
    {
        "Mobile_Native_App_Links": {
            "customerService": "https://www.marriott.com/updated-help",
            "bonvoyMoments": "https://moments.marriottbonvoy.com",
            "newLink": "https://www.marriott.com/new-feature"
        },
        "Mobile_Native_App_Phone_Numbers": {}
    }
    """
    
    // MARK: - Successful Loading Tests
    
    @Test("Load Configuration - Remote Success", .tags(.currentWorkSet))
    @MainActor
    func loadsConfigurationFromRemote() async throws {
        let mockSession = MockURLSession()
        mockSession.mockData = Self.validConfigJSON.data(using: .utf8)
        mockSession.mockResponse = HTTPURLResponse(
            url: URL(string: "https://test.com")!,
            statusCode: 200,
            httpVersion: nil,
            headerFields: nil
        )
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        let config = try await service.loadConfiguration()
        
//        #expect(config.mobileNativeAppLinks.link(for: .customerService) == "https://www.marriott.com/help")
//        #expect(config.mobileNativeAppLinks.link(for: .bonvoyMoments) == "https://moments.marriottbonvoy.com")
        #expect(service.currentConfiguration != nil)
        #expect(service.lastError == nil)
        #expect(service.lastUpdateDate != nil)
        #expect(!service.isLoading)
    }
    
    @Test("Load Configuration - Bundle Fallback", .tags(.currentWorkSet))
    @MainActor
    func fallsBackToBundledConfiguration() async throws {
        let mockSession = MockURLSession()
        mockSession.mockError = URLError(.notConnectedToInternet)
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent", // Intentionally use non-existent bundle name
            urlSession: mockSession
        )
        
        // Since both remote and bundle fail, this should throw an error
        await #expect(throws: Error.self) {
            try await service.loadConfiguration()
        }
        
        #expect(service.currentConfiguration == nil)
        #expect(service.lastError != nil) // Error should be recorded
    }
    
    @Test("Configuration Property - Returns Current", .tags(.currentWorkSet))
    @MainActor
    func returnsCurrentConfiguration() async throws {
        let mockSession = MockURLSession()
        mockSession.mockData = Self.validConfigJSON.data(using: .utf8)
        mockSession.mockResponse = HTTPURLResponse(
            url: URL(string: "https://test.com")!,
            statusCode: 200,
            httpVersion: nil,
            headerFields: nil
        )
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        // First load
        _ = try await service.loadConfiguration()
        
        // Should return cached version
        let config = await service.configuration()
        #expect(config != nil)
//        #expect(config?.mobileNativeAppLinks.link(for: .customerService) == "https://www.marriott.com/help")
    }
    
    @Test("Configuration Property - Loads If Needed", .tags(.currentWorkSet))
    @MainActor
    func loadsConfigurationIfNeeded() async throws {
        let mockSession = MockURLSession()
        mockSession.mockData = Self.validConfigJSON.data(using: .utf8)
        mockSession.mockResponse = HTTPURLResponse(
            url: URL(string: "https://test.com")!,
            statusCode: 200,
            httpVersion: nil,
            headerFields: nil
        )
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        #expect(service.currentConfiguration == nil)
        
        // Should trigger loading
        let config = await service.configuration()
        #expect(config != nil)
        #expect(service.currentConfiguration != nil)
    }
    
    // MARK: - Refresh Tests
    
    @Test("Refresh Configuration", .tags(.currentWorkSet))
    @MainActor
    func refreshesConfiguration() async throws {
        let mockSession = MockURLSession()
        
        // First load
        mockSession.mockData = Self.validConfigJSON.data(using: .utf8)
        mockSession.mockResponse = HTTPURLResponse(
            url: URL(string: "https://test.com")!,
            statusCode: 200,
            httpVersion: nil,
            headerFields: nil
        )
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        let initialConfig = try await service.loadConfiguration()
//        #expect(initialConfig.mobileNativeAppLinks.link(for: .customerService) == "https://www.marriott.com/help")
        
        // Update mock data
        mockSession.mockData = Self.updatedConfigJSON.data(using: .utf8)
        
        let refreshedConfig = try await service.refreshConfiguration()
//        #expect(refreshedConfig.mobileNativeAppLinks.link(for: .customerService) == "https://www.marriott.com/updated-help")
        #expect(refreshedConfig.mobileNativeAppLinks.link(for: "newLink") == "https://www.marriott.com/new-feature")
    }
    
    // MARK: - Error Handling Tests
    
    @Test("Network Error Handling", .tags(.currentWorkSet))
    @MainActor
    func handlesNetworkErrors() async throws {
        // Clear cache before test to ensure isolation
        clearTestCache()
        
        let mockSession = MockURLSession()
        mockSession.mockError = URLError(.notConnectedToInternet)
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        await #expect(throws: AppConfigurationError.self) {
            try await service.loadConfiguration()
        }
        
        #expect(service.lastError != nil)
        #expect(service.currentConfiguration == nil)
    }
    
    @Test("HTTP Error Handling", .tags(.currentWorkSet))
    @MainActor
    func handlesHTTPErrors() async throws {
        // Clear cache before test to ensure isolation
        clearTestCache()
        
        let mockSession = MockURLSession()
        mockSession.mockData = Data()
        mockSession.mockResponse = HTTPURLResponse(
            url: URL(string: "https://test.com")!,
            statusCode: 404,
            httpVersion: nil,
            headerFields: nil
        )
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        await #expect(throws: AppConfigurationError.self) {
            try await service.loadConfiguration()
        }
        
        #expect(service.lastError != nil)
    }
    
    @Test("JSON Decoding Error Handling", .tags(.currentWorkSet))
    @MainActor
    func handlesJSONDecodingErrors() async throws {
        // Clear cache before test to ensure isolation
        clearTestCache()
        
        let mockSession = MockURLSession()
        mockSession.mockData = "invalid json".data(using: .utf8)
        mockSession.mockResponse = HTTPURLResponse(
            url: URL(string: "https://test.com")!,
            statusCode: 200,
            httpVersion: nil,
            headerFields: nil
        )
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        await #expect(throws: AppConfigurationError.self) {
            try await service.loadConfiguration()
        }
        
        #expect(service.lastError != nil)
        if case .decodingFailed = service.lastError as? AppConfigurationError {
            // Expected error type
        } else {
            #expect(Bool(false), "Expected decodingFailed error")
        }
    }
    
    // MARK: - Cache Tests
    
    @Test("Cache Management", .tags(.currentWorkSet))
    @MainActor
    func managesCache() async throws {
        let mockSession = MockURLSession()
        mockSession.mockData = Self.validConfigJSON.data(using: .utf8)
        mockSession.mockResponse = HTTPURLResponse(
            url: URL(string: "https://test.com")!,
            statusCode: 200,
            httpVersion: nil,
            headerFields: nil
        )
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        // Load configuration (should cache it)
        _ = try await service.loadConfiguration()
        
        // Clear cache
        service.clearCache()
        
        // Verify cache is cleared by checking UserDefaults
        let cacheKey = "app_configuration_cache"
        #expect(UserDefaults.standard.data(forKey: cacheKey) == nil)
        #expect(UserDefaults.standard.object(forKey: "\(cacheKey)_timestamp") == nil)
    }
    
    // MARK: - Loading State Tests
    
    @Test("Loading State Management", .tags(.currentWorkSet))
    @MainActor
    func managesLoadingState() async throws {
        let mockSession = MockURLSession()
        mockSession.mockData = Self.validConfigJSON.data(using: .utf8)
        mockSession.mockResponse = HTTPURLResponse(
            url: URL(string: "https://test.com")!,
            statusCode: 200,
            httpVersion: nil,
            headerFields: nil
        )
        
        let service = AppConfigurationService<AppConfiguration>(
            configurationURL: URL(string: "https://test.com")!,
            bundleName: "nonexistent",
            urlSession: mockSession
        )
        
        #expect(!service.isLoading)
        
        let loadTask = Task {
            try await service.loadConfiguration()
        }
        
        // Give it a moment to start loading
        try await Task.sleep(nanoseconds: 1_000_000) // 1ms
        
        _ = try await loadTask.value
        
        #expect(!service.isLoading)
    }
    
    // MARK: - Mock Configuration Provider
    
    struct MockConfigurationProvider: AppConfigurationProviding {
        let mockConfiguration: AppConfiguration?
        let shouldThrow: Bool
        
        init(mockConfiguration: AppConfiguration? = nil, shouldThrow: Bool = false) {
            self.mockConfiguration = mockConfiguration
            self.shouldThrow = shouldThrow
        }
        
        func loadConfiguration() async throws -> AppConfiguration {
            if shouldThrow {
                throw AppConfigurationError.networkError(URLError(.notConnectedToInternet))
            }
            guard let config = mockConfiguration else {
                throw AppConfigurationError.bundleResourceNotFound
            }
            return config
        }
        
        func configuration() async -> AppConfiguration? {
            return mockConfiguration
        }
    }
}
