import CommonUI
import SwiftUI

/// Convenience wrapper for MobileKeyOptInCard that integrates with MobileKeyEnvironment
/// Automatically determines the appropriate state based on environment and availability
///
/// This view is designed for integration with external modules (e.g., Trips CheckIn).
/// The parent module should create and manage the MobileKeyAvailability model.
public struct MobileKeyOptInView: View {
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    /// Availability model - managed by parent view
    @Binding var availability: MobileKeyAvailability

    /// Callback when user toggles opt-in preference
    let onOptInChange: (Bool) -> Void

    @State private var showSetupSheet = false
    @State private var showHowItWorksSheet = false

    public init(
        availability: Binding<MobileKeyAvailability>,
        onOptInChange: @escaping (Bool) -> Void
    ) {
        self._availability = availability
        self.onOptInChange = onOptInChange
    }

    public var body: some View {
        MobileKeyOptInCard(
            state: currentState,
            onOptInChange: handleOptInChange,
            onSetupTapped: {
                showSetupSheet = true
            },
            onHowItWorksTapped: {
                showHowItWorksSheet = true
            }
        )
        .sheet(isPresented: $showSetupSheet) {
            MobileKeySetupView()
                .onDisappear {
                    // Trigger parent to refresh availability after setup sheet closes
                    // This allows parent to check if requirements are now met
                }
        }
        .sheet(isPresented: $showHowItWorksSheet) {
            HowMobileKeyWorksSheet()
        }
    }

    /// Compute the current state based on environment and availability
    private var currentState: MobileKeyOptInState {
        let systemRequirementsMet = mobileKeyEnvironment.allRequiredSystemRequirementsMet
        return availability.determineOptInState(systemRequirementsMet: systemRequirementsMet)
    }

    /// Handle opt-in change - update local availability and notify parent
    private func handleOptInChange(_ isOptedIn: Bool) {
        // Update availability model with new opt-in state
        availability = MobileKeyAvailability(
            isAvailableAtProperty: availability.isAvailableAtProperty,
            isFlagged: availability.isFlagged,
            flaggedMessage: availability.flaggedMessage,
            hasRequested: availability.hasRequested,
            isOptedIn: isOptedIn
        )

        // Notify parent
        onOptInChange(isOptedIn)
    }
}

// MARK: - Previews

#Preview("Available - Requirements Met", traits: .english) {
    @Previewable @State var availability = MobileKeyAvailability.mockAvailable
    MobileKeyOptInView(
        availability: $availability,
        onOptInChange: { _ in }
    )
    .environment(MobileKeyEnvironment.mock(
        isBluetoothEnabled: true,
        bluetoothAuthorized: true,
        hasPasscode: true,
        has2FA: true
    ))
    .padding()
}

#Preview("Setup Incomplete", traits: .english) {
    @Previewable @State var availability = MobileKeyAvailability.mockAvailable
    MobileKeyOptInView(
        availability: $availability,
        onOptInChange: { _ in }
    )
    .environment(MobileKeyEnvironment.mock(
        isBluetoothEnabled: false,
        bluetoothAuthorized: false,
        hasPasscode: false,
        has2FA: false
    ))
    .padding()
}

#Preview("Flagged", traits: .english) {
    @Previewable @State var availability = MobileKeyAvailability.mockFlagged
    MobileKeyOptInView(
        availability: $availability,
        onOptInChange: { _ in }
    )
    .environment(MobileKeyEnvironment.mock())
    .padding()
}

#Preview("Unavailable", traits: .english) {
    @Previewable @State var availability = MobileKeyAvailability.mockUnavailable
    MobileKeyOptInView(
        availability: $availability,
        onOptInChange: { _ in }
    )
    .environment(MobileKeyEnvironment.mock())
    .padding()
}

#Preview("Requested", traits: .english) {
    @Previewable @State var availability = MobileKeyAvailability.mockRequested
    MobileKeyOptInView(
        availability: $availability,
        onOptInChange: { _ in }
    )
    .environment(MobileKeyEnvironment.mock())
    .padding()
}
