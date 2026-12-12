//
//  ResetPasswordScreen.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 12/13/24.
//

import SwiftUI
import CommonUI
import Common

struct ResetPasswordScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(\.appConfig) var appConfig
    
    @State var username: String = ""
    @State var usernameError: String?
    @State var firstName: String = ""
    @State var firstNameError: String?
    @State var lastNameError: String?
    @State var lastName: String = ""
    
    @State var country: String = LocalizedStringResource.Enrollment.enrollmentCountryInputValue.toString()
    @State var dataPrivacyCenterUrl: URL? = nil
    @State var ctaLoading: Bool = false
    @State var topErrorMessage: String = ""
    
    var isSubmitEnabled: Bool {
        let enabled: Bool = !username.isBlank() && !firstName.isBlank() && !lastName.isBlank()
        if !enabled {
            validateLastName(lastName)
            validateFirstName(firstName)
            validateUserName(username)
        } else {
            firstNameError = nil
            lastNameError = nil
        }
        return enabled
    }
    
    private func validateUserName(_ value: String) {
        usernameError = value.isBlank() ? LocalizedStringResource.SignIn.loginPageInvalidUsername.toString() : nil
    }
    
    private func validateFirstName(_ value: String) {
        if value.isBlank() {
            firstNameError = LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorFirstName.toString()
        } else if !value.isValidEnrolledName {
            firstNameError = LocalizedStringResource.Enrollment.enrollmentInvalidNameMessage.toString()
        } else if isInValidLength(for: value) {
            firstNameError = LocalizedStringResource.Enrollment.enrollmentInvalidNameLengthMessage.toString()
        } else {
            firstNameError = nil
        }
        topErrorMessage = ""
    }
    
    private func validateLastName(_ value: String) {
        if value.isBlank() {
            lastNameError = LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorLastName.toString()
        } else if !value.isValidEnrolledName {
            lastNameError = LocalizedStringResource.Enrollment.enrollmentInvalidNameMessage.toString()
        } else if isInValidLength(for: value) {
            lastNameError = LocalizedStringResource.Enrollment.enrollmentInvalidNameLengthMessage.toString()
        } else {
            lastNameError = nil
        }
        topErrorMessage = ""
    }
    
    func isInValidLength(for name: String) -> Bool {
        !name.containsChineseCharacters && name.count <= 1
    }
    
    var body: some View {
        VStack {
            VStack(alignment: .leading, space: .demiXLarge) {
                if !topErrorMessage.isBlank() {
                    MessageInline(message: topErrorMessage)
                }
                
                TextInput(LocalizedStringResource.SignIn.signInEmailPlaceholder, text: $username, errorMessage: usernameError)
                    .autocapitalization(.none)
                    .textContentType(.username)
                    .onChange(of: username, { _, newValue in
                        validateUserName(newValue)
                    })
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("memberField")
                
                VStack {
                    let memberText: LocalizedStringResource = .ResetPassword.resetPasswordLookUpMemberText
                    let memberLink: LocalizedStringResource = .ResetPassword.resetPasswordLookUpMemberLinkText
                    Text(memberLookUpAttributedText(
                        String(localized: memberText) + "" + String(localized: memberLink),
                        [String(localized: memberLink)]))
                    .environment(\.openURL, OpenURLAction { url in
                        handleURL(url)
                    })
                }
                .textStyle(.labelSmall)
                .foregroundStyle(.theme.text.alternate)
                .fixedSize(horizontal: false, vertical: true)
                .accessibilityIdentifier("memberLabel")
                
                HStack {
                    TextInput(.ResetPassword.resetPasswordLastNamePlaceholder, text: $lastName, errorMessage: lastNameError)
                        .textContentType(.familyName)
                        .onChange(of: lastName, { _, newValue in
                            validateLastName(newValue)
                        })
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("lastNameField")
                    TextInput(.ResetPassword.resetPasswordFirstNamePlaceholder, text: $firstName, errorMessage: firstNameError)
                        .textContentType(.givenName)
                        .onChange(of: firstName, { _, newValue in
                            validateFirstName(newValue)
                        })
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("firstNameField")
                }
                
                TextInput(.ResetPassword.resetPasswordCountryPlaceholder, text: .constant( LocalizedStringResource.Enrollment.enrollmentCountryInputValue.toString()))
                    .foregroundStyle(.theme.text.alternate)
                    .allowsHitTesting(false)
                    .focusable(false)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("countryField")
                    .allowsHitTesting(false)
                
                Text(.ResetPassword.resetPasswordInstructionsLabel)
                    .textStyle(.labelSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityIdentifier("instructionsLabel")
                
                
                PrimaryButton(.ResetPassword.resetPasswordSubmitButtonLabel, type: .large, isLoading: ctaLoading) {
                    guard isSubmitEnabled else { return }
                    Task {
                        ctaLoading = true
                        await handleError {
                            let resetModel: ResetPasswordModel = try await self.authEnvironment.resetCustomerPassword(
                                username: username.formattedLoginUserName,
                                givenName: firstName,
                                surname: lastName,
                                country: country)
                            if resetModel.canGoToNextReset {
                                authEnvironment.navigationControl.push(SignInNavOptions.completeChangePassword(resetPassword: resetModel))
                            } else {
                                showMessage(LocalizedStringResource.ResetPassword.formPasswordResetConfirmationAlertMessage(resetModel.email.maskedEmail).toString())
                                authEnvironment.dismissAuthView()
                            }
                        }
                        ctaLoading = false
                    }
                }
                .padding(.bottom)
                .accessibilityIdentifier("submitButton")
            }
            .padding(.bottom, with: .demiXLarge)
            .background(.theme.background.content)
            
            
            /// Bottom of Screen
            VStack(alignment: .leading, spacing: 0){
                Text(LocalizedStringResource.NeedHelp.needMoreHelpText)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("needMoreHelpText")
                CustomerSupportLinListItem()
                    .accessibilityIdentifier("helpButton")
            }
            .padding(.vertical, with: .demiXLarge)
            .textStyle(.buttonLarge)
            
            Spacer()
        }
        .safeAreaPadding(.horizontal, 32)
        .scaffold(largeTitle: LocalizedStringResource.ResetPassword.resetPasswordTitle.toString())
        .background(.theme.background.base)
    }
    
    func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXLError.httpStatus(let code, let message) {
            if code == "UNPROCESSABLE_ENTITY" {
                showError(message)
            } else {
                topErrorMessage = message ?? ""
            }
        } catch UXLError.badServer(let message) {
            showError(message)
        } catch {
            showError(nil)
        }
    }
    
    private func showError(_ message: String?) {
        let errorMessage: String = message ?? LocalizedStringResource.Enrollment.enrollmentJoinApiError.toString()
        var actions: [MessageSnackbar.Action] = [.dismiss]
        if message != nil {
            actions.insert(.button(title: LocalizedStringResource.SignIn.customerSupport.toString(), action: {
                UXLUtility.call(with: appConfig, type: .rewardsLoginHelp, locale: "CN")
            }), at: 0)
        }
        snackbar.show(message: errorMessage,
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: actions)
    }
    
    private func showMessage(_ message: String? = nil) {
        snackbar.show(message: message ?? "",
                      actions: [.dismiss])
    }
    
    private func memberLookUpAttributedText(_ text: String,
                                            _ link: [String]) -> AttributedString {
        var attributedText = AttributedString(text)
        
        for term in link {
            if let range = attributedText.range(of: term) {
                attributedText[range].underlineStyle = .single
                let urlString = "navigate://\(term.replacingOccurrences(of: " ", with: "-"))"
                attributedText[range].link = URL(string: urlString)
            }
        }
        return attributedText
    }
    
    private func handleURL(_ url: URL) -> OpenURLAction.Result {
        if url.absoluteString.contains("-") {
            authEnvironment.navigationControl.push(SignInNavOptions.lookUpMemberNumber)
            return .handled
        }
        return .systemAction
    }
}

#Preview {
    @Previewable @Environment(\.authEnvironment) var authEnvironment
    NavigationStack {
        ResetPasswordScreen(username: "jmken093@marriott.com", firstName: "Bain", lastName: "Kennedy")
            .navigationDestination(SignInNavOptions.self)
        
    }
    .authEnvironment(authEnvironment)
    .previewLocale()
    .previewFontLoading()
}
