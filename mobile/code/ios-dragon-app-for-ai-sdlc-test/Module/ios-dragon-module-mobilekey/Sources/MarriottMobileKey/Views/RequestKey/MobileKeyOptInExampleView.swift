import CommonUI
import OSLog
import SwiftUI

private let optInLog = Logger(subsystem: "com.marriott.mobilekey", category: "OptIn")

/// Example view demonstrating all states of the MobileKeyOptInCard component
/// This view is for testing and documentation purposes
struct MobileKeyOptInExampleView: View {
    @State private var selectedScenario: Scenario = .availableNotOptedIn
    @State private var userOptedIn = false

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: .space.xLarge) {
                    // Scenario picker
                    scenarioPicker

                    // Current scenario display
                    currentScenarioCard

                    // Integration example
                    integrationExample
                }
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.vertical, .space.large)
            }
            .navigationTitle("Mobile Key Opt-In Examples")
            .navigationBarTitleDisplayMode(.large)
        }
    }

    // MARK: - Scenario Picker

    @ViewBuilder
    private var scenarioPicker: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Select Scenario")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            Picker("Scenario", selection: $selectedScenario) {
                ForEach(Scenario.allCases, id: \.self) { scenario in
                    Text(scenario.displayName).tag(scenario)
                }
            }
            .pickerStyle(.menu)
        }
    }

    // MARK: - Current Scenario Card

    @ViewBuilder
    private var currentScenarioCard: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Current View")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            MobileKeyOptInCard(
                state: selectedScenario.state(isOptedIn: userOptedIn),
                onOptInChange: { newValue in
                    userOptedIn = newValue
                    optInLog.debug("User opted in: \(newValue)")
                },
                onSetupTapped: {
                    optInLog.debug("Setup tapped")
                },
                onHowItWorksTapped: {
                    optInLog.debug("How it works tapped")
                }
            )
        }
    }

    // MARK: - Integration Example

    @ViewBuilder
    private var integrationExample: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Integration Example")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            Text(integrationCode)
                .textStyle(.bodySmall)
                .font(.system(.caption, design: .monospaced))
                .foregroundStyle(.theme.text.alternate)
                .padding(.space.medium)
                .background(.theme.background.base)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.small))
        }
    }

    // MARK: - Integration Code Example

    private var integrationCode: String {
        """
        // Basic usage with MobileKeyOptInCard
        MobileKeyOptInCard(
            state: \(selectedScenario.codeExample),
            onOptInChange: { isOptedIn in
                // Handle opt-in change
            },
            onSetupTapped: {
                // Navigate to setup
            },
            onHowItWorksTapped: {
                // Show info sheet
            }
        )

        // Or use the convenience wrapper
        MobileKeyOptInView(
            availability: availability,
            onOptInChange: { isOptedIn in
                // Handle opt-in change
            }
        )
        """
    }
}

// MARK: - Scenario Enum

extension MobileKeyOptInExampleView {
    enum Scenario: String, CaseIterable {
        case availableNotOptedIn
        case availableOptedIn
        case setupIncomplete
        case flagged
        case unavailable
        case requested

        var displayName: String {
            switch self {
            case .availableNotOptedIn: return "Available (Not Opted In)"
            case .availableOptedIn: return "Available (Opted In)"
            case .setupIncomplete: return "Setup Incomplete"
            case .flagged: return "Flagged (Front Desk)"
            case .unavailable: return "Unavailable"
            case .requested: return "Requested"
            }
        }

        func state(isOptedIn: Bool) -> MobileKeyOptInState {
            switch self {
            case .availableNotOptedIn:
                return .available(isOptedIn: false)
            case .availableOptedIn:
                return .available(isOptedIn: true)
            case .setupIncomplete:
                return .setupIncomplete
            case .flagged:
                return .flagged(message: "When you arrive, please stop by the front desk to enable Mobile Key.")
            case .unavailable:
                return .unavailable
            case .requested:
                return .requested
            }
        }

        var codeExample: String {
            switch self {
            case .availableNotOptedIn, .availableOptedIn:
                return ".available(isOptedIn: \(self == .availableOptedIn))"
            case .setupIncomplete:
                return ".setupIncomplete"
            case .flagged:
                return ".flagged(message: \"...\")"
            case .unavailable:
                return ".unavailable"
            case .requested:
                return ".requested"
            }
        }
    }
}

// MARK: - Preview

#Preview(traits: .english) {
    MobileKeyOptInExampleView()
        .environment(MobileKeyEnvironment.mock())
}
