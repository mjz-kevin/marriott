//
//  MobileKeyDelegate.swift
//  CommonData
//
//  Created by Claude on 12/19/25.
//

import Foundation
import SwiftUI

/// Protocol for managing mobile key functionality across modules
/// Allows modules to request mobile key UI and operations without direct dependencies on the mobile key module
@MainActor
public protocol MobileKeyDelegate: AnyObject {

    // MARK: - UI Presentation Requests

    /// Request UI for mobile key opt-in during check-in
    /// - Parameters:
    ///   - availability: Current mobile key availability for the reservation
    ///   - completion: Called when user changes opt-in preference
    /// - Returns: A view that displays the opt-in UI
    @MainActor
    func mobileKeyOptInView(
        availability: MobileKeyAvailabilityData,
        vendorId: String?,
        onOptInChange: @escaping (Bool) -> Void
    ) -> AnyView

    /// Request UI for viewing and unlocking with mobile key (in-stay)
    /// - Parameters:
    ///   - propertyCode: Property code for the hotel
    ///   - confirmationNumber: Reservation confirmation number
    /// - Returns: A view that displays the mobile key screen
    @MainActor
    func mobileKeyScreen(
        for propertyCode: String,
        confirmationNumber: String
    ) -> AnyView

    // MARK: - Status Queries

    /// Check if all system requirements are met (Bluetooth, passcode, 2FA)
    /// - Returns: True if device meets all required system requirements
    @MainActor
    func areSystemRequirementsMet() -> Bool

    /// Get the current status of system requirements
    /// - Returns: Dictionary of requirement names to their status
    @MainActor
    func systemRequirementsStatus() -> [String: Bool]

    // MARK: - Optional Operations

    /// Refresh device system state (Bluetooth, passcode checks)
    /// Call this when returning from system settings or after user interaction
    @MainActor
    func refreshSystemState()
    
    @MainActor
    func confirmDeviceRegistration(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        vendorId: String
    ) async throws -> Bool
}

// MARK: - Mobile Key Availability Data

/// Data model representing mobile key availability for a reservation
/// This model is defined in CommonData so all modules can use it without depending on the mobile key module
public struct MobileKeyAvailabilityData: Sendable, Equatable {
    /// Whether Mobile Key is available at this property
    public let isAvailableAtProperty: Bool

    /// Whether the user is flagged and requires front desk intervention
    public let isFlagged: Bool

    /// Custom message for flagged users
    public let flaggedMessage: String?

    /// Whether the user has already requested a Mobile Key
    public let hasRequested: Bool

    /// User's current opt-in preference
    public let isOptedIn: Bool
    
    public init(
        isAvailableAtProperty: Bool,
        isFlagged: Bool = false,
        flaggedMessage: String? = nil,
        hasRequested: Bool = false,
        isOptedIn: Bool = false
    ) {
        self.isAvailableAtProperty = isAvailableAtProperty
        self.isFlagged = isFlagged
        self.flaggedMessage = flaggedMessage
        self.hasRequested = hasRequested
        self.isOptedIn = isOptedIn
    }
}

// MARK: - Default Implementations

public extension MobileKeyDelegate {

    /// Default implementation for system requirements check (returns false)
    @MainActor
    func areSystemRequirementsMet() -> Bool {
        return false
    }

    /// Default implementation for system requirements status (returns empty)
    @MainActor
    func systemRequirementsStatus() -> [String: Bool] {
        return [:]
    }

    /// Default implementation for refresh (does nothing)
    @MainActor
    func refreshSystemState() {
        // Optional - default does nothing
    }
}
