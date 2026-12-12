//
//  MobileKeyModule+MobileKeyDelegate.swift
//  MarriottMobileKey
//
//  Created by Claude on 12/24/25.
//

import Foundation
import SwiftUI
import CommonData

// MARK: - MobileKeyDelegate Conformance

extension MobileKeyModule: MobileKeyDelegate {

    // MARK: - UI Presentation Requests

    @MainActor
    public func mobileKeyOptInView(
        availability: MobileKeyAvailabilityData,
        vendorId: String?,
        onOptInChange: @escaping (Bool) -> Void
    ) -> AnyView {
        // Convert CommonData protocol type to mobile key module type
        let moduleAvailability = MobileKeyAvailability(
            isAvailableAtProperty: availability.isAvailableAtProperty,
            isFlagged: availability.isFlagged,
            flaggedMessage: availability.flaggedMessage,
            hasRequested: availability.hasRequested,
            isOptedIn: availability.isOptedIn
        )
        
        guard let vId = vendorId?.lowercased(), let vendorPlugin = plugin(for: vId) else { return AnyView(EmptyView()) }

        // Return the actual opt-in view with environment injected
        // Use a wrapper view to convert the value to a binding
        return AnyView(
            MobileKeyOptInViewWrapper(
                availability: moduleAvailability,
                onOptInChange: onOptInChange,
                environment: environment
            )
        )
    }

    @MainActor
    public func mobileKeyScreen(
        for propertyCode: String,
        confirmationNumber: String
    ) -> AnyView {
        // Call MobileKeyScreen directly (internal method renamed to avoid collision)
        AnyView(
            MobileKeyScreen(confirmationNumber: confirmationNumber, propertyCode: propertyCode)
                .environment(environment)
        )
    }

    // MARK: - Status Queries

    @MainActor
    public func areSystemRequirementsMet() -> Bool {
        return allRequiredSystemRequirementsMet
    }

    @MainActor
    public func systemRequirementsStatus() -> [String: Bool] {
        return [
            "Bluetooth": isBluetoothEnabled,
            "Passcode": isPasscodeEnabled,
            "TwoFactorAuth": isTwoFactorAuthEnabled
        ]
    }

    @MainActor
    public func refreshSystemState() {
        environment.refreshSystemState()
    }
}

// MARK: - Helper Views

/// Wrapper view to convert MobileKeyAvailability value to a Binding
private struct MobileKeyOptInViewWrapper: View {
    @State private var availability: MobileKeyAvailability
    let onOptInChange: (Bool) -> Void
    let environment: MobileKeyEnvironment

    init(availability: MobileKeyAvailability, onOptInChange: @escaping (Bool) -> Void, environment: MobileKeyEnvironment) {
        self._availability = State(initialValue: availability)
        self.onOptInChange = onOptInChange
        self.environment = environment
    }

    var body: some View {
        MobileKeyOptInView(
            availability: $availability,
            onOptInChange: onOptInChange
        )        
        .environment(environment)
    }
}
