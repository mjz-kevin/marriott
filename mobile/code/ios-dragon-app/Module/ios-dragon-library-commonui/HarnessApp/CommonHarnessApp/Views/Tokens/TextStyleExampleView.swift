//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 10/14/24.
//

import SwiftUI
import CommonUI

struct TextStyleExampleView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 4) {
                ForEach(TextStyleModifier.Style.allCases, id: \.self) { style in
                    Text(style.name)
                        .textStyle(style)
                }
                
                Spacer()
            }
            .padding()
        }
    }
}

#Preview {
    struct PreviewView: View {
        init () {
            Font.registerMarriottFonts()
        }
        
        var body: some View {
            TextStyleExampleView()
        }
    }
    
    return PreviewView()
}

// MARK: - Text Style Name Extension
fileprivate extension TextStyleModifier.Style {
    var name: String {
        switch self {
        case .titleSmall:
            return "Title Small"
        case .subtitleSmall:
            return "Subtitle Small"
        case .subtitleMedium:
            return "Subtitle Medium"
        case .subtitleLarge:
            return "Subtitle Large"
        case .subtitleExtraLarge:
            return "Subtitle Extra Large"
        case .bodyXXSmall:
            return "Body XXSmall"
        case .bodyExtraSmall:
            return "Body Extra Small"
        case .bodySmall:
            return "Body Small"
        case .bodySmallUnderline:
            return "Body Small Underline"
        case .bodyMedium:
            return "Body Medium"
        case .bodyMediumUnderline:
            return "Body Medium Underline"
        case .bodyLarge:
            return "Body Large"
        case .labelExtraSmall:
            return "Label Extra Small"
        case .labelSmall:
            return "Label Small"
        case .overline:
            return "Overline"
        case .formLabel:
            return "Form Label"
        case .formInputLarge:
            return "Form Input Large"
        case .formInputExtraLarge:
            return "Form Input Extra Large"
        case .formHintLarge:
            return "Form Hint Large"
        case .formHintExtraLarge:
            return "Form Hint Extra Large"
        case .errorExtraSmall:
            return "Error Extra Small"
        case .errorSmall:
            return "Error Small"
        case .attentionExtraSmall:
            return "Attention Extra Small"
        case .attentionSmall:
            return "Attention Small"
        case .buttonSmall:
            return "Button Small"
        case .buttonMedium:
            return "Button Medium"
        case .buttonLarge:
            return "Button Large"
        case .buttonNavBar:
            return "Button Nav Bar"
        case .numericExtraSmall:
            return "Numeric Extra Small"
        case .numericSmall:
            return "Numeric Small"
        case .numericMedium:
            return "Numeric Medium"
        case .numericLarge:
            return "Numeric Large"
        case .priceActive:
            return "Price Active"
        case .priceSmall:
            return "Price Small"
        case .priceCurrencyActive:
            return "Price Currency Active"
        case .priceCurrencySmall:
            return "Price Currency Small"
        case .priceCurrencyActiveCN:
            return "Price Currency Active CN"
        case .priceCurrencySmallCN:
            return "Price Currency Small CN"
        case .priceSavingsExtraLarge:
            return "Price Savings Extra Large"
        case .priceSavingsSmall:
            return "Price Savings Small"
        case .priceSavingsMedium:
            return "Price Savings Medium"
        case .priceSavingsLarge:
            return "Price Savings Large"
        }
    }
}
