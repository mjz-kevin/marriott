//
//  ActivateMyAccountScreen.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 12/19/24.
//

import SwiftUI
import CommonUI

enum ActivateAccountField: Hashable {
    case firstName
    case lastName
    case emailAddress
    case phoneNumber
    case memberNumber
}

struct ActivateMyAccountScreen: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.colorTheme) var colorTheme
    
    private var countryRegion: String = "CN"
    
    @State private var memberNumber: String = ""
    @State private var firstName: String = ""
    @State private var lastName: String = ""
    @State private var postalCode: String = ""
    @State private var ctaLoading: Bool = false
    @State private var topMessage: String = ""
    
    @FocusState private var focus: ActivateAccountField?
    @State private var firstNameError: String?
    @State private var lastNameError: String?
    @State private var memberNumberError: String?
    
    private var isEnabled: Bool {
        let isEnabled: Bool = !firstName.isBlank() && !lastName.isBlank() && !memberNumber.isBlank()
        if !isEnabled {
            validateLastName(lastName)
            validateFirstName(firstName)
            validateMemberNumber(value: memberNumber)
        } else {
            firstNameError = nil
            lastNameError = nil
            memberNumberError = nil
            
        }
        return isEnabled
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
    }
    
    func isInValidLength(for name: String) -> Bool {
        !name.containsChineseCharacters && name.count <= 1
    }
    
    func validateMemberNumber(value: String) {
        let digitalValue: String = value.filter({ $0.isNumber })
        memberNumberError = digitalValue.isBlank() ? LocalizedStringResource.NeedHelp.memberNumberError.toString() : nil
        memberNumber = digitalValue
    }
    
    var body: some View {
        VStack {
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(.NeedHelp.activateAccountStepsXOfYLabel("1", "2"))
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("activeAccountsStepsLabel")
                if !topMessage.isEmpty {
                    MessageInline(message: topMessage)
                        .safeAreaPadding(.leading, 0)
                        .frame(height: 100)
                }
                
                TextInput(.NeedHelp.activateAccountMemberNumberInputPlaceholder, text: $memberNumber, errorMessage: memberNumberError)
                    .textContentType(.familyName)
                    .focused($focus, equals: .memberNumber)
                    .onChange(of: memberNumber) { _, newValue in
                        validateMemberNumber(value: newValue)
                    }
                    .padding(.top, -.space.medium)
                    .accessibilityIdentifier("memberNumberField")
                
                VStack {
                    let memberText: LocalizedStringResource = .NeedHelp.activateAccountForgetMemberNumberLabel
                    let memberLink: LocalizedStringResource = .NeedHelp.activateAccountFindMemberNumberViaEmailLabel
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
                    TextInput(.NeedHelp.activateAccountLastNameInputPlaceholder, text: $lastName, errorMessage: lastNameError)
                        .textContentType(.familyName)
                        .focused($focus, equals: .lastName)
                        .onChange(of: lastName) { _, newValue in
                            validateLastName(newValue)
                        }
                        .accessibilityIdentifier("lastNameField")
                    TextInput(.NeedHelp.activateAccountFirstNameInputPlaceholder, text: $firstName, errorMessage: firstNameError)
                        .textContentType(.givenName)
                        .focused($focus, equals: .firstName)
                        .onChange(of: firstName) { _, newValue in
                            validateFirstName(newValue)
                        }
                        .accessibilityIdentifier("firstNameField")
                }
                .padding(.top, -.space.medium)
                
                
                /// Grayed out the region section for iOS dark launch
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(.NeedHelp.activateAccountCountryInputPlaceholder)
                        .accessibilityIdentifier("countryInputPlaceholder")
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                    Text(LocalizedStringResource.Enrollment.enrollmentCountryInputValue)
                        .textStyle(.formInputLarge)
                        .foregroundStyle(.theme.text.alternate)
                        .accessibilityIdentifier("countryInputValue")
                    colorTheme.borderColor.borderAlternate.colorValue.frame(height: 2)
                }
                
                PrimaryButton(.NeedHelp.activateAccountContinueButtonLabel, type: .large, isLoading: ctaLoading) {
                    activateAccount()
                }
                .accessibilityIdentifier("continueButton")
            }
            .padding(.bottom, .space.demiXLarge)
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
                Spacer()
            }
            .padding(.vertical, .space.demiXLarge)
        }
        .appMargin()
        .scaffold(largeTitle: LocalizedStringResource.NeedHelp.activateAccountTitle.toString())
        .background(.theme.background.base)
        .trackViewAnalytics(for: .onAppear) {
            UXLAnalytics.ActivateAccountModal.screenViewed
        }
    }
    
    private func activateAccount() {
        guard isEnabled else { return }
        Task {
            topMessage = ""
            ctaLoading = true
            await handleError {
                let model: ActivateAccountModel = try await authEnvironment.fetchCustomerActivationReadiness(
                    memberNumber: memberNumber,
                    firstName: firstName,
                    lastName: lastName,
                    countryCode: countryRegion)
                authEnvironment.navigationControl.push(SignInNavOptions.activateAccountEmailOrCode(model))
            }
            ctaLoading = false
        }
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
    
    @MainActor
    private func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXLError.httpStatus( _, let message) {
            topMessage = message ?? ""
        } catch UXLError.badServer(let message) {
            showError(message)
        } catch UXLError.needLogin(let message) {
            showError(message, needLogin: true)
        } catch UXLError.invalidNumber(let message) {
            topMessage = message
        } catch {
            showError(nil)
        }
    }
    
    private func showError(_ message: String?, needLogin: Bool = false) {
        var action: [MessageSnackbar.Action] = [.dismiss]
        if needLogin {
            action.insert(.button(title: LocalizedStringResource.SignIn.signInButtonLabel.toString(), action: {
                authEnvironment.dismissAuthView()
            }), at: 0)
        }
        snackbar.show(message: message ?? LocalizedStringResource.Enrollment.enrollmentJoinApiError.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: action)
    }
}

#Preview {
    NavigationStack {
        ActivateMyAccountScreen()
    }
    .previewLocale()
}
