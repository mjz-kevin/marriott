//
//  MessageInline.swift
//  CommonUI
//
//  Created by Bain Kennedy on 2/10/25.
//

import SwiftUI


public extension EnvironmentValues {
    @Entry var messageInlineStyle: MessageInline.Style = .default
}

extension MessageInline.Style {
    public nonisolated(unsafe) static let `default`: MessageInline.Style = MessageInline.Style(
        textColor: \.textColor.errorText.colorValue,
        iconColor: \.textColor.errorText.colorValue,
        borderColor: \.borderColor.messageBorderError.colorValue,
        borderStyle: .borderStyleSolid,
        borderWidth: .borderWidthThin,
        borderRadius: .borderRadiusCardDefault
    )
}

extension MessageInline.Style {
    public nonisolated(unsafe) static let attention: MessageInline.Style = MessageInline.Style(
        textColor: \.textColor.defaultText.colorValue,
        iconColor: \.textColor.attentionText.colorValue,
        borderColor: \.textColor.attentionText.colorValue,
        borderStyle: .borderStyleSolid,
        borderWidth: .borderWidthThin,
        borderRadius: .borderRadiusCardDefault
    )
}

extension MessageInline.Style {
    public nonisolated(unsafe) static let informative: MessageInline.Style = MessageInline.Style(
        textColor: \.textColor.defaultText.colorValue,
        iconColor: \.textColor.defaultText.colorValue,
        borderColor: \.borderColor.borderDefault.colorValue,
        borderStyle: .borderStyleSolid,
        borderWidth: .borderWidthThin,
        borderRadius: .borderRadiusCardDefault
    )
}

public struct MessageInline: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.messageInlineStyle) var style
    
    var message: String
    
    var iconColor: Color {
        style.iconColor(colorTheme)
    }
    
    var textColor: Color {
        style.textColor(colorTheme)
    }
    
    var borderColor: Color {
        style.borderColor(colorTheme)
    }
    
    public init(message: String) {
        self.message = message
    }
    
    public var body: some View {
        HStack(alignment: .top, spacing: SpaceToken.spaceLarge.size) {
            Image(icon: .system(type: .information))
                .resizable()
                .foregroundStyle(iconColor)
                .frame(width: 16, height: 16)
            Text(message)
        }
        .textStyle(.bodyExtraSmall)
        .foregroundStyle(textColor)
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .topLeading)
        .border(
            color: borderColor,
            borderStyle: style.borderStyle,
            borderWidth: style.borderWidth,
            borderRadius: style.borderRadius
        )
    }
}


extension MessageInline {
    public struct Style {
        let textColor: (Theme) -> Color
        let iconColor: (Theme) -> Color
        let borderColor: (Theme) -> Color
        let borderStyle: BorderStyleModifier.BorderStyle
        let borderWidth: BorderStyleModifier.BorderWidth
        let borderRadius: BorderStyleModifier.BorderRadius
        
        public init(
            textColor: @escaping (Theme) -> Color,
            iconColor: @escaping (Theme) -> Color,
            borderColor: @escaping (Theme) -> Color,
            borderStyle: BorderStyleModifier.BorderStyle,
            borderWidth: BorderStyleModifier.BorderWidth,
            borderRadius: BorderStyleModifier.BorderRadius
        ) {
            self.textColor = textColor
            self.iconColor = iconColor
            self.borderColor = borderColor
            self.borderStyle = borderStyle
            self.borderWidth = borderWidth
            self.borderRadius = borderRadius
        }
    }
}


#Preview {
    VStack {
        MessageInline(message: "Please use Roman characters only.")
        MessageInline(message: "To continue, please accept all required consents below.")
    }
    .safeAreaPadding(40)
    .previewLocale()
}
