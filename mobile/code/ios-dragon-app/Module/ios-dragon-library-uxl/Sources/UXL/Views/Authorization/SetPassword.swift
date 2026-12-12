//
//  BonvoyPasswordInputField.swift
//  CommonUI
//
//  Created by Bain Kennedy on 12/6/24.
//

import SwiftUI
import CommonUI

public enum PasswordField: Hashable {
    case password
    case confirmPassword
}

public struct SetPassword: View {
    @Environment(\.appConfig) var appConfig
    
    @Binding var validatedPassword: String?
    @FocusState.Binding var focusedField: PasswordField?
    var validateConfirmPassword: Bool
    var passwordPlaceholder: LocalizedStringResource?
    
    public init(
        value: Binding<String?>,
        passwordFocus: FocusState<PasswordField?>.Binding,
        validateConfirmPassword: Bool = false,
        passwordPlaceholder: LocalizedStringResource? = nil
    ) {
        self._validatedPassword = value
        self._focusedField = passwordFocus
        self.validateConfirmPassword = validateConfirmPassword
        self.passwordPlaceholder = passwordPlaceholder
    }
    
    public var body: some View {
        SetPasswordContent(
            value: $validatedPassword,
            model: PasswordValidatorViewModel(
                passwordRules: appConfig.passwordRules(for: .signup, locale: "zh")
            ),
            passwordFocus: $focusedField,
            validateConfirmPassword: validateConfirmPassword,
            passwordPlaceholder: passwordPlaceholder
        )
    }
}

struct SetPasswordContent: View {
    @Environment(\.colorTheme) var colorTheme
   
    @Binding var validatedPassword: String?
    @State var model: PasswordValidatorViewModel
    @FocusState.Binding var focusedField: PasswordField?
    var validateConfirmPassword: Bool
    var passwordPlaceholder: LocalizedStringResource
    
    init(
        value: Binding<String?>,
        model: PasswordValidatorViewModel,
        passwordFocus: FocusState<PasswordField?>.Binding,
        validateConfirmPassword: Bool = false,
        passwordPlaceholder: LocalizedStringResource? = nil
    ) {
        self.model = model
        self._validatedPassword = value
        self.model = model
        self._focusedField = passwordFocus
        self.validateConfirmPassword = validateConfirmPassword
        self.passwordPlaceholder = passwordPlaceholder ?? .SetPassword.passwordInputPlaceholder
    }
    
    public var body: some View {
        VStack {
            TextInput(passwordPlaceholder, text: $model.password, isSecured: true )
                .focused($focusedField, equals: .password)
                .accessibilityIdentifier("passwordField")
            if !model.password.isEmpty || focusedField != nil {
                VStack(alignment: .leading, space: .spaceSmall) {
                    Text(.SetPassword.passwordTitle)
                        .textStyle(.bodySmall)
                        .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                        .padding(.bottom, 6)
                        .accessibilityIdentifier("passwordRuleText")
                    
                    ForEach(model.validationRuleStates, id: \.id) { ruleState in
                        ValidationRuleView(text: model.password, ruleState: ruleState)
                    }
                }
                .transition(.opacity.combined(with: .scale))
            }
            TextInput(.SetPassword.confirmPasswordInputPlaceholder, text: $model.confirmPassword, isSecured: true, errorMessage: passwordsDoNotMatchMessage)
                .focused($focusedField, equals: .confirmPassword)
                .accessibilityIdentifier("confirmPassword")
        }
        .onChange(of: model.password) {
            UXLUtility.log("Check Password")
            if model.passwordsMatch == .pass {
                UXLUtility.log("Password is good")
                self.validatedPassword = String(model.password)
            } else {
                self.validatedPassword = nil
            }
        }
        .onChange(of: model.confirmPassword) {
            UXLUtility.log("Check confirm Password")
            if model.passwordsMatch == .pass {
                UXLUtility.log("Password is good")
                self.validatedPassword = String(model.password)
            } else {
                self.validatedPassword = nil
            }
        }
    }
    
    var passwordsDoNotMatchMessage: String? {
        if model.password.isEmpty && model.confirmPassword.isEmpty && validateConfirmPassword {
            return LocalizedStringResource.SetPassword.emptyPasswordsText.toString()
        } else if model.confirmPassword.isEmpty && validateConfirmPassword {
            return LocalizedStringResource.SetPassword.mismatchedPasswordsText.toString()
        } else if case .fail = model.passwordsMatch {
            return LocalizedStringResource.SetPassword.mismatchedPasswordsText.toString()
        } else {
            return nil
        }
    }
}

#Preview {
    
    @Previewable @State var validatedPassword: String?
    @Previewable @FocusState var passwordField: PasswordField?
    VStack {
        SetPassword(value: $validatedPassword, passwordFocus: $passwordField)
        Spacer()
        
        if let validatedPassword {
            Text("Validated Password: \(validatedPassword)")
        }
    }
    .safeAreaPadding()
}

#Preview {
    @Previewable @State var validatedPassword: String?
    @Previewable @FocusState var passwordField: PasswordField?
    VStack {
        SetPassword(value: $validatedPassword,
                    passwordFocus: $passwordField)
        Spacer()
        
        if let validatedPassword {
            Text("Validated Password: \(validatedPassword)")
        }
    }
    .safeAreaPadding()
}


