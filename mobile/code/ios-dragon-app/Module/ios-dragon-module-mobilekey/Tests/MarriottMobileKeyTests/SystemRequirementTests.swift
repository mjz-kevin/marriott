//
//  SystemRequirementTests.swift
//  MarriottMobileKeyTests
//
//  Created by Bain Kennedy on 2025-01-02.
//
//  Option 1: Unit tests with mocked state for SystemRequirement logic
//

import Testing
import Foundation
import CoreBluetooth
@testable import MarriottMobileKey

// MARK: - System Requirement Unit Tests

@Suite("System Requirements - Unit Tests")
struct SystemRequirementTests {

    // MARK: - Priority Order Tests

    @Test("Bluetooth permission is first priority when denied")
    @MainActor
    func bluetoothPermissionIsFirstPriority() async throws {
        // When bluetooth permission is denied, it should be the first unmet requirement
        // even if other requirements are also unmet
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: false,
            bluetoothAuthorized: false,
            hasPasscode: false,
            has2FA: false
        )

        let requirement = environment.firstUnmetRequirement()
        #expect(requirement == .bluetoothPermission, "Bluetooth permission should be first priority")
    }

    @Test("Bluetooth enabled is second priority after permission granted")
    @MainActor
    func bluetoothEnabledIsSecondPriority() async throws {
        // Permission granted but Bluetooth disabled
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: false,
            bluetoothAuthorized: true,
            hasPasscode: false,
            has2FA: false
        )

        let requirement = environment.firstUnmetRequirement()
        #expect(requirement == .bluetoothDisabled, "Bluetooth enabled should be second priority")
    }

    @Test("Passcode is third priority")
    @MainActor
    func passcodeIsThirdPriority() async throws {
        // Bluetooth OK but passcode not set
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: false,
            has2FA: false
        )

        let requirement = environment.firstUnmetRequirement()
        #expect(requirement == .passcodeRequired, "Passcode should be third priority")
    }

    @Test("Two-factor auth is fourth priority (recommended, not required)")
    @MainActor
    func twoFactorAuthIsFourthPriority() async throws {
        // All critical requirements met, only 2FA missing
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true,
            has2FA: false
        )

        let requirement = environment.firstUnmetRequirement()
        #expect(requirement == .twoFactorAuthRecommended, "2FA should be fourth priority")
    }

    // MARK: - All Requirements Met Tests

    @Test("Returns nil when all requirements met")
    @MainActor
    func allRequirementsMetReturnsNil() async throws {
        // All requirements met
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true,
            has2FA: true
        )

        let requirement = environment.firstUnmetRequirement()
        #expect(requirement == nil, "Should return nil when all requirements met")
    }

    @Test("allRequiredSystemRequirementsMet is true when critical requirements met")
    @MainActor
    func allRequiredMetWhenCriticalMet() async throws {
        // Critical requirements met, 2FA optional
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true,
            has2FA: false
        )

        #expect(environment.allRequiredSystemRequirementsMet == true,
                "Should be true when only 2FA is missing (it's optional)")
    }

    @Test("allRequiredSystemRequirementsMet is false when critical requirement missing")
    @MainActor
    func allRequiredNotMetWhenCriticalMissing() async throws {
        // Missing passcode (critical requirement)
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: false,
            has2FA: true
        )

        #expect(environment.allRequiredSystemRequirementsMet == false,
                "Should be false when passcode is missing")
    }

    // MARK: - Bluetooth Authorization States

    @Test("Bluetooth authorization notDetermined requires permission")
    @MainActor
    func bluetoothNotDeterminedRequiresPermission() async throws {
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: false,
            hasPasscode: true,
            has2FA: true
        )
        // Override to notDetermined specifically
        environment.bluetoothAuthorizationState = .notDetermined

        let requirement = environment.firstUnmetRequirement()
        #expect(requirement == .bluetoothPermission,
                "notDetermined state should require bluetooth permission")
    }

    @Test("Bluetooth authorization restricted requires permission")
    @MainActor
    func bluetoothRestrictedRequiresPermission() async throws {
        let environment = MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true,
            has2FA: true
        )
        // Override to restricted
        environment.bluetoothAuthorizationState = .restricted

        let requirement = environment.firstUnmetRequirement()
        #expect(requirement == .bluetoothPermission,
                "restricted state should require bluetooth permission")
    }

    // MARK: - SystemRequirement Identifiable Conformance

    @Test("SystemRequirement has unique identifiers")
    func systemRequirementUniqueIds() {
        let ids = [
            SystemRequirement.bluetoothPermission.id,
            SystemRequirement.bluetoothDisabled.id,
            SystemRequirement.passcodeRequired.id,
            SystemRequirement.twoFactorAuthRecommended.id
        ]

        let uniqueIds = Set(ids)
        #expect(uniqueIds.count == 4, "All SystemRequirement cases should have unique IDs")
    }
}
