//
//  InputWrapper.swift
//  CommonUI
//
//  Created by Bain Kennedy on 5/30/25.
//
import SwiftUI

/// This wrapper is used to make the layout of Input Form elements be universalized.
public struct InputWrapper<Input: View>: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isEnabled) var isEnabled
    
    var title: LocalizedStringResource
    var input: () -> Input
    var errorMessage: String?

    @State var borderWidth: CGFloat = 2
    @FocusState var isFocused: Bool

    public init(title: LocalizedStringResource, input: @escaping () -> Input, errorMessage: String? = nil) {
        self.title = title
        self.input = input
        self.errorMessage = errorMessage
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            VStack(alignment: .leading) {
                Text(title)
                    .textCase(.uppercase)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("inputPlaceHolder")
                
                input()
                    .textStyle(.formInputLarge)
                    .frame(maxWidth: .infinity)
                    .focused($isFocused)
                
            }
            .frame(height: 60)
            .border(width: borderWidth, edges:  [.bottom], color: borderColor)
            .onChange(of: isFocused) { oldValue, newValue in
                borderWidth = newValue ? 3 : 2
            }
                
            HStack(space: .spaceSmall) {
                Image(systemName: "exclamationmark.circle")
                    .accessibilityIdentifier("inputErrorIcon")
                    .opacity(errorMessage?.nilIfEmpty == nil ? 0 : 1)
                
                Text(errorMessage ?? "")
                    .lineLimit(1, reservesSpace: true)
                    .accessibilityIdentifier("inputErrorMessage")
            }
            .textStyle(.bodyExtraSmall)
            .foregroundStyle(.theme.text.error)
        }
        
    }
    
    var borderColor: Color {
        if errorMessage != nil {
            return colorTheme.borderColor.messageBorderError.colorValue
        } else if isFocused {
            return colorTheme.backgroundColor.actionBackground.colorValue
        } else if isEnabled {
            return colorTheme.borderColor.borderAlternate.colorValue
        } else {
            return .clear
        }
    }
}

#Preview("Input Wrapper") {
    @Previewable @State var textInput = ""
    HStack {
        InputWrapper(title: "Placeholder", input: {
            TextField("Placeholder", text: $textInput)
        }, errorMessage: "Sample Here")
        InputWrapper(title: " ", input: {
            TextField("Placeholder", text: $textInput)
        }, errorMessage: nil)
    }
    .safeAreaPadding()
    .previewLocale()
}


