import CommonUI
import OSLog
import SwiftUI

private let requirementLog = Logger(subsystem: "com.marriott.mobilekey", category: "SystemRequirement")

/// Reusable sheet component for system requirement prompts
/// Supports variations: Bluetooth permission, Bluetooth enabled, Passcode, Two-factor auth
public struct SystemRequirementSheet: View {
    @Environment(\.dismiss) private var dismiss

    let icon: String
    let title: String
    let description: String
    let primaryButtonTitle: String
    let primaryAction: () -> Void
    let secondaryButtonTitle: String?
    let secondaryAction: (() -> Void)?

    public init(
        icon: String,
        title: String,
        description: String,
        primaryButtonTitle: String,
        primaryAction: @escaping () -> Void,
        secondaryButtonTitle: String? = nil,
        secondaryAction: (() -> Void)? = nil
    ) {
        self.icon = icon
        self.title = title
        self.description = description
        self.primaryButtonTitle = primaryButtonTitle
        self.primaryAction = primaryAction
        self.secondaryButtonTitle = secondaryButtonTitle
        self.secondaryAction = secondaryAction
    }

    public var body: some View {
        VStack(spacing: .space.demiXLarge) {
            // Close button
            HStack {
                Spacer()
                Button(action: { dismiss() }) {
                    Image(systemName: "xmark")
                        .font(.system(size: 16, weight: .medium))
                        .foregroundStyle(.theme.text.default)
                        .frame(width: 24, height: 24)
                }
            }

            // Content
            VStack(spacing: .space.large) {
                // Icon
                Image(systemName: icon)
                    .font(.system(size: 48))
                    .foregroundStyle(.theme.text.default)
                    .frame(width: 48, height: 48)

                // Title
                Text(title)
                    .textStyle(.titleSmall)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(.theme.text.default)

                // Description
                Text(description)
                    .textStyle(.subtitleMedium)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(.theme.text.default)
                    .padding(.top, -.space.medium)
            }

            // Buttons
            VStack(spacing: .space.medium) {
                // Primary button
                Button(action: {
                    primaryAction()
                    dismiss()
                }) {
                    Text(primaryButtonTitle)
                        .textStyle(.buttonLarge)
                }
                .buttonStyle(.primaryButton)
                .frame(height: 52)

                // Secondary button (optional)
                if let secondaryButtonTitle, let secondaryAction {
                    Button(action: {
                        secondaryAction()
                        dismiss()
                    }) {
                        HStack(spacing: .space.small) {
                            Text(secondaryButtonTitle)
                                .textStyle(.buttonMedium)
                            Image(systemName: "arrow.right")
                                .font(.system(size: 12, weight: .medium))
                        }
                        .foregroundStyle(.theme.text.default)
                    }
                }
            }
        }
        .padding(.top, .space.demiXLarge)
        .padding(.horizontal, .spaceRole.appMargin)
        .padding(.bottom, .space.demiXLarge)
        .presentationDetents([.medium])
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36.0)
    }
}

// MARK: - Convenience Initializers

extension SystemRequirementSheet {
    /// Bluetooth Permission variant - "Allow Bluetooth for Mobile Key"
    public static func bluetoothPermission(
        onGoToSettings: @escaping () -> Void
    ) -> SystemRequirementSheet {
        SystemRequirementSheet(
            icon: "dot.radiowaves.left.and.right",
            title: "Allow Bluetooth for Mobile Key",
            description: "Mobile Key requires Bluetooth for secure keyless entry. To use Mobile Key, please allow Bluetooth permission for the app.",
            primaryButtonTitle: "Go to Settings",
            primaryAction: onGoToSettings
        )
    }

    /// Bluetooth Enabled variant - "Turn on Bluetooth for Mobile Key"
    public static func bluetoothEnabled(
        onGotIt: @escaping () -> Void
    ) -> SystemRequirementSheet {
        SystemRequirementSheet(
            icon: "dot.radiowaves.left.and.right",
            title: "Turn on Bluetooth for Mobile Key",
            description: "Mobile Key requires Bluetooth for secure keyless entry. To use Mobile Key, please make sure your device's Bluetooth is on.",
            primaryButtonTitle: "Got It",
            primaryAction: onGotIt
        )
    }

    /// Passcode variant - "Set Passcode for Mobile Key"
    public static func passcode(
        onGotIt: @escaping () -> Void
    ) -> SystemRequirementSheet {
        SystemRequirementSheet(
            icon: "dot.radiowaves.left.and.right",
            title: "Set Passcode for Mobile Key",
            description: "Mobile Key requires your phone to be protected by a passcode, Touch ID or Face ID. To use Mobile Key, please go to your device's settings and set a passcode.",
            primaryButtonTitle: "Got It",
            primaryAction: onGotIt
        )
    }

    /// Two-Factor Auth variant - "Secure Your Account for Mobile Key"
    public static func twoFactorAuth(
        onTurnOn: @escaping () -> Void,
        onSkip: @escaping () -> Void
    ) -> SystemRequirementSheet {
        SystemRequirementSheet(
            icon: "dot.radiowaves.left.and.right",
            title: "Secure Your Account for Mobile Key",
            description: "To continue with Mobile Key, turn on enhanced security to protect your account with two-step verification.",
            primaryButtonTitle: "Turn On",
            primaryAction: onTurnOn,
            secondaryButtonTitle: "Skip",
            secondaryAction: onSkip
        )
    }
}

#Preview("Bluetooth Permission") {
    SystemRequirementSheet.bluetoothPermission {
        requirementLog.debug("Go to Settings tapped")
    }
}

#Preview("Bluetooth Enabled") {
    SystemRequirementSheet.bluetoothEnabled {
        requirementLog.debug("Got It tapped")
    }
}

#Preview("Passcode") {
    SystemRequirementSheet.passcode {
        requirementLog.debug("Got It tapped")
    }
}

#Preview("Two-Factor Auth") {
    SystemRequirementSheet.twoFactorAuth(
        onTurnOn: { requirementLog.debug("Turn On tapped") },
        onSkip: { requirementLog.debug("Skip tapped") }
    )
}
