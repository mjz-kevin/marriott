//
//  ButtonTextInput.swift
//  CommonUI
//
//  Created by Bain Kennedy on 12/9/24.
//

import SwiftUI


/// Definition: A button text input triggers a new screen or modal for additional selections instead of showing a keyboard or dropdown. Unlike regular fields, it functions like a button and doesn’t generate field-specific errors.
struct ButtonTextInput: View {
    @Environment(\.colorTheme) var colorTheme

    var icon: Icon? = .hospitality(type: .location)
    
    var label: String?
    
    var body: some View {
        HStack(spacing: 8) {
            if let icon {
                Image(icon: icon)
                    .resizable()
                    .frame(width: 16, height: 16)
            }
            Text("Enter Text Here")
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
            Spacer()
        }
        .textStyle(.bodySmall)
        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
        .overlay(alignment: .trailing) {
            if let label {
                Text(label)
                    .textStyle(.bodyExtraSmall)
                    .padding(with: .spaceMedium)
                    .background(colorTheme.backgroundColor.actionTertiary.colorValue)
                    .clipShape(RoundedRectangle(cornerRadius: 8))
                    
            }
        }
        .padding([.vertical, .trailing], 12)
        .padding(.leading, 16)
        .frame(maxWidth: .infinity)
        .background(colorTheme.backgroundColor.cardBackground.colorValue)
        .border(color: colorTheme.borderColor.borderDefault.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusMedium)
        
    }
}

#Preview {
    @Previewable @State var fontsLoaded: Bool = false
    
    VStack(alignment: .leading) {
        if fontsLoaded {
            ButtonTextInput()
            ButtonTextInput(label: "1 Night")
        }
    }
    .safeAreaPadding()
    .task {
        Font.registerMarriottFonts()
        fontsLoaded = true
    }
}
