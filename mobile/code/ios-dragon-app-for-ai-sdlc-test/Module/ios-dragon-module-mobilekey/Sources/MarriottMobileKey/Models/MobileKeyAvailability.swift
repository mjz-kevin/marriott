import Foundation

/// Model representing Mobile Key availability for a property/reservation
public struct MobileKeyAvailability: Sendable, Equatable {
    /// Whether Mobile Key is available at this property
    public let isAvailableAtProperty: Bool

    /// Whether the user is flagged and requires front desk intervention
    public let isFlagged: Bool

    /// Custom message for flagged users
    public let flaggedMessage: String?

    /// Whether the user has already requested a Mobile Key
    public let hasRequested: Bool

    /// User's current opt-in preference (if available state)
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

// MARK: - State Determination

extension MobileKeyAvailability {
    /// Determines the appropriate opt-in state based on availability and system requirements
    public func determineOptInState(systemRequirementsMet: Bool) -> MobileKeyOptInState {
        // Check if unavailable at property
        guard isAvailableAtProperty else {
            return .unavailable
        }

        // Check if user is flagged
        if isFlagged {
            let message = flaggedMessage ?? "When you arrive, please stop by the front desk to enable Mobile Key."
            return .flagged(message: message)
        }

        // Check if already requested
        if hasRequested {
            return .requested
        }

        // Check if system requirements are met
        guard systemRequirementsMet else {
            return .setupIncomplete
        }

        // All checks passed - show available state with current opt-in preference
        return .available(isOptedIn: isOptedIn)
    }
}

// MARK: - Mock Data

extension MobileKeyAvailability {
    /// Mock availability for previews - available at property, not flagged, not requested
    public static var mockAvailable: MobileKeyAvailability {
        MobileKeyAvailability(
            isAvailableAtProperty: true,
            isFlagged: false,
            hasRequested: false,
            isOptedIn: false
        )
    }

    /// Mock availability for previews - unavailable at property
    public static var mockUnavailable: MobileKeyAvailability {
        MobileKeyAvailability(
            isAvailableAtProperty: false,
            isFlagged: false,
            hasRequested: false,
            isOptedIn: false
        )
    }

    /// Mock availability for previews - user is flagged
    public static var mockFlagged: MobileKeyAvailability {
        MobileKeyAvailability(
            isAvailableAtProperty: true,
            isFlagged: true,
            flaggedMessage: "When you arrive, please stop by the front desk to enable Mobile Key.",
            hasRequested: false,
            isOptedIn: false
        )
    }

    /// Mock availability for previews - already requested
    public static var mockRequested: MobileKeyAvailability {
        MobileKeyAvailability(
            isAvailableAtProperty: true,
            isFlagged: false,
            hasRequested: true,
            isOptedIn: true
        )
    }
}
