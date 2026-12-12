//
//  ChangePasswordScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/5/24.
//

import SwiftUI
import CommonUI
import UXL

struct ChangePasswordScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.snackbar) var snackbar
    @Environment(\.dismiss) var dismiss
    
    @State private var oldPassword: String = ""
    @State private var newPassword: String?
    @State private var toggleBioMetricID: Bool
    
    @State private var loading: Bool = false
    
    @FocusState private var focusState: PasswordField?
    
    private var canShowBiometricView: Bool {
        BiometricStateManager.sharedStateMgr.biometricAbilityEnabled
    }

    init() {
        toggleBioMetricID = BiometricStateManager.sharedStateMgr.biometricToggledOn
    }
    
    var body: some View {
        TrackableScrollView(title: Settings.Localizable.changePassword) {
            VStack(alignment: .leading) {
                Text(Localizable.changePasswordText)
                    .textStyle(.bodySmall)
                    .padding(.bottom, with: .spaceSmall)
                Form {
                    VStack(space: .spaceLarge) {
                        TextInput(Localizable.oldPasswordPlaceholder, text: $oldPassword, isSecured: true)
                        
                        SetPassword(value: $newPassword.animation(), passwordFocus: $focusState, passwordPlaceholder: Localizable.newPasswordPlaceholder
                        )
                        
                        if canShowBiometricView {
                            ListSwitch(isOn: $toggleBioMetricID, heading: LocalizedStringResource.Settings.enableFaceIdToggleTitle)
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("touchIdToggle")
                            Divider()
                        }
                    }
                }
                .formStyle(.columns)
                .disabled(loading)
                
                Spacer()
            }
            .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
        }
        .overlay(alignment: .bottom) {
            submitButton
        }
        .background(colorTheme.backgroundColor.baseBackground.colorValue)
        .tint(colorTheme.textColor.defaultText.colorValue)
        .checkBiometric(toggleBioMetricID: $toggleBioMetricID)
        .hideBonvoyTabBar()
    }
    
    
    @ViewBuilder var submitButton: some View {
        VStack {
            Spacer()
            Divider()
            PrimaryButton(Localizable.submitButtonLabel, type: .large, isLoading: loading) {
                submitChangePassword()
            }
            .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
        }
        .allowsHitTesting(true) // To make the overlay button work.
        .disabled(newPassword == nil)
    }
 
    
    
    func submitChangePassword() {
        self.loading = true
        Task {
            do {
                try await authEnvironment.withHighRiskTransactionHandling {
                    try await loyaltyEnvironment.updatePassword(oldPassword: oldPassword, newPassword: newPassword ?? "")
                    await authEnvironment.updateSecuredCode(newPassword)
                }
                snackbar.show(message: String(localized: Localizable.passwordChangeSuccess))
                dismiss()
            } catch ElevatedTokenError.userCancelled {
                let userCancelledError = String(localized: .Settings.settingsSecurityUpdatePasswordHrtCancelled)
                snackbar.show(message: userCancelledError,
                              icon: .system(type: .alert),
                              style: .error,
                              actions: [.dismiss])
            } catch LoyaltyError.updateError(let message) {
                snackbar.show(message: message ?? LocalizedStringResource.Preferences.earningsAndRewardsFdefaultErrorMessage.toString(),
                              icon: Icon.system(type: .alert),
                              style: .error,
                              duration: .interactive,
                              actions: [.dismiss])
            }
            self.loading = false
        }
        
        print("Submitting")

    }
    
}

extension ChangePasswordScreen {
    
    struct Localizable {
        
        static var oldPasswordPlaceholder: LocalizedStringResource {
            .init(
                "old_password_placeholder",
                defaultValue: "Current Password",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Old Password Placeholder"
            )
        }
        static var newPasswordPlaceholder: LocalizedStringResource {
            .init(
                "new_password_placeholder",
                defaultValue: "New Password",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "New Password Placeholder"
            )
        }
        
        static var changePasswordText: LocalizedStringResource {
            .init(
                "change_password_text",
                defaultValue: "Please enter a new password that is unique to this app.",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Change Password text"
            )
        }
        
        static var submitButtonLabel: LocalizedStringResource {
            .init(
                "change_password_submit_button_label",
                defaultValue: "Submit",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Submit button label"
            )
        }
        
        static var passwordChangeSuccess: LocalizedStringResource {
            .init(
                "change_password_success",
                defaultValue: "Your password has been changed. Please use your new password to sign in to your account",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Success Message"
            )
        }
    }
}


#Preview(traits: .english, .loyalty) {
    NavigationStack {
        ChangePasswordScreen()
    }
}
