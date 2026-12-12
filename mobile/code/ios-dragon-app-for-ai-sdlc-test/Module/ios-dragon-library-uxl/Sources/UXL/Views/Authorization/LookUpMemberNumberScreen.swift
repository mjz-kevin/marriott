//
//  LookUpMemberNumberScreen.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 12/13/24.
//

import SwiftUI
import CommonUI
import Common

struct LookUpMemberNumberScreen: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    
    @State var email: String = ""
    @State var emailError: String?
    @State var firstName: String = ""
    @State var firstNameError: String?
    @State var lastName: String = ""
    @State var lastNameError: String?
    @State var topErrorMessage: String = ""
    
    var countryRegion: String = "CN"
    @State var ctaLoading: Bool = false
    
    private func validateEmail(_ value: String) {
        emailError = value.isBlank() || !value.isValidEmail ? LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorEmailAddress.toString() : nil
        topErrorMessage = ""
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
    
    func transliterateName() async throws -> (String?, String?) {
        if lastName.containsChineseCharacters || firstName.containsChineseCharacters {
            let result = try await authEnvironment.transliterate([lastName, firstName])
            return (result[safe: 0], result[safe: 1])
        }
        return (lastName, firstName)
    }
    
    var isEnabled: Bool {
        let enabled: Bool = !(email.isEmpty || firstName.isEmpty || lastName.isEmpty || !email.isValidEmail)
        if enabled {
            firstNameError = nil
            lastNameError = nil
            emailError = nil
        } else {
            validateEmail(email)
            validateLastName(lastName)
            validateFirstName(firstName)
        }
        return enabled
    }
    
    var body: some View {
        VStack {
            VStack(alignment: .leading, space: .spaceLarge) {
                if !topErrorMessage.isBlank() {
                    MessageInline(message: topErrorMessage)
                }
                TextInput(.NeedHelp.emailInputPlaceholder, text: $email, errorMessage: emailError)
                    .onChange(of: email, { _, newValue in
                        validateEmail(newValue)
                    })
                    .accessibilityIdentifier("emailTextfield")
                
                HStack {
                    TextInput(LocalizedStringResource.NeedHelp.activateAccountLastNameInputPlaceholder, text: $lastName, errorMessage: lastNameError)
                        .onChange(of: lastName, { _, newValue in
                            validateLastName(newValue)
                        })
                        .accessibilityIdentifier("lastNameField")
                    TextInput(LocalizedStringResource.NeedHelp.activateAccountFirstNameInputPlaceholder, text: $firstName, errorMessage: firstNameError)
                        .onChange(of: firstName, { _, newValue in
                            validateFirstName(newValue)
                        })
                        .accessibilityIdentifier("firstNameField")
                }
                
                TextInput(LocalizedStringResource.NeedHelp.activateAccountCountryInputPlaceholder, text: .constant( LocalizedStringResource.Enrollment.enrollmentCountryInputValue.toString()))
                    .allowsHitTesting(false)
                    .focusable(false)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("countryField")
                
                Text(.NeedHelp.lookUpMemberInstructionsText)
                    .lineSpacing(1.0)
                    .fixedSize(horizontal: false, vertical: true)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .textStyle(.bodySmall)
                    .padding(.vertical)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("lookUpMemberText")
                
                PrimaryButton(.NeedHelp.lookUpMemberSubmitButtonLabel, type: .large, isLoading: ctaLoading) {
                    lookupMemberNumber()
                }
                .accessibilityIdentifier("submitButton")
            }
            .padding(.bottom, with: .demiXLarge)
            .background(.theme.background.content)
            
            VStack(alignment: .leading, spacing: 0) {
                Text(LocalizedStringResource.NeedHelp.needMoreHelpText)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("needMoreHelpText")
                CustomerSupportLinListItem()
                    .accessibilityIdentifier("helpButton")
                DataPrivacyCenterLinListItem()
                    .accessibilityIdentifier("privacyStatementButton")
            }
            .background(.theme.background.base)
            .padding(.vertical, with: .demiXLarge)
        }
        .appMargin()
        .scaffold(largeTitle: LocalizedStringResource.NeedHelp.lookUpMemberNumberTitle.toString())
        .background(.theme.background.base)
    }
    
    func lookupMemberNumber() {
        guard isEnabled else { return }
        Task {
            ctaLoading = true
            await handleError {
                var firstNameString: String = firstName
                var lastNameString: String = lastName
                if let translatedNames: (String?, String?) = try? await transliterateName() {
                    firstNameString = translatedNames.1 ?? firstName
                    lastNameString = translatedNames.0 ?? lastName
                }
                try await authEnvironment.lookupCustomerProfile(
                    email: email,
                    firstName: firstNameString,
                    lastName: lastNameString,
                    country: countryRegion)
                authEnvironment.dismissAuthView()
                let message: String = LocalizedStringResource.NeedHelp.lookUpMemberSuccessMessage(email).toString()
                showMessage(message)
            }
            ctaLoading = false
        }
    }
    
    @MainActor
    func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXLError.httpStatus {
            topErrorMessage = LocalizedStringResource.NeedHelp.lookUpMemberNotFoundMessage.toString()
        } catch UXLError.badServer {
            topErrorMessage = LocalizedStringResource.NeedHelp.lookUpMemberNotFoundMessage.toString()
        } catch {
            showError(nil)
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

#Preview {
    NavigationStack {
        LookUpMemberNumberScreen()
    }
    .previewLocale()
}
