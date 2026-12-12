import CommonUI
import SwiftUI

/// Mobile Key Setup screen that shows system requirements and their status
/// Matches Figma design: Check-In Redesign - Mobile Key Setup
public struct MobileKeySetupView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorTheme) private var colorTheme
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    @State private var showHowMobileKeyWorksSheet = false
    @State private var showSetupDetail = false
    @State private var requirementToShow: SystemRequirement?
    @State private var showSuccessToast = false

    private var allRequirementsMet: Bool {
        mobileKeyEnvironment.isBluetoothEnabled &&
        mobileKeyEnvironment.bluetoothAuthorizationState == .allowedAlways &&
        mobileKeyEnvironment.isPasscodeEnabled &&
        mobileKeyEnvironment.isTwoFactorAuthEnabled
    }

    public init() {}

    public var body: some View {
        BonvoyNavigationStack {
            ZStack(alignment: .bottom) {
                VStack(spacing: .space.demiXLarge) {
                    // Header content
                    headerContent

                    // Requirements list
                    requirementsSection
                }
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.bottom, allRequirementsMet ? 200 : .space.xLarge)
                .scaffold(
                    largeTitle: "Mobile Key Setup"
                )

                // Success toast and Done button (only shown when all requirements met)
                if allRequirementsMet {
                    VStack(spacing: .space.large) {
                        successToast
                        doneButton
                    }
                    .padding(.horizontal, .spaceRole.appMargin)
                    .padding(.bottom, .space.large)
                }
            }
            .sheet(isPresented: $showHowMobileKeyWorksSheet) {
                HowMobileKeyWorksSheet()
            }
            .sheet(item: $requirementToShow) { requirement in
                systemRequirementSheet(for: requirement)
            }
            .sheet(isPresented: $showSetupDetail) {
                MobileKeySetupDetailView()
            }
            .onChange(of: allRequirementsMet) { _, newValue in
                if newValue {
                    showSuccessToast = true
                }
            }
        }
    }

    // MARK: - Header Content

    @ViewBuilder
    private var headerContent: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            Text("Let's get you set up to request a Mobile Key.")
                .textStyle(.bodyLarge)
                .foregroundStyle(.theme.text.default)

            Button(action: {
                showHowMobileKeyWorksSheet = true
            }) {
                HStack(spacing: .space.small) {
                    Text("How Mobile Key Works")
                        .textStyle(.buttonSmall)
                        .foregroundStyle(.theme.text.default)

                    Image(systemName: "arrow.right")
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(.theme.text.default)
                }
            }
            .buttonStyle(.plain)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Requirements Section

    @ViewBuilder
    private var requirementsSection: some View {
        VStack(spacing: .space.demiLarge) {
            requirementCard(
                title: "Turn On Bluetooth",
                description: "Make sure your device's Bluetooth is on.",
                actionLabel: "Go to Settings",
                isComplete: mobileKeyEnvironment.isBluetoothEnabled,
                requirement: .bluetoothDisabled
            )

            requirementCard(
                title: "Allow Bluetooth Permissions",
                description: "Mobile Key requires Bluetooth for secure keyless entry.",
                actionLabel: "Go to Settings",
                isComplete: mobileKeyEnvironment.bluetoothAuthorizationState == .allowedAlways,
                requirement: .bluetoothPermission
            )

            requirementCard(
                title: "Secure Your Account",
                description: "Protect your account with two-step verification.",
                actionLabel: "Set Up Now",
                isComplete: mobileKeyEnvironment.isTwoFactorAuthEnabled,
                onAction: {
                    // TBD: Navigate to 2FA setup
                    showSetupDetail = true
                }
            )

            requirementCard(
                title: "Set Device Passcode",
                description: "Your phone must be protected by a passcode, Touch ID or Face ID.",
                actionLabel: "Go to Settings",
                isComplete: mobileKeyEnvironment.isPasscodeEnabled,
                requirement: .passcodeRequired
            )
        }
    }

    // MARK: - Requirement Card

    @ViewBuilder
    private func requirementCard(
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
                    requirementToShow = requirement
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

    // MARK: - Success Toast

    @ViewBuilder
    private var successToast: some View {
        HStack(spacing: .space.demiLarge) {
            Image(systemName: "checkmark")
                .font(.system(size: 16))
                .foregroundStyle(.white)

            Text("You're all set to request a Mobile Key")
                .textStyle(.bodyMedium)
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity, alignment: .leading)

            Button(action: {
                showSuccessToast = false
            }) {
                Text("Dismiss")
                    .textStyle(.buttonSmall)
                    .foregroundStyle(Color(red: 208/255, green: 2/255, blue: 27/255))
            }
        }
        .padding(.space.large)
        .background(Color(red: 28/255, green: 28/255, blue: 28/255))
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.large))
    }

    // MARK: - Done Button

    @ViewBuilder
    private var doneButton: some View {
        Button(action: {
            // TBD: Handle done action
            dismiss()
        }) {
            Text("Done")
                .textStyle(.buttonLarge)
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .padding(.vertical, .space.large)
        }
        .background(Color(red: 28/255, green: 28/255, blue: 28/255))
        .clipShape(RoundedRectangle(cornerRadius: 100))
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
                    showSetupDetail = true
                },
                onSkip: {
                    // User skipped 2FA - but this is now a hard requirement
                }
            )
        }
    }
}

#Preview("All Requirements Met", traits: .english) {
    MobileKeySetupView()
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true,
            has2FA: true
        ))
}

#Preview("Missing Requirements", traits: .english) {
    MobileKeySetupView()
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: false,
            bluetoothAuthorized: false,
            hasPasscode: false,
            has2FA: false
        ))
}

#Preview("Partial Requirements", traits: .english) {
    MobileKeySetupView()
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: false,
            has2FA: false
        ))
}
