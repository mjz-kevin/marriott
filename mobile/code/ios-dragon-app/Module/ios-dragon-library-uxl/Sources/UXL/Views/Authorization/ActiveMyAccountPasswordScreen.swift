//
//  ActiveMyAccountPasswordScreen.swift
//  UXL
//
//  Created by iwang632 on 2025/10/29.
//

import SwiftUI
import CommonUI
import Common

struct ActiveMyAccountPasswordScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    
    @FocusState private var focus: ActivateAccountField?
    @State private var phoneNumberError: String?
    @State private var emailError: String?
    
    @State var model: ActivateAccountModel
    @State var transactionId: String?
    
    @State var ctaLoading: Bool = false
    @State var showVerificationCodeScreen: Bool = false
    
    @FocusState private var fieldFocus: PasswordField?
    @State private var topMessage: String = ""
    
    var isPrimaryButtonEnabled: Bool {
        !(model.password?.isEmpty ?? true) && (model.phone.isValidCNPhoneNumber || model.email.isValidEmail)
    }
    
    var isPhoneVerifiedEnabled: Bool {
        !(model.password?.isEmpty ?? true) && !model.phone.isEmpty && model.phone.isValidCNPhoneNumber
    }
    
    var isEmailVerifiedEnabled: Bool {
        !(model.password?.isEmpty ?? true) && !model.email.isEmpty && model.email.isValidEmail
    }
    
    init(model: ActivateAccountModel) {
        self.model = model
    }
    
    var body: some View {
        VStack {
            VStack(alignment: .leading, space: .demiXLarge) {
                Text(.NeedHelp.activateAccountStepsXOfYLabel("2", "2"))
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
                
                if !topMessage.isEmpty {
                    MessageInline(message: topMessage)
                        .safeAreaPadding(.leading, 0)
                        .frame(height: 100)
                }
                
                PhoneInput(.Enrollment.enrollmentPhoneNumberInputPlaceholder,
                           phoneNumber: $model.phone, errorMessage: phoneNumberError)
                    .focused($focus, equals: .phoneNumber)
                    .onChange(of: model.phone) { _, newValue in
                        validatePhoneNumber(value: newValue)
                    }
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("phoneNumberField")
                
                TextInput(.NeedHelp.emailAddressTitle, text: $model.email, errorMessage: emailError)
                    .autocapitalization(.none)
                    .textContentType(.emailAddress)
                    .focused($focus, equals: .emailAddress)
                    .onChange(of: model.email) { _, newValue in
                        validateEmail(value: newValue)
                    }
                    .accessibilityIdentifier("emailField")
                
                SetPassword(value: $model.password, passwordFocus: $fieldFocus)
                    .padding(.bottom, .space.large)
                
                
                PrimaryButton(LocalizedStringResource.ResetPassword.resetPasswordSubmitButtonLabel,
                              type: .large,
                              isLoading: ctaLoading) {
                   submit()
                }
                    .disabled(!isPrimaryButtonEnabled)
                    .padding(.bottom)
                    .accessibilityIdentifier("submitButton")
            }
            .padding(.bottom, with: .demiXLarge)
            .background(.theme.background.content)
            
            
            VStack(alignment: .leading, spacing: 0) {
                Text(LocalizedStringResource.NeedHelp.needMoreHelpText)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                CustomerSupportLinListItem()
                    .accessibilityIdentifier("helpButton")
                DataPrivacyCenterLinListItem()
                    .accessibilityIdentifier("privacyStatementButton")
                Spacer()
            }
            .padding(.vertical, .space.demiXLarge)
            .background(.theme.background.base)
            
            Spacer()
        }
        .appMargin()
        .scaffold(largeTitle: LocalizedStringResource.NeedHelp.activateAccountTitle.toString())
        .background(.theme.background.base)
        .sheet(isPresented: $showVerificationCodeScreen) {
            if let transactionId: String {
                VerificationScreen(type:
                        .init(activateAccountInput: model,
                              transactionId: transactionId,
                              completion: {
                                Task {
                                    authEnvironment.dismissAuthView()
                                    await handleError {
                                        try await authEnvironment.login(userName: model.memberNumber, password: model.password ?? "")
                                    }
                                }
                        }))
                .snackbarContainer()
            }
        }
    }
    
    private func submit() {
        Task {
            ctaLoading = true
            topMessage = ""
            await handleError {
                if isPhoneVerifiedEnabled {
                    let responseString: String = try await self.authEnvironment.requestOTPforPhoneNumber(
                        phoneNumber: model.phone.formattedCNPhoneWithoutPrefix.formattedStringForCNPhone,
                        emailAddress: nil,
                        checkAccountAssociation: false)
                    transactionId = responseString
                    showVerificationCodeScreen = true
                } else if isEmailVerifiedEnabled {
                    try await authEnvironment.activateCustomer(with: model)
                    // pop to login and login automatically
                    authEnvironment.dismissAuthView()
                    if let inputPassword: String = model.password {
                        try await authEnvironment.login(userName: model.memberNumber, password: inputPassword)
                    }
                }
            }
            ctaLoading = false
        }
    }
    
    @MainActor
    private func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXLError.httpStatus(let code, let message) {
            if (code == "consumers.apicommon.rsa.401") {
                topMessage = LocalizedStringResource.NeedHelp.otpRsa401ErrorMessage.toString()
            } else {
                topMessage = message ?? ""
            }
        } catch UXLError.badServer(let message) {
            showError(message)
        } catch EnrollmentError.httpStatus(_, let message) {
            topMessage = message ?? ""
        } catch {
            showError(nil)
        }
    }
    
    private func showError(_ message: String?) {
        snackbar.show(message: message ?? LocalizedStringResource.Enrollment.enrollmentJoinApiError.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
    
    private func showMessage(_ message: String? = nil) {
        snackbar.show(message: message ?? "",
                      actions: [.dismiss])
    }
    
    private func validatePhoneNumber(value: String) {
        if emailError == nil && model.email.isValidEmail {
            phoneNumberError = nil
        } else {
            phoneNumberError = !value.isValidCNPhoneNumber ? LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorPhone.toString() : nil
            emailError = value.isValidCNPhoneNumber ? nil : emailError
        }
    }
    
    private func validateEmail(value: String) {
        if phoneNumberError == nil && model.phone.isValidCNPhoneNumber {
            emailError = nil
        } else {
            emailError = !value.isValidEmail ? LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorEmailAddress.toString() : nil
            phoneNumberError = value.isValidEmail ? nil : phoneNumberError
        }
    }
}

#Preview {
    @Previewable @Environment(\.authEnvironment) var authEnvironment
    NavigationStack {
        ActiveMyAccountPasswordScreen(
            model:
                .init(memberNumber: "1234212",
                      firstName: "123",
                      lastName: "231",
                      country: "CN",
                      email: "2341@123.com",
                      phone: "12321342344",
                      postCode: ""))
        
    }
    .authEnvironment(authEnvironment)
    .previewLocale()
    .previewFontLoading()
}
