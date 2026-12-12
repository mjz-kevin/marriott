//
//  DeviceRequirementValidationTests.swift
//  MarriottMobileKeyTests
//
//  Created by Bain Kennedy on 2025-01-02.
//
//  Option 2: Device state reporter tests for real device validation
//
//  These tests validate the actual device state and are designed to be run
//  on physical devices or simulators to verify system requirements are met.
//
//  Use Cases:
//  - CI/CD pipeline device validation
//  - Pre-deployment device checks
//  - QA device setup verification
//

import Testing
import Foundation
import CoreBluetooth
@testable import MarriottMobileKey

@Suite("Device Requirement Validation", .tags(.device))
struct DeviceRequirementValidationTests {

    // MARK: - Device State Reporter

    @Test("Report current device system requirements status")
    @MainActor
    func reportDeviceRequirements() async throws {
        let environment = try await createRealEnvironment()

        // Wait for Bluetooth state to initialize
        try await Task.sleep(for: .seconds(1))

        // Report current device state
        print("═══════════════════════════════════════════════")
        print("       DEVICE REQUIREMENT STATUS REPORT        ")
        print("═══════════════════════════════════════════════")
        print("")
        print("Bluetooth Authorization: \(describeBluetoothAuth(environment.bluetoothAuthorizationState))")
        print("Bluetooth Enabled:       \(environment.isBluetoothEnabled ? "✅ YES" : "❌ NO")")
        print("Passcode Enabled:        \(environment.isPasscodeEnabled ? "✅ YES" : "❌ NO")")
        print("Two-Factor Auth:         \(environment.isTwoFactorAuthEnabled ? "✅ YES" : "⚠️ NO (recommended)")")
        print("")

        if let unmet = environment.firstUnmetRequirement() {
            print("First Unmet Requirement: ⚠️ \(unmet.id)")
            print("")
            print("═══════════════════════════════════════════════")
            Issue.record("Device has unmet requirement: \(unmet.id)")
        } else {
            print("All Requirements Met:    ✅ YES")
            print("")
            print("═══════════════════════════════════════════════")
        }
    }

    // MARK: - Individual Requirement Validation

    @Test("Validate Bluetooth permission is granted")
    @MainActor
    func validateBluetoothPermission() async throws {
        let environment = try await createRealEnvironment()

        // Wait for Bluetooth state
        try await Task.sleep(for: .seconds(1))

        #expect(
            environment.bluetoothAuthorizationState == .allowedAlways,
            """
            Bluetooth permission must be granted for Mobile Key.
            Current state: \(describeBluetoothAuth(environment.bluetoothAuthorizationState))

            To fix:
            1. Go to Settings > Privacy & Security > Bluetooth
            2. Enable Bluetooth access for this app
            """
        )
    }

    @Test("Validate Bluetooth is enabled")
    @MainActor
    func validateBluetoothEnabled() async throws {
        let environment = try await createRealEnvironment()

        // Wait for Bluetooth state
        try await Task.sleep(for: .seconds(1))

        #expect(
            environment.isBluetoothEnabled,
            """
            Bluetooth must be enabled on the device for Mobile Key.

            To fix:
            1. Open Control Center
            2. Tap the Bluetooth icon to enable
            - OR -
            1. Go to Settings > Bluetooth
            2. Toggle Bluetooth ON
            """
        )
    }

    @Test("Validate device passcode is set")
    @MainActor
    func validatePasscodeEnabled() async throws {
        let environment = try await createRealEnvironment()

        #expect(
            environment.isPasscodeEnabled,
            """
            Device passcode must be set for Mobile Key security.

            To fix:
            1. Go to Settings > Face ID & Passcode (or Touch ID & Passcode)
            2. Tap "Turn Passcode On"
            3. Follow the prompts to set a passcode
            """
        )
    }

    @Test("Validate two-factor authentication (informational)")
    @MainActor
    func validateTwoFactorAuth() async throws {
        let environment = try await createRealEnvironment()

        if !environment.isTwoFactorAuthEnabled {
            // This is informational - 2FA is recommended but not required
            print("⚠️ Two-Factor Authentication is recommended but not enabled")
            print("   Consider enabling 2FA for enhanced account security")
        } else {
            print("✅ Two-Factor Authentication is enabled")
        }

        // Don't fail - 2FA is optional
        #expect(Bool(true), "2FA check completed (informational only)")
    }

    // MARK: - Composite Validation

    @Test("Validate all critical requirements are met")
    @MainActor
    func validateAllCriticalRequirements() async throws {
        let environment = try await createRealEnvironment()

        // Wait for Bluetooth state
        try await Task.sleep(for: .seconds(1))

        // Check all critical requirements
        var failures: [String] = []

        if environment.bluetoothAuthorizationState != .allowedAlways {
            failures.append("Bluetooth permission not granted")
        }

        if !environment.isBluetoothEnabled {
            failures.append("Bluetooth not enabled")
        }

        if !environment.isPasscodeEnabled {
            failures.append("Device passcode not set")
        }

        if failures.isEmpty {
            print("✅ All critical system requirements are met")
            print("   Device is ready for Mobile Key functionality")
        } else {
            let failureList = failures.map { "  - \($0)" }.joined(separator: "\n")
            Issue.record("""
                Device does not meet all critical requirements:
                \(failureList)

                Mobile Key functionality may not work correctly.
                """)
        }

        #expect(environment.allRequiredSystemRequirementsMet,
                "All critical requirements must be met for Mobile Key")
    }

    // MARK: - Requirement Transition Tests

    @Test("Environment correctly updates when refreshed")
    @MainActor
    func validateRefreshUpdatesState() async throws {
        let environment = try await createRealEnvironment()

        // Initial state
        let initialPasscode = environment.isPasscodeEnabled

        // Refresh and verify state is consistent
        environment.refreshSystemState()

        // Allow time for refresh
        try await Task.sleep(for: .milliseconds(100))

        #expect(environment.isPasscodeEnabled == initialPasscode,
                "Passcode state should be consistent after refresh")
    }

    // MARK: - Helpers

    @MainActor
    private func createRealEnvironment() async throws -> MobileKeyEnvironment {
        // Create environment with real system checks (NOT test mode)
        // Uses MockMobileKeyService since we don't need real network for system checks
        let mockService = MockMobileKeyService.successful
        return MobileKeyEnvironment(mobileKeyService: mockService, isTestMode: false)
    }

    private func describeBluetoothAuth(_ auth: CBManagerAuthorization) -> String {
        switch auth {
        case .notDetermined:
            return "❓ Not Determined"
        case .restricted:
            return "🚫 Restricted"
        case .denied:
            return "❌ Denied"
        case .allowedAlways:
            return "✅ Allowed Always"
        @unknown default:
            return "❓ Unknown (\(auth.rawValue))"
        }
    }
}

// MARK: - Test Tags

extension Tag {
    /// Tests that require a real device (not simulator)
    @Tag static var device: Self
}
