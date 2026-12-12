import CommonUI
import CoreBluetooth
import OSLog
import SwiftUI

private let setupLog = Logger(subsystem: "com.marriott.mobilekey", category: "Setup")

/// Detail view for setting up Mobile Key system requirements
/// Similar to the harness app's ModuleIntegrationView
/// Guides users through enabling each required system setting
public struct MobileKeySetupDetailView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    @State private var manualSystemRequirementToShow: SystemRequirement?
    @State private var showHowMobileKeyWorksSheet = false

    public init() {}

    public var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: .space.large) {
                    systemStatusSection
                    helpSection
                }
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.vertical, .space.large)
            }
            .navigationTitle("System Requirements")
            .navigationBarTitleDisplayMode(.large)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(action: { dismiss() }) {
                        Text("Close")
                    }
                }
            }
            .sheet(item: $manualSystemRequirementToShow) { requirement in
                systemRequirementSheet(for: requirement)
            }
            .sheet(isPresented: $showHowMobileKeyWorksSheet) {
                HowMobileKeyWorksSheet()
            }
        }
    }

    // MARK: - System Status Section

    @ViewBuilder
    private var systemStatusSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Check System Requirements")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            Text("Mobile Key requires certain device settings to be enabled for secure keyless entry.")
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.alternate)

            VStack(spacing: .space.medium) {
                RequirementRow(
                    title: "Bluetooth Permission",
                    subtitle: mobileKeyEnvironment.bluetoothAuthorizationState == .allowedAlways
                        ? "Enabled" : "Not Enabled - Tap to fix",
                    isEnabled: mobileKeyEnvironment.bluetoothAuthorizationState == .allowedAlways,
                    icon: "antenna.radiowaves.left.and.right"
                ) {
                    manualSystemRequirementToShow = .bluetoothPermission
                }

                RequirementRow(
                    title: "Bluetooth Enabled",
                    subtitle: mobileKeyEnvironment.isBluetoothEnabled
                        ? "Enabled" : "Not Enabled - Tap to fix",
                    isEnabled: mobileKeyEnvironment.isBluetoothEnabled,
                    icon: "antenna.radiowaves.left.and.right"
                ) {
                    manualSystemRequirementToShow = .bluetoothDisabled
                }

                RequirementRow(
                    title: "Device Passcode",
                    subtitle: mobileKeyEnvironment.isPasscodeEnabled
                        ? "Enabled" : "Not Enabled - Tap to fix",
                    isEnabled: mobileKeyEnvironment.isPasscodeEnabled,
                    icon: "lock.shield"
                ) {
                    manualSystemRequirementToShow = .passcodeRequired
                }

                RequirementRow(
                    title: "Two-Factor Authentication",
                    subtitle: mobileKeyEnvironment.isTwoFactorAuthEnabled
                        ? "Enabled" : "Recommended for security",
                    isEnabled: mobileKeyEnvironment.isTwoFactorAuthEnabled,
                    icon: "lock.shield.fill"
                ) {
                    manualSystemRequirementToShow = .twoFactorAuthRecommended
                }
            }
        }
    }

    // MARK: - Help Section

    @ViewBuilder
    private var helpSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Need Help?")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(spacing: .space.small) {
                Button(action: {
                    showHowMobileKeyWorksSheet = true
                }) {
                    HStack {
                        Label("How Mobile Key Works", systemImage: "questionmark.circle")
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                        Spacer()
                        Image(systemName: "chevron.right")
                            .foregroundStyle(.theme.icon.alternate)
                    }
                    .padding(.space.medium)
                }
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))

                Button(action: {
                    manualSystemRequirementToShow = .bluetoothPermission
                }) {
                    HStack {
                        Label("Bluetooth Setup Help", systemImage: "antenna.radiowaves.left.and.right")
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                        Spacer()
                        Image(systemName: "chevron.right")
                            .foregroundStyle(.theme.icon.alternate)
                    }
                    .padding(.space.medium)
                }
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))

                Button(action: {
                    manualSystemRequirementToShow = .passcodeRequired
                }) {
                    HStack {
                        Label("Passcode Setup Help", systemImage: "lock.shield")
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                        Spacer()
                        Image(systemName: "chevron.right")
                            .foregroundStyle(.theme.icon.alternate)
                    }
                    .padding(.space.medium)
                }
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))

                Button(action: {
                    manualSystemRequirementToShow = .twoFactorAuthRecommended
                }) {
                    HStack {
                        Label("Two-Factor Auth Help", systemImage: "lock.shield.fill")
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                        Spacer()
                        Image(systemName: "chevron.right")
                            .foregroundStyle(.theme.icon.alternate)
                    }
                    .padding(.space.medium)
                }
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            }
        }
    }

    // MARK: - System Requirement Sheet Builder

    @ViewBuilder
    private func systemRequirementSheet(for requirement: SystemRequirement) -> some View {
        switch requirement {
        case .bluetoothPermission:
            SystemRequirementSheet.bluetoothPermission {
                if let url = URL(string: UIApplication.openSettingsURLString) {
                    UIApplication.shared.open(url)
                }
            }

        case .bluetoothDisabled:
            SystemRequirementSheet.bluetoothEnabled {
                // User acknowledges they need to turn on Bluetooth
            }

        case .passcodeRequired:
            SystemRequirementSheet.passcode {
                // User acknowledges they need to set a passcode
            }

        case .twoFactorAuthRecommended:
            SystemRequirementSheet.twoFactorAuth(
                onTurnOn: {
                    setupLog.debug("Navigate to 2FA setup")
                },
                onSkip: {
                    setupLog.debug("User skipped 2FA")
                    dismiss()
                }
            )
        }
    }
}

// MARK: - Requirement Row Component

struct RequirementRow: View {
    let title: String
    let subtitle: String
    let isEnabled: Bool
    let icon: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: .space.medium) {
                Image(systemName: icon)
                    .font(.title2)
                    .foregroundStyle(statusColor)
                    .frame(width: 40)

                VStack(alignment: .leading, spacing: .space.small) {
                    Text(title)
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)

                    Text(subtitle)
                        .textStyle(.bodySmall)
                        .foregroundStyle(statusColor)
                }

                Spacer()

                if !isEnabled {
                    Image(systemName: "exclamationmark.triangle.fill")
                        .foregroundStyle(Color.red)
                }

                Image(systemName: "chevron.right")
                    .foregroundStyle(.theme.icon.alternate)
            }
            .padding(.space.medium)
        }
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
    }

    private var statusColor: Color {
        isEnabled ? Color.green : Color.red
    }
}

#Preview("All Requirements Met", traits: .english) {
    MobileKeySetupDetailView()
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true,
            has2FA: true
        ))
}

#Preview("Missing Requirements", traits: .english) {
    MobileKeySetupDetailView()
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: false,
            bluetoothAuthorized: false,
            hasPasscode: false,
            has2FA: false
        ))
}
