//
//  BonvoyTextFieldStyle.swift
//  Common
//
//  Created by Bain Kennedy on 12/5/24.
//

import SwiftUI

public struct TextInput: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isEnabled) var isEnabled
    
    var title: LocalizedStringResource
    var placeholder: LocalizedStringResource?
    @Binding var text: String
    
    var isSecured: Bool = false
    
    @State private var focused: Bool = false
    @State private var showPassword: Bool = false
    @State private var showClear: Bool = false
    @FocusState private var isFocused: Bool
    
    var errorMessage: String?
    
    public init(_ title: LocalizedStringResource, placeholder: LocalizedStringResource? = nil, text: Binding<String>, isSecured: Bool = false, errorMessage: String? = nil) {
        self.title = title
        self.placeholder = placeholder
        self._text = text
        self.isSecured = isSecured
        self.errorMessage = errorMessage
    }
    
    var titleToShow: LocalizedStringResource {
        if isFocused || !text.isEmpty || placeholder != nil {
            return title
        } else {
            return LocalizedStringResource(stringLiteral: "")
        }
    }
    
    public var body: some View {
        InputWrapper(title: titleToShow, input: {
            HStack(space: .spaceMedium) {
                textField
                    .focused($isFocused)
                    .tint(colorTheme.iconColor.iconDecorative.colorValue)
                textFieldActionButton
                    .accessibilityElement(children: .contain)
            }
        }, errorMessage: errorMessage)
        .onChange(of: isFocused) { _, newValue in
            withAnimation {
                self.focused = newValue
            }
        }
        .onChange(of: text) { oldValue, newValue in
            showClear = !newValue.isEmpty
        }
        .onTapGesture {
            isFocused = true
        }
    }
    
    
    var borderColor: Color {
        guard isEnabled else { return Color.white.opacity(0.0) }
        
        if errorMessage != nil {
            return colorTheme.borderColor.messageBorderError.colorValue
        } else {
            return focused ? colorTheme.backgroundColor.actionBackground.colorValue : colorTheme.borderColor.borderAlternate.colorValue
        }
    }
    
    @ViewBuilder
    var textField: some View {
        Group {
            if isSecured && !showPassword {
                SecureField(placeholderStringInTextField, text: $text.animation())
                    .accessibilityIdentifier("secureTextField")
            } else {
                TextField(placeholderStringInTextField, text: $text.animation())
                    .accessibilityIdentifier("textField")
            }
        }
        .autocorrectionDisabled()
    }
    
    @ViewBuilder
    var textFieldActionButton: some View {
        if isSecured {
            Button {
                withAnimation {
                    showPassword.toggle()
                }
            } label: {
                Image(icon: .system(type: self.showPassword ? .visability_off : .visability))
                    .resizable()
                    .frame(width: 24, height: 24)
                    .tint(colorTheme.textColor.defaultText.colorValue)
            }
            .transition(.scale)
            .accessibilityIdentifier("showPasswordButton")

        } else if showClear, focused {
            Button {
                withAnimation {
                    text = ""
                }
            } label: {
                Image(icon: .system(type: .cancel))
                    .resizable()
                    .frame(width: 16, height: 16)
                    .tint(colorTheme.iconColor.iconAlt.colorValue)
            }
            .transition(.scale)
            .accessibilityIdentifier("clearTextButton")
        }
    }
    
    var placeholderStringInTextField: String {
        if let placeholder {
            return String(localized: placeholder)
        } else {
            return focused ? "": String(localized: title)
        }
    }
}




#Preview {
    @Previewable @State var text1: String = ""
    @Previewable @State var textDisabled: String = "Disabled Value"
    @Previewable @State var text2: String = "Sample Text"
    @Previewable @State var text3: String = "Password"
    
    VStack {
        HStack {
            TextInput("Form Input", text: $text1)
        }
        TextInput("Form Input", placeholder: "Placehoder Text", text: $text1)
        TextInput("Disabled Input", text: $textDisabled)
            .disabled(true)
        TextInput("My TextField 2", text: $text2)
        TextInput("My TextField 3", text: $text2, isSecured: true)
        TextInput("My TextField 4", text: $text2, isSecured: true, errorMessage: "Passwords do not match")
    }
    .safeAreaPadding(.horizontal)
    .previewLocale()
    
}
