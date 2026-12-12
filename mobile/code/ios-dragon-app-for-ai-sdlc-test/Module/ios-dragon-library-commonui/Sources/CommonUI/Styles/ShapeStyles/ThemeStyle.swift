//
//  ThemeStyle.swift
//  CommonUI
//
//  Created by Paul Kim on 4/1/25.
//

import SwiftUI

public protocol ThemeStyleBridgeable: Sendable {
    func resolve(in theme: Theme) -> any ShapeStyle
}


public struct ThemeStyle: ShapeStyle {
    private let token: any ThemeStyleBridgeable
    
    public init(token: any ThemeStyleBridgeable) {
        self.token = token
    }

    public func resolve(in environment: EnvironmentValues) -> some ShapeStyle {
        let theme = environment.colorTheme
        return AnyShapeStyle(token.resolve(in: theme))
    }
}


extension ThemeStyle: View {
    public var body: some View {
        Rectangle().fill(self)
    }
}


public extension ThemeStyle {

    static var text: Text.Type { Text.self }
    static var background: Background.Type { Background.self }
    static var icon: Icon.Type { Icon.self }
    static var uiElement: UIElement.Type { UIElement.self }
    static var border: Border.Type { Border.self }
    static var solidOverlay: SolidOverlay.Type { SolidOverlay.self }
    static var errorAttentionSuccess: ErrorAttentionSuccess.Type { ErrorAttentionSuccess.self }
    static var loyaltyGradient: LoyaltyGradient.Type { LoyaltyGradient.self }
    static var gradientOverlay: GradientOverlay.Type { GradientOverlay.self }
    
    enum Text {
        public static var `default`: ThemeStyle { .init(token: ThemeStyleToken.Text.default) }
        public static var defaultInverse: ThemeStyle { .init(token: ThemeStyleToken.Text.defaultInverse) }
        public static var defaultReverse: ThemeStyle { .init(token: ThemeStyleToken.Text.defaultReverse) }
        public static var alternate: ThemeStyle { .init(token: ThemeStyleToken.Text.alternate) }
        public static var alternateInverse: ThemeStyle { .init(token: ThemeStyleToken.Text.alternateInverse) }
        public static var error: ThemeStyle { .init(token: ThemeStyleToken.Text.error) }
        public static var attention: ThemeStyle { .init(token: ThemeStyleToken.Text.attention) }
        public static var success: ThemeStyle { .init(token: ThemeStyleToken.Text.success) }
        public static var navDisabled: ThemeStyle { .init(token: ThemeStyleToken.Text.navDisabled) }
        public static var toastButton: ThemeStyle { .init(token: ThemeStyleToken.Text.toastButton) }
    }

    enum Background {
        public static var base: ThemeStyle { .init(token: ThemeStyleToken.Background.base) }
        public static var baseInverse: ThemeStyle { .init(token: ThemeStyleToken.Background.baseInverse) }
        public static var clear: ThemeStyle { .init(token: ThemeStyleToken.Background.clear) }  
        public static var content: ThemeStyle { .init(token: ThemeStyleToken.Background.content) }
        public static var contentInverse: ThemeStyle { .init(token: ThemeStyleToken.Background.contentInverse) }
        public static var card: ThemeStyle { .init(token: ThemeStyleToken.Background.card) }
        public static var nav: ThemeStyle { .init(token: ThemeStyleToken.Background.nav) }
        public static var header: ThemeStyle { .init(token: ThemeStyleToken.Background.header) }
        public static var headerInverse: ThemeStyle { .init(token: ThemeStyleToken.Background.headerInverse) }
        public static var action: ThemeStyle { .init(token: ThemeStyleToken.Background.action) }
        public static var actionInverse: ThemeStyle { .init(token: ThemeStyleToken.Background.actionInverse) }
        public static var actionReverse: ThemeStyle { .init(token: ThemeStyleToken.Background.actionReverse) }
        public static var actionSecondary: ThemeStyle { .init(token: ThemeStyleToken.Background.actionSecondary) }
        public static var actionTertiary: ThemeStyle { .init(token: ThemeStyleToken.Background.actionTertiary) }
        public static var actionDisabled: ThemeStyle { .init(token: ThemeStyleToken.Background.actionDisabled) }
        public static var message: ThemeStyle { .init(token: ThemeStyleToken.Background.message) }
        public static var messageError: ThemeStyle { .init(token: ThemeStyleToken.Background.messageError) }
        public static var bonvoyWhite: ThemeStyle {
            .init(token: ThemeStyleToken.Background.bonvoyWhite)
        }
    }
    
    enum Icon {
        public static var `default`: ThemeStyle { .init(token: ThemeStyleToken.Icon.default) }
        public static var defaultInverse: ThemeStyle { .init(token: ThemeStyleToken.Icon.defaultInverse) }
        public static var alternate: ThemeStyle { .init(token: ThemeStyleToken.Icon.alternate) }
        public static var alternateInverse: ThemeStyle { .init(token: ThemeStyleToken.Icon.alternateInverse) }
        public static var decorative: ThemeStyle { .init(token: ThemeStyleToken.Icon.decorative) }
        public static var decorativeInverse: ThemeStyle { .init(token: ThemeStyleToken.Icon.decorativeInverse) }
        public static var action: ThemeStyle { .init(token: ThemeStyleToken.Icon.action) }
        public static var actionInverse: ThemeStyle { .init(token: ThemeStyleToken.Icon.actionInverse) }
        public static var actionAlternate: ThemeStyle { .init(token: ThemeStyleToken.Icon.actionAlternate) }
        public static var actionAlternateInverse: ThemeStyle { .init(token: ThemeStyleToken.Icon.actionAlternateInverse) }
        public static var actionSuccess: ThemeStyle { .init(token: ThemeStyleToken.Icon.actionSuccess) }
        public static var actionSuccessInverse: ThemeStyle { .init(token: ThemeStyleToken.Icon.actionSuccessInverse) }
        public static var disabled: ThemeStyle { .init(token: ThemeStyleToken.Icon.disabled) }
        public static var disabledInverse: ThemeStyle { .init(token: ThemeStyleToken.Icon.disabledInverse) }
        public static var basic: ThemeStyle { .init(token: ThemeStyleToken.Icon.basic) }
        public static var silver: ThemeStyle { .init(token: ThemeStyleToken.Icon.silver) }
        public static var gold: ThemeStyle { .init(token: ThemeStyleToken.Icon.gold) }
        public static var platinum: ThemeStyle { .init(token: ThemeStyleToken.Icon.platinum) }
        public static var titanium: ThemeStyle { .init(token: ThemeStyleToken.Icon.titanium) }
        public static var ambassador: ThemeStyle { .init(token: ThemeStyleToken.Icon.ambassador) }
    }
    
    enum UIElement {
        public static var separator: ThemeStyle { .init(token: ThemeStyleToken.UIElement.separator) }
        public static var separatorInverse: ThemeStyle { .init(token: ThemeStyleToken.UIElement.separatorInverse) }
        public static var divider: ThemeStyle { .init(token: ThemeStyleToken.UIElement.divider) }
        public static var dividerInverse: ThemeStyle { .init(token: ThemeStyleToken.UIElement.dividerInverse) }
        public static var knob: ThemeStyle { .init(token: ThemeStyleToken.UIElement.knob) }
        public static var knobInverse: ThemeStyle { .init(token: ThemeStyleToken.UIElement.knobInverse) }
        public static var switchTrackOn: ThemeStyle { .init(token: ThemeStyleToken.UIElement.switchTrackOn) }
        public static var switchTrackOff: ThemeStyle { .init(token: ThemeStyleToken.UIElement.switchTrackOff) }
        public static var textField: ThemeStyle { .init(token: ThemeStyleToken.UIElement.textField) }
        public static var textFieldInverse: ThemeStyle { .init(token: ThemeStyleToken.UIElement.textFieldInverse) }
        public static var badgeIndicator: ThemeStyle { .init(token: ThemeStyleToken.UIElement.badgeIndicator) }
    }
    
    enum Border {
        public static var `default`: ThemeStyle { .init(token: ThemeStyleToken.Border.default) }
        public static var alternate: ThemeStyle { .init(token: ThemeStyleToken.Border.alternate) }
        public static var card: ThemeStyle { .init(token: ThemeStyleToken.Border.card) }
        public static var cardTransparent: ThemeStyle { .init(token: ThemeStyleToken.Border.cardTransparent )}
        public static var action: ThemeStyle { .init(token: ThemeStyleToken.Border.action) }
        public static var actionInverse: ThemeStyle { .init(token: ThemeStyleToken.Border.actionInverse) }
        public static var messageError: ThemeStyle { .init(token: ThemeStyleToken.Border.messageError) }
        public static var messageAttention: ThemeStyle { .init(token: ThemeStyleToken.Border.messageAttention) }
    }

    enum SolidOverlay {
        public static var solid: ThemeStyle { .init(token: ThemeStyleToken.SolidOverlay.solid) }
        public static var solidInverse: ThemeStyle { .init(token: ThemeStyleToken.SolidOverlay.solidInverse) }
        public static var blur: ThemeStyle { .init(token: ThemeStyleToken.SolidOverlay.blur) }
        public static var blurInverse: ThemeStyle { .init(token: ThemeStyleToken.SolidOverlay.blurInverse) }
        public static var blurDark: ThemeStyle { .init(token: ThemeStyleToken.SolidOverlay.blurDark) }
        public static var modal: ThemeStyle { .init(token: ThemeStyleToken.SolidOverlay.modal) }
        public static var system: ThemeStyle { .init(token: ThemeStyleToken.SolidOverlay.system) }
    }
    
    enum ErrorAttentionSuccess {
        public static var messageBackgroundError: ThemeStyle { .init(token: ThemeStyleToken.ErrorAttentionSuccess.messageBackgroundError) }
        public static var errorText: ThemeStyle { .init(token: ThemeStyleToken.ErrorAttentionSuccess.errorText) }
        public static var messageBorderError: ThemeStyle { .init(token: ThemeStyleToken.ErrorAttentionSuccess.messageBorderError) }
        public static var attentionText: ThemeStyle { .init(token: ThemeStyleToken.ErrorAttentionSuccess.attentionText) }
        public static var messageBorderAttention: ThemeStyle { .init(token: ThemeStyleToken.ErrorAttentionSuccess.messageBorderAttention) }
        public static var iconActionSuccess: ThemeStyle { .init(token: ThemeStyleToken.ErrorAttentionSuccess.iconActionSuccess) }
        public static var iconActionSuccessInverse: ThemeStyle { .init(token: ThemeStyleToken.ErrorAttentionSuccess.iconActionSuccessInverse) }
        public static var successText: ThemeStyle { .init(token: ThemeStyleToken.ErrorAttentionSuccess.successText) }
    }
    
    enum LoyaltyGradient {
        public static var member: ThemeStyle { .init(token: ThemeStyleToken.LoyaltyGradient.member) }
        public static var silver: ThemeStyle { .init(token: ThemeStyleToken.LoyaltyGradient.silver) }
        public static var gold: ThemeStyle { .init(token: ThemeStyleToken.LoyaltyGradient.gold) }
        public static var platinum: ThemeStyle { .init(token: ThemeStyleToken.LoyaltyGradient.platinum) }
        public static var titanium: ThemeStyle { .init(token: ThemeStyleToken.LoyaltyGradient.titanium) }
        public static var ambassador: ThemeStyle { .init(token: ThemeStyleToken.LoyaltyGradient.ambassador) }
    }
    
    enum GradientOverlay {
        public static var `default`: ThemeStyle { .init(token: ThemeStyleToken.GradientOverlay.default) }
        public static var home: ThemeStyle { .init(token: ThemeStyleToken.GradientOverlay.home) }
        public static var radial: ThemeStyle { .init(token: ThemeStyleToken.GradientOverlay.radial) }
        public static func dynamic(using color: Color) -> ThemeStyle { ThemeStyle(token: ThemeStyleToken.GradientOverlay.dynamic(using: color)) }
    }

}


public extension ShapeStyle where Self == ThemeStyle {
    static var theme: ThemeStyle.Type { ThemeStyle.self }
}

public extension Color {
    static var theme: ThemeStyle.Type { ThemeStyle.self }
}


#Preview {

    HStack {
        VStack {
            Text("Default")
                .foregroundStyle(.theme.text.default)
            Text("Default Inverse")
                .foregroundStyle(.theme.text.defaultReverse)
            Text("Default Reverse")
                .foregroundStyle(.theme.text.defaultReverse)
            Text("Alternate")
                .foregroundStyle(.theme.text.alternate)
            Text("Error")
                .foregroundStyle(.theme.text.error)
            Rectangle()
                .fill(.theme.solidOverlay.blurDark)
                .frame(width: 20, height: 20)
            
            Rectangle()
                .fill(.blue)
                .overlay(.theme.gradientOverlay.default)
                .frame(width: 50, height: 50)
        }
        .background(.theme.background.base)
        .environment(\.colorScheme, .light)

        VStack {
            Text("Default")
                .foregroundStyle(.theme.text.default)
            Text("Default Inverse")
                .foregroundStyle(.theme.text.defaultReverse)
            Text("Default Reverse")
                .foregroundStyle(.theme.text.defaultReverse)
            Text("Alternate")
                .foregroundStyle(.theme.text.alternate)
            Text("Error")
                .foregroundStyle(.theme.text.error)
            Rectangle()
                .fill(.theme.solidOverlay.blurDark)
                .frame(width: 20, height: 20)
//            Image.icon(.socialMedia(type: .facebook), size: .extraLarge)
//                .foregroundStyle(.theme.icon.gold)
        }
        .background(.theme.background.content)
        .environment(\.colorScheme, .dark)
    }
    .previewLocale()

}
