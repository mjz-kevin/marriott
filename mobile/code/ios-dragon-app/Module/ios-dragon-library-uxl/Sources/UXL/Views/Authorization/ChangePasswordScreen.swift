//
//  ChangePasswordScreen.swift
//  UXL
//
//  Created by Bain Kennedy on 2/7/25.
//

import SwiftUI
import CommonUI

struct ChangePasswordScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    
    @State private var inputPassword: String?
    @State private var toggleBioMetricID: Bool
    @FocusState private var fieldFocus: PasswordField?

    var token: String

    init(token: String) {
        self.token = token
        toggleBioMetricID = BiometricStateManager.sharedStateMgr.biometricToggledOn
    }

    private var canShowBiometricView: Bool {
        BiometricStateManager.sharedStateMgr.biometricAbilityEnabled
    }
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading) {
                Text(.ResetPassword.changePasswordText)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                SetPassword(value: $inputPassword, passwordFocus: $fieldFocus)
                if canShowBiometricView {
                    ListSwitch(isOn: $toggleBioMetricID, heading: LocalizedStringResource.ResetPassword.enableFaceIdToggleTitle)
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("touchIdToggle")
                    Divider()
                }
                Spacer()
            }
            .background(.theme.background.content)
            .overlay(alignment: .bottom) {
                PrimaryButton(LocalizedStringResource.ResetPassword.resetPasswordSubmitButtonLabel, type: .large) {
                    guard let inputPassword else { return }
                    // Validate
                    // SignUp
                    Task {
                        do {
                            try await authEnvironment.completeChangePassword(
                                token: token,
                                newPassword: inputPassword,
                                enableFaceID: toggleBioMetricID)
                        } catch {
                            UXLUtility.log("Exception trying to complete resetting the password. \(error)", .error)
                        }
                    }
                }
                .disabled(inputPassword == nil)
            }
        }
        .safeAreaPadding(.horizontal, .space.xLarge)
        .scaffold(largeTitle: LocalizedStringResource.ResetPassword.changePasswordTitle.toString())
        .checkBiometric(toggleBioMetricID: $toggleBioMetricID)
    }
}

#Preview {
    NavigationStack {
        ChangePasswordScreen(token: "")
    }
    .previewLocale()
    .previewFontLoading()
}
