//
//  MobileKeyModule.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/5/25.
//

import CoreBluetooth
import Foundation
import SwiftUI
import UXL

// MARK: - Module Configuration
/// Showing it works.
/// Showing it works twice.
/// Configuration for the MobileKey module
public struct MobileKeyModuleConfiguration {
    /// Mobile Key service for key operations
    public let mobileKeyService: MobileKeyService

    /// Auth environment for observing auth state
    public let authEnvironment: AuthEnvironment

    /// Plugins to register with the module
    public let plugins: [MobileKeyPlugin]

    // MARK: - Initializers

    /// Initialize with a FetcherAsync - creates UXLMobileKeyService internally
    /// Use this when integrating with the standard UXL GraphQL stack
    @MainActor
    public init(
        fetcher: FetcherAsync,
        authEnvironment: AuthEnvironment,
        plugins: [MobileKeyPlugin] = []
    ) {
        self.mobileKeyService = UXLMobileKeyService(fetcher: fetcher)
        self.authEnvironment = authEnvironment
        self.plugins = plugins
    }

    /// Initialize with a custom MobileKeyService
    /// Use this when you have a custom service implementation or for testing
    @MainActor
    public init(
        mobileKeyService: MobileKeyService,
        authEnvironment: AuthEnvironment,
        plugins: [MobileKeyPlugin] = []
    ) {
        self.mobileKeyService = mobileKeyService
        self.authEnvironment = authEnvironment
        self.plugins = plugins
    }

    // MARK: - Convenience Initializers

    /// Convenience initializer for testing with mock services
    @MainActor
    public static func forTesting(
        mobileKeyService: MobileKeyService? = nil,
        authEnvironment: AuthEnvironment
    ) -> MobileKeyModuleConfiguration {
        // Create mock plugin
        let mockPlugin = MobileKeyPluginMock(vendorId: "Mock")

        if let service = mobileKeyService {
            return MobileKeyModuleConfiguration(
                mobileKeyService: service,
                authEnvironment: authEnvironment,
                plugins: [mockPlugin]
            )
        } else {
            let fetcher = MockFetcher(mockRegistry: .init())
            return MobileKeyModuleConfiguration(
                fetcher: fetcher,
                authEnvironment: authEnvironment,
                plugins: [mockPlugin]
            )
        }
    }
}

// MARK: - Mobile Key Module

/// Main module class for MarriottMobileKey
public class MobileKeyModule {
    public let configuration: MobileKeyModuleConfiguration
    let environment: MobileKeyEnvironment

    @MainActor
    public init(configuration: MobileKeyModuleConfiguration) {
        self.configuration = configuration

        // Initialize environment with mobile key service from configuration
        self.environment = MobileKeyEnvironment(mobileKeyService: configuration.mobileKeyService)

        // Register all provided plugins using their vendorId
        // Validation for duplicate vendorIds happens here
        Task { @MainActor in
            var registeredVendorIds = Set<String>()

            for plugin in configuration.plugins {
                let vendorId = await plugin.vendorId

                // Check for duplicate vendorId
                guard !registeredVendorIds.contains(vendorId) else {
                    assertionFailure("Duplicate vendorId '\(vendorId)' found in plugin registration. Each plugin must have a unique vendorId.")
                    continue
                }

                registeredVendorIds.insert(vendorId)
                environment.registerPlugin(plugin, for: vendorId)
            }
        }

        // Auto-register with AuthEnvironment (following Trips/Loyalty pattern)
        Task {
            await configuration.authEnvironment.register(module: environment)
        }
    }

    // MARK: - Plugin Management

    /// Register a new plugin at runtime using its vendorId
    @MainActor
    public func registerPlugin(_ plugin: MobileKeyPlugin) {
        Task { @MainActor in
            let vendorId = await plugin.vendorId
            environment.registerPlugin(plugin, for: vendorId)
        }
    }

    
    @MainActor
    @ViewBuilder
    public func makeMobileKeyScreen(for propertyCode: String, confirmationNumber: String) -> some View {
        MobileKeyScreen(confirmationNumber: confirmationNumber, propertyCode: propertyCode)
            .environment(environment)
    }
    
    // MARK: - Public API

    /// Get a view model for a specific vendor
    @MainActor
    public func viewModel(for vendorId: String) -> MobileKeyVendorViewModel? {
        return environment.viewModel(for: vendorId)
    }

    /// Get a plugin for a specific vendor
    @MainActor
    public func plugin(for vendorId: String) -> MobileKeyPlugin? {
        return environment.plugin(for: vendorId)
    }

    /// Get vendor status across all registered plugins
    @MainActor
    public func vendorStatuses() async -> [(vendor: String, initialized: Bool, registered: Bool)] {
        return await environment.vendorStatuses()
    }

    /// Find keys matching a confirmation number across all plugins
    @MainActor
    public func findKeys(confirmationNumber: String, propertyCode: String? = nil) async -> [MobileKey] {
        return await environment.findKeys(confirmationNumber: confirmationNumber, propertyCode: propertyCode)
    }

    /// Confirm device registration with the backend for a specific trip
    /// Performs the full registration flow including SDK registration if needed
    @MainActor
    public func confirmDeviceRegistration(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        vendorId: String
    ) async throws -> Bool {
        return try await environment.confirmDeviceRegistration(
            confirmationNumber: confirmationNumber,
            propertyCode: propertyCode,
            arrivalDate: arrivalDate,
            vendorId: vendorId
        )
    }

    /// Create a digital key for a specific trip
    @MainActor
    public func createDigitalKey(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        vendorId: String
    ) async throws {
        try await environment.createDigitalKey(
            confirmationNumber: confirmationNumber,
            propertyCode: propertyCode,
            arrivalDate: arrivalDate,
            vendorId: vendorId
        )
    }

    /// Get all registered vendor IDs
    @MainActor
    public var registeredVendors: [String] {
        return environment.registeredVendors
    }

    // MARK: - System State

    /// Whether Bluetooth is enabled on the device
    @MainActor
    public var isBluetoothEnabled: Bool {
        return environment.isBluetoothEnabled
    }

    /// Bluetooth authorization state
    @MainActor
    public var bluetoothAuthorizationState: CBManagerAuthorization {
        return environment.bluetoothAuthorizationState
    }

    /// Whether the device has a passcode set
    @MainActor
    public var isPasscodeEnabled: Bool {
        return environment.isPasscodeEnabled
    }

    /// Whether two-factor authentication is enabled
    @MainActor
    public var isTwoFactorAuthEnabled: Bool {
        return environment.isTwoFactorAuthEnabled
    }

    /// The system requirement that should be shown to the user (if any)
    /// This is computed based on current system state and automatically updates
    @MainActor
    public var systemRequirementToShow: SystemRequirement? {
        return environment.systemRequirementToShow
    }

    /// Determines which system requirement needs to be addressed
    /// Returns the first unmet requirement in priority order
    @MainActor
    public func firstUnmetRequirement() -> SystemRequirement? {
        return environment.firstUnmetRequirement()
    }

    /// Check if all required system requirements are met (2FA is optional)
    @MainActor
    public var allRequiredSystemRequirementsMet: Bool {
        return environment.allRequiredSystemRequirementsMet
    }
    
    /// Returns the module's main content view with environment injected
    @MainActor
    @ViewBuilder
    public func mainView() -> some View {
        ContentView()
            .environment(environment)
    }
}

// MARK: - View Integration

public extension MobileKeyModule {
    /// Returns a view with the environment injected
    @MainActor
    @ViewBuilder
    func withEnvironment<Content: View>(_ content: Content) -> some View {
        content
            .environment(environment)
    }
}









