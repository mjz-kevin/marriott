//
//  PhoneInput.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 8/15/25.
//

import SwiftUI

public struct PhoneInput: View {
    @Environment(\.colorTheme) var colorTheme
    
    var title: LocalizedStringResource
    var countryCode: String
    @Binding var phoneNumber: String
    var errorMessage: String?
    
    @State var text: String = ""
    
    public init(_ title: LocalizedStringResource, phoneNumber: Binding<String>, countryCode: String = "+86", errorMessage: String? = nil) {
        self.title = title
        self.countryCode = countryCode
        self._phoneNumber = phoneNumber
        self.errorMessage = errorMessage
        self.text = text
    }
    
    public var body: some View {
        InputWrapper(title: title, input: {
            HStack(space: .spaceMedium) {
                Text(countryCode)
                    .textStyle(.formInputLarge)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("countryCode")
                TextField("", text: $text.animation())
                    .autocorrectionDisabled()
                    .tint(colorTheme.iconColor.iconDecorative.colorValue)
                    .accessibilityIdentifier("phoneNumberInputField")
            }
        }, errorMessage: errorMessage)
        .onChange(of: text) { newValue, _ in
            if text != newValue {
                text = formattedPhone
                phoneNumber = formattedPhone
            }
        }
        .onChange(of: phoneNumber) { _, newValue in
            if newValue == text {
                return
            }
            text = newValue
        }
    }
    
    var formattedPhone: String {
        let digits = text.filter { $0.isNumber }
        let prefixCount = digits.count == 8 || digits.count == 12 ? 4 : 3
        let prefix = digits.prefix(prefixCount)
        let middle = digits.dropFirst(prefixCount).prefix(4)
        let suffix = digits.dropFirst(prefixCount + 4).prefix(4)

        var parts: [String] = []
        if !prefix.isEmpty { parts.append(String(prefix)) }
        if !middle.isEmpty { parts.append(String(middle)) }
        if !suffix.isEmpty { parts.append(String(suffix)) }

        return parts.joined(separator: " ")
    }
}

#Preview {
    @Previewable @State var phoneNumber: String = ""
    VStack {
        PhoneInput(
            "Phone Number",
            phoneNumber: $phoneNumber
        )
        PhoneInput(
            "Phone Number",
            phoneNumber: $phoneNumber,
            errorMessage: "Invalid phone number"
        )
    }.previewFontLoading()
}
