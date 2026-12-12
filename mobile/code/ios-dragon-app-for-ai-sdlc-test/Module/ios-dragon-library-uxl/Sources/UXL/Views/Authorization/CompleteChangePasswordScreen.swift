//
//  CompleteChangePasswordScreen.swift
//  UXL
//
//  Created by Bain Kennedy on 2/7/25.
//

import SwiftUI
import CommonUI
import Common

struct CompleteChangePasswordScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.appConfig) var appConfig
    @Environment(\.snackbar) var snackbar
    
    @State var model: ResetPasswordModel
    
    @State private var inputPassword: String?
    @FocusState private var fieldFocus: PasswordField?
    
    @State var verificationCode: String = ""
    @State var verificationCodeError: String?
    @State var ctaLoading: Bool = false
    
    @State private var timeRemaining = 60
    @State private var isCountingDown = false
    @State private var resendLoading = false
    
    @State private var showSendResetPasswordLinkByMailModal: Bool = false
    
    init(model: ResetPasswordModel) {
        self.model = model
    }
    
    private func validateOTPCode(_ newValue: String) {
        verificationCodeError = newValue.isBlank() || newValue.count != 6 ? LocalizedStringResource.ResetPassword.otpcodeErrorInputVerificationCode.toString() : nil
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            VStack(alignment: .leading, spacing: 0) {
                VStack(alignment: .leading, space: .spaceMedium) {
                    Text(.ResetPassword.otpOptionsScreenInfoText)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                    TextInput(.Enrollment.enrollmentVerificaitonCodeInput, text: $verificationCode, errorMessage: verificationCodeError)
                        .overlay(alignment: .trailing) {
                            SecondaryButton(isCountingDown ? .Enrollment.enrollmentVerificaitonCodeResendCountdown(timeRemaining) : .Enrollment.enrollmentVerificaitonCodeResend, type: .small) {
                                    resend()
                                }
                            .background(.theme.background.content)
                            .disabled(isCountingDown || resendLoading)
                        }
                        .onChange(of: verificationCode, { _, newValue in
                            validateOTPCode(newValue)
                        })
                        .padding(.top, .space.xLarge)
                    if model.isEmailExists {
                        TertiaryButton(.ResetPassword.forgotPasswordSendResetPasswordLinkByEmail,
                                       type: .rightIcon(icon: .system(type: .arrow_forward))) {
                            showSendResetPasswordLinkByMailModal.toggle()
                        }
                        .padding(.top, -.space.demiXLarge)
                    }
                    SetPassword(value: $inputPassword,
                                passwordFocus: $fieldFocus,
                                passwordPlaceholder: .ResetPassword.newPasswordPlaceholder
                    )
                        .padding(.top, .space.xLarge)
                        .padding(.bottom, .space.xLarge)
                    PrimaryButton(.ResetPassword.resetPasswordSubmitButtonLabel, type: .large, isLoading: ctaLoading){
                        completeResetPassword()
                    }
                    .padding(.bottom, with: .demiXLarge)
                    .disabled(verificationCode.isEmpty || inputPassword?.isEmpty ?? true)
                }
                .appMargin()
            }
            .background(.theme.background.content)
            
            /// Bottom of Screen
            VStack(alignment: .leading, spacing: 0){
                Text(LocalizedStringResource.NeedHelp.needMoreHelpText)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                CustomerSupportLinListItem()
                    .accessibilityIdentifier("helpButton")
            }
            .padding(.vertical, with: .demiXLarge)
            .textStyle(.buttonLarge)
            .appMargin()
            Spacer()
        }
        .scaffold(largeTitle: LocalizedStringResource.ResetPassword.changePasswordTitle.toString())
        .background(.theme.background.base)
        .sheet(isPresented: $showSendResetPasswordLinkByMailModal) {
            BonvoyNavigationStack {
                ResetPasswordByMailScreen(completion: {
                    sendResetThroughEmail()
                })
                    .presentationCornerRadius(.borderRadius.xLarge)
                    .presentationDetents([.fraction(0.30)])
                    .presentationDragIndicator(.visible)
            }
        }
        .task {
            startCountdown(from: 60)
        }
    }
    
    @MainActor
    func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXLError.httpStatus( _, let message) {
            showError(message)
        } catch UXLError.badServer(let message) {
            showError(message)
        } catch {
            showError(nil)
        }
    }
    
    func completeResetPassword() {
        Task {
            ctaLoading = true
            await handleError {
                if let inputPassword: String = self.inputPassword {
                    let _ = try await self.authEnvironment.completeResetCustomerPassword(otpCode: self.verificationCode, token: self.model.token, transactionId: self.model.transactionId, newPassword: inputPassword)
                    showMessage(LocalizedStringResource.ResetPassword.changePasswordSuccessDetailText.toString())
                    try await authEnvironment.login(userName: model.username.formattedLoginUserName, password: inputPassword)
                    authEnvironment.dismissAuthView()
                }
            }
            ctaLoading = false
        }
    }
    
    func resend() {
        Task {
            resendLoading = true
            await handleError {
                let resetModel: ResetPasswordModel = try await self.authEnvironment.resetCustomerPassword(username: model.username, givenName: model.firstName, surname: model.lastName, country: model.country)
                self.model = resetModel
                startCountdown(from: 60)
            }
            resendLoading = false
        }
    }
    
    func sendResetThroughEmail() {
        Task {
            ctaLoading = true
            await handleError {
                let _: ResetPasswordModel = try await self.authEnvironment.resetCustomerPassword(
                    username: model.email,
                    givenName: model.firstName,
                    surname: model.lastName,
                    country: model.country)
                showMessage(LocalizedStringResource.ResetPassword.formPasswordResetConfirmationAlertMessage(model.email.maskedEmail).toString())
                authEnvironment.dismissAuthView()
            }
            ctaLoading = false
        }
    }
    
    func startCountdown(from start: Int) {
        isCountingDown = true
        timeRemaining = start

        Task {
            while timeRemaining > 0 {
                try? await Task.sleep(for: .seconds(1))
                timeRemaining -= 1
            }
            isCountingDown = false
        }
    }
    
    func showError(_ message: String?) {
        snackbar.show(message: message ?? LocalizedStringResource.Enrollment.enrollmentJoinApiError.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
    
    func showMessage(_ message: String?) {
        snackbar.show(message: message ?? "",
                      actions: [.dismiss])
    }
}

struct ResetPasswordByMailScreen: View {
    @Environment(\.dismiss) var dismiss
    var completion: (() -> Void)? = nil
    var body: some View {
        VStack {
            Text(LocalizedStringResource.ResetPassword.resetPasswordLinkByEmailBody)
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
                .padding(.top, .space.small)
            HStack {
                PrimaryButton(LocalizedStringResource.ResetPassword.resetPasswordLinkByEmailReturnLabel) {
                    dismiss()
                }
                .padding(.trailing, .space.large)
                SecondaryButton(LocalizedStringResource.ResetPassword.resetPasswordLinkByEmailContinueLabel) {
                    dismiss()
                    completion?()
                }
            }
            .padding(.vertical, .space.large)
        }
        .padding(.vertical, .space.large)
        .appMargin()
        .scaffold(
            title: LocalizedStringResource.ResetPassword.resetPasswordLinkByEmailTitle.toString()
        )
        .background(.theme.background.content)
    }
}

#Preview {
    NavigationStack {
        CompleteChangePasswordScreen(
            model: .init(username: "",
                         firstName: "",
                         lastName: "",
                         country: "",
                         token: "",
                         transactionId: "",
                         email: "aaa@123.com",
                         isEmailExists: true))
    }
    .previewLocale()
    .previewFontLoading()
}

#Preview(traits: .chinese) {
    BonvoyNavigationStack {
        ResetPasswordByMailScreen()
    }
}
