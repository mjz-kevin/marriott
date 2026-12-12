//
//  PasswordValidatorViewModel.swift
//  CommonUI
//
//  Created by Bain Kennedy on 12/6/24.
//

import SwiftUI
import CommonUI
import Common

enum ValidationState {
    case unchecked
    case pass
    case fail
}

@Observable
class PasswordValidatorViewModel {
    var password: String = "" {
        didSet {
            validatePassword()
        }
    }
    
    var validationRuleStates: [ValidationRuleState] = []
    var confirmPassword: String = ""
    
    init(passwordRules: [PasswordRule]) {
        self.validationRuleStates = passwordRules.map {
            ValidationRuleState(passwordRule: $0)
        }
    }
    
    var isPasswordValid: Bool {
        validationRuleStates.allSatisfy { $0.passwordRule.isValid(password: password)}
    }
    
    var passwordsMatch: ValidationState {
        guard !confirmPassword.isEmpty else { return .unchecked }
        return password == confirmPassword ? .pass : .fail
    }
    
    private func validatePassword() {
        for index in validationRuleStates.indices {
            _ = validationRuleStates[index].checkRule(password)
        }
    }
}

struct ValidationRuleView: View {
    @Environment(\.colorTheme) var colorTheme
    
    var text: String
    var ruleState: ValidationRuleState
    
    var body: some View {
        HStack(alignment: .top) {
            validationView
                .foregroundStyle(mainColor)
            Text(ruleState.passwordRule.description)
                .accessibilityIdentifier("\(ruleState.passwordRule.id)")
        }
        .textStyle(.bodySmall)
    }
    
    var mainColor: Color {
        switch ruleState.state {
        case .unchecked: return colorTheme.textColor.defaultText.colorValue
        case .pass: return ColorPaletteToken.Supplemental.alert30.colorValue
        case .fail: return colorTheme.textColor.errorText.colorValue
        }
    }

    @ViewBuilder
    var validationView: some View {
        switch ruleState.state {
        case .unchecked:
            Text("•")
                .frame(width: 16, height: 16)
                .accessibilityIdentifier("uncheckedIcon")
        case .pass:
            Image(icon: .system(type: .check))
                .resizable()
                .frame(width: 16, height: 16)
                .foregroundStyle(colorTheme.textColor.successText.colorValue)
                .accessibilityIdentifier("checkIcon")
        case .fail:
            Image(icon: .system(type: .cancel))
                .resizable()
                .frame(width: 16, height: 16)
                .accessibilityIdentifier("xIcon")
        }
        
    }
}


struct ValidationRuleState: Identifiable {
    let passwordRule: PasswordRule
    var id: String {
        passwordRule.id
    }
    var state: ValidationState = .unchecked
    
    mutating func checkRule(_ text: String) -> Bool {
        guard !text.isEmpty else {
            state = .unchecked
            return false
        }
        
        if passwordRule.isValid(password: text) {
            state = .pass
            return true
        } else {
            state = .fail
            return false
        }
    }
}

#Preview {
    @Previewable @Environment(\.colorTheme) var colorTheme
    @Previewable @State var loadedFonts = false
    @Previewable @Bindable var model = PasswordValidatorViewModel(
        passwordRules: [
            PasswordRule(id: "character.requirement.form.text", description: "密码应为 8 至 20 个字符", regex: "^.{8,20}$"),
            PasswordRule(id: "lower.case.required.form.text", description: "密码中应包含小写字母", regex: "^(?=.*[a-z]).*$"),
            PasswordRule(id: "upper.case.required.form.text", description: "密码中应包含大写字母", regex: "^(?=.*[A-Z]).*$"),
            PasswordRule(id: "number.special.character.required.form.text", description: "密码中应包含数字或可接受的字符，如 $ ! # & @ ? % = _ -", regex: "^(?=.*[0-9$!#&@?%=_-])[A-Za-z0-9$!#&@?%=_-]*$")
        ]
    )
    
    VStack(alignment: .leading, space: .spaceSmall) {
        TextInput("Password", text: $model.password)
        if loadedFonts {
            Text("Password should include: ")
                .textStyle(.bodySmall)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                .padding(.bottom, 6)
            ForEach(model.validationRuleStates, id: \.id) { ruleState in
                ValidationRuleView(text: model.password, ruleState: ruleState)
            }
        }
        
    }
    .safeAreaPadding(40)
    .task {
        withAnimation {
            Font.registerMarriottFonts()
            loadedFonts = true
        }
    }
}

