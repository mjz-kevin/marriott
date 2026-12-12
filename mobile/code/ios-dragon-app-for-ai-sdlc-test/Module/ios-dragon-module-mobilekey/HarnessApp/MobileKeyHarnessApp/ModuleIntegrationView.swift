import CommonUI
import CoreBluetooth
import MarriottMobileKey
import OSLog
import SwiftUI

private let moduleLog = Logger(subsystem: "com.marriott.mobilekey.harness", category: "Module")

struct ModuleIntegrationView: View {
    @Environment(MainEnvironment.self) private var mainEnvironment
    @Environment(\.colorTheme) private var colorTheme
    @State private var showMobileKeySheet = false
    @State private var manualSystemRequirementToShow: SystemRequirement?
    @State private var showHowMobileKeyWorksSheet = false
    @State private var showTermsSheet = false

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: .space.large) {
                    systemStatusSection
                    launchSection
                    helpSection
                }
                .padding(.space.large)
            }
            .navigationTitle("Module Integration")
            .sheet(isPresented: $showMobileKeySheet) {
                mainEnvironment.mobileKeyModule.mainView()
            }
            .sheet(item: $manualSystemRequirementToShow) { requirement in
                systemRequirementSheet(for: requirement)
            }
            .sheet(isPresented: $showHowMobileKeyWorksSheet) {
                HowMobileKeyWorksSheet()
            }
            .sheet(isPresented: $showTermsSheet) {
                MobileKeyAcceptTermsSheet {
                    moduleLog.info("Terms accepted - would request Mobile Key here")
                }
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
                    moduleLog.debug("Navigate to 2FA setup")
                },
                onSkip: {
                    moduleLog.debug("User skipped 2FA")
                }
            )
        }
    }

    // MARK: - System Status Section
    @ViewBuilder
    private var systemStatusSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("System Requirements")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(spacing: .space.medium) {
                requirementCard2(
                    title: "Turn On Bluetooth",
                    description: "Make sure your device's Bluetooth is on.",
                    actionLabel: "Go to Settings",
                    isComplete: mainEnvironment.mobileKeyModule.isBluetoothEnabled,
                    requirement: .bluetoothDisabled
                )

                requirementCard2(
                    title: "Allow Bluetooth Permissions",
                    description: "Mobile Key requires Bluetooth for secure keyless entry.",
                    actionLabel: "Go to Settings",
                    isComplete: mainEnvironment.mobileKeyModule.bluetoothAuthorizationState == .allowedAlways,
                    requirement: .bluetoothPermission
                )

                requirementCard2(
                    title: "Secure Your Account",
                    description: "Protect your account with two-step verification.",
                    actionLabel: "Set Up Now",
                    isComplete: mainEnvironment.mobileKeyModule.isTwoFactorAuthEnabled,
                    onAction: {
                        // TBD: Navigate to 2FA setup
                        showMobileKeySheet = true
                    }
                )
                
                requirementCard2(
                    title: "Set Device Passcode",
                    description: "Your phone must be protected by a passcode, Touch ID or Face ID.",
                    actionLabel: "Go to Settings",
                    isComplete: mainEnvironment.mobileKeyModule.isPasscodeEnabled,
                    requirement: .passcodeRequired
                )
            }
        }
    }
    
    @ViewBuilder
    private func requirementCard2(
        title: String,
        description: String? = nil,
        actionLabel: String? = nil,
        isComplete: Bool,
        requirement: SystemRequirement? = nil,
        onAction: (() -> Void)? = nil
    ) -> some View {
        Button(action: {
            if !isComplete {
                if let onAction = onAction {
                    onAction()
                } else if let requirement = requirement {
                    manualSystemRequirementToShow = requirement
                }
            }
        }) {
            HStack(alignment: .top, spacing: .space.demiLarge) {
                if isComplete {
                    // Complete state: just title and checkmark
                    Text(title)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)

                    Image.icon(.system(type: .success))
                        .font(.system(size: 24))
                        .foregroundStyle(.theme.icon.actionSuccess)
                } else {
                    // Incomplete state: title, description, action link, and warning icon
                    VStack(alignment: .leading, spacing: .space.medium) {
                        Text(title)
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.default)
                            .multilineTextAlignment(.leading)
                            .frame(maxWidth: .infinity, alignment: .leading)

                        if let description = description {
                            Text(description)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.default)
                                .multilineTextAlignment(.leading)
                                .frame(maxWidth: .infinity, alignment: .leading)
                        }

                        if let actionLabel = actionLabel {
                            HStack(spacing: .space.small) {
                                Text(actionLabel)
                                    .textStyle(.buttonSmall)
                                    .foregroundStyle(.theme.text.default)

                                Image(systemName: "arrow.right")
                                    .font(.system(size: 12, weight: .medium))
                                    .foregroundStyle(.theme.text.default)
                            }
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)

                    Image.icon(.system(type: .alert))
                        .font(.system(size: 24))
                        .foregroundStyle(.theme.text.error)
                }
            }
            .padding(.space.large)
        }
        .disabled(isComplete)
        .background(isComplete ? .theme.background.base : .theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.large))
        .shadow(type: isComplete ? .none : .shadow02)
        .overlay(
            Group {
                if !isComplete {
                    RoundedRectangle(cornerRadius: .borderRadius.large)
                        .stroke(colorTheme.borderColor.cardBorderDefault.colorValue, lineWidth: 1)
                }
            }
        )
    }

    // MARK: - Launch Section
    @ViewBuilder
    private var launchSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Mobile Key Module")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            Button(action: {
                // Check system requirements before launching using smart environment check
                if let requirement = mainEnvironment.mobileKeyModule.systemRequirementToShow {
                    manualSystemRequirementToShow = requirement
                } else {
                    showMobileKeySheet = true
                }
            }) {
                Label("Launch Mobile Key", systemImage: "key.fill")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(.borderedProminent)

            Text("This button demonstrates how the main app would launch the Mobile Key module. System requirements are checked before showing the module.")
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
                .padding(.space.medium)
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }

    // MARK: - Help Section
    @ViewBuilder
    private var helpSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Help & Support")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(spacing: .space.small) {
                Button(action: {
                    showHowMobileKeyWorksSheet = true
                }) {
                    HStack {
                        Label("How Mobile Key Works", systemImage: "questionmark.circle")
                        Spacer()
                        Image(systemName: "chevron.right")
                            .foregroundStyle(.theme.icon.alternate)
                    }
                    .padding(.space.medium)
                }
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))

                Button(action: {
                    showTermsSheet = true
                }) {
                    HStack {
                        Label("Accept Terms of Use", systemImage: "doc.text")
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
}

// MARK: - Requirement Row Component
struct RequirementRow: View {
    let title: String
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

                    Text(statusText)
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

    private var statusText: String {
        isEnabled ? "Enabled" : "Not Enabled - Tap to fix"
    }

    private var statusColor: Color {
        isEnabled ? Color.green : Color.red
    }
}

#Preview {
    ModuleIntegrationView()
        .environment(MainEnvironment())
}
