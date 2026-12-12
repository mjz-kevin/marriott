//
//  ConfirmYourIdentityScreen.swift
//  UXL
//
//  Created by Bain Kennedy on 1/29/25.
//

import SwiftUI
import CommonUI


enum MFAConfirmType: String, CustomStringConvertible {
    case email
    case sms = "text"
    
    var description: String {
        switch self {
        case .email:
            return LocalizedStringResource.SignIn.confirmVerificationEmail.toString()
        case .sms:
            return LocalizedStringResource.SignIn.confirmVerificationSms.toString()
        }
    }
}

public struct ConfirmYourIdentityScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    
    var sessionId: String
    var securedCode: String?
    var confirmBy: MFAConfirmType
    
    @State private var otpValue: String = ""
    @State private var otpValueError: String?
    @State private var loading: Bool = false
    
    @FocusState private var focused: Bool
    
       
    private func verify() {
        guard !otpValue.isBlank() else {
            validateOtpCode(otpValue)
            return
        }
        Task {
            self.loading = true
            defer { self.loading = false }
            
            do {
                try await authEnvironment.confirmIdentity(with: otpValue, securedCode: securedCode, sessionId: sessionId)
            } catch {
                snackbar.show(message: error.localizedDescription)
            }
        }
    }
    
    private func validateOtpCode(_ value: String) {
        otpValueError = value.isBlank() || value.count != 6 ? LocalizedStringResource.ResetPassword.otpcodeErrorInputVerificationCode.toString() : nil
    }
    
    public var body: some View {
        VStack {
            VStack(alignment: .leading, space: .demiXLarge) {
                Text(.SignIn.confirmLabel(confirmBy.description))
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityIdentifier("confirmYourIdentityLabel")
                
                TextInput(.SignIn.confirmVerificationCodeText, text: $otpValue, errorMessage: otpValueError)
                    .focused($focused)
                    .onChange(of: otpValue) { _, newValue in
                        validateOtpCode(newValue)
                    }
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("verificationCodeInput")
                
                    
                PrimaryButton(.SignIn.confirmVerificationVerifyButtonLabel) {
                    verify()
                }
                .accessibilityIdentifier("confirmVerifyButton")
                
                TertiaryButton(.SignIn.confirmVerificationNewCodeButtonLabel, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                    authEnvironment.navigationControl.pop()
                }
                .padding(.top, -.space.large)
                .frame(maxWidth: .infinity)
                .accessibilityIdentifier("requestNewCodeButton")
            }
        }
        .appMargin()
        .scaffold(largeTitle: LocalizedStringResource.SignIn.confirmTitle.toString())
        .background(.theme.background.content)
        .animation(.default, value: self.loading)
        .task {
            self.focused = true
        }
    }
}

#Preview {
    BonvoyNavigationStack {
        ConfirmYourIdentityScreen(sessionId: "", securedCode: "", confirmBy: .email)
            .navigationDestination(SignInNavOptions.self)
    }
    .previewLocale()
    .previewFontLoading()
}
