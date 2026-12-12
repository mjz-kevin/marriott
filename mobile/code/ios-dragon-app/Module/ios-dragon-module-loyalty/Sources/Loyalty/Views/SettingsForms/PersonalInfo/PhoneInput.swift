//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 7/25/25.
//

import SwiftUI
import CommonUI

struct PhoneInput: View {
    @Environment(\.colorTheme) var colorTheme
    
    var title: LocalizedStringResource
    var countryCode: String
    @Binding var phoneNumber: String
    var errorMessage: String?
    
    var text: Binding<String>  {
        Binding(
            get: { phoneNumber },
            set: { phoneNumber = $0 }
        )
    }
    
    init(_ title: LocalizedStringResource, phoneNumber: Binding<String>, countryCode: String = "+86", errorMessage: String? = nil) {
        self.title = title
        self.countryCode = countryCode
        self._phoneNumber = phoneNumber
        self.errorMessage = errorMessage
    }
    
    var body: some View {
        InputWrapper(title: title, input: {
            HStack(space: .spaceMedium) {
                Text(countryCode)
                    .textStyle(.formInputLarge)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("countryCode")
                TextField("", text: text)
                    .autocorrectionDisabled()
                    .tint(colorTheme.iconColor.iconDecorative.colorValue)
                    .accessibilityIdentifier("phoneInput")
            }
        }, errorMessage: errorMessage)
        .onChange(of: text.wrappedValue) { newValue, _ in
            if text.wrappedValue != newValue {
                phoneNumber = formattedPhone
            }
        }
    }
    
    var formattedPhone: String {
        let digits = text.wrappedValue.filter { $0.isNumber }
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

#Preview(traits: .english, .loyalty) {
    @Previewable @State var phoneNumber: String = "13204074979"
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
    }
    .appMargin()
}
