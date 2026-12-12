//
//  StandardCard.swift
//  Common
//
//  Created by Bain Kennedy on 10/22/24.
//

import SwiftUI

public struct StandardCard<Content: View>: View {
    @Environment(\.colorTheme) var colorTheme
    
    var cardType: StandardCardType = .type1
    var content: () -> Content
   
    public init(cardType: StandardCardType = .type1, content: @escaping () -> Content) {
        self.cardType = cardType
        self.content = content
    }
    
    public var body: some View {
        content()
            .modifier(CardTypeConfigModifier(config: cardType.config(theme: colorTheme))) 
    }
}

struct CardTypeConfigModifier: ViewModifier {
    var config: CardTypeConfig
    
    func body(content: Content) -> some View {
        content
            .background(config.background ?? .clear, in: RoundedRectangle(cornerRadius: config.borderRadius.radius))
            .border(color: config.borderColor, borderStyle: config.borderStyle, borderWidth: config.borderWidth, borderRadius: config.borderRadius)
            .clipShape(RoundedRectangle(cornerRadius: config.borderRadius.radius))
            .shadow(type: config.shadow)
    }
}

struct CardTypeConfig {
    var borderColor: Color
    var borderWidth: BorderStyleModifier.BorderWidth
    var borderStyle: BorderStyleModifier.BorderStyle
    var borderRadius: BorderStyleModifier.BorderRadius
    
    var background: Color?
    var shadow: ViewShadowModifier.ShadowType
}

public enum StandardCardType: CaseIterable {
    case type1
    case type2
    case type3
    case type4
    case type5(backgroundColor: Color? = nil)
    case type6
    case type7
    case type8
    case type9
    case type10
    
    func config(theme: Theme) -> CardTypeConfig {
        switch self {
        case .type1:
            return CardTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusLarge,
                background: theme.backgroundColor.cardBackground.colorValue,
                shadow: .shadow02
            )
        case .type2:
            return CardTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusLarge,
                background: theme.backgroundColor.cardBackground.colorValue,
                shadow: .shadow04
            )
        case .type3:
            return CardTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusCircle(radius: 0.0), // Should be none...
                background: theme.backgroundColor.cardBackground.colorValue,
                shadow: .shadow02
            )
        case .type4: // Unused?
            return CardTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleDotted,
                borderRadius: .borderRadiusLarge,
                background: .clear,
                shadow: .none
            )
        case .type5(let color):
            return CardTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusCircle(radius: 1000), // Should be none...
                background: color ?? theme.backgroundColor.cardBackground.colorValue,
                shadow: .shadow02
            )
        case .type6:
            return CardTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusSmall,
                background: theme.backgroundColor.cardBackground.colorValue,
                shadow: .shadow02
            )
        case .type7:
            return CardTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleDotted,
                borderRadius: .borderRadiusSmall,
                background: .clear,
                shadow: .none
            )
        case .type8:
            return CardTypeConfig(
                borderColor: theme.borderColor.borderAlternate.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleDotted,
                borderRadius: .borderRadiusXSmall,
                background: .clear,
                shadow: .none
            )
        case .type9:
            return CardTypeConfig(
                borderColor: theme.borderColor.borderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusLarge,
                background: .clear,
                shadow: .none
            )
        case .type10:
            return CardTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusLarge,
                background: .clear,
                shadow: .none
            )
        }
    }
    
    public static var allCases: [StandardCardType] {
        [.type1, .type2, .type3, .type4, .type5(), .type6, .type7, .type8, .type9, .type10]
    }
}

#Preview("Card Types") {
    NavigationStack {
        List {
            ForEach(StandardCardType.allCases, id: \.name) { cardType in
                HStack {
                    Text(cardType.name)
                    Spacer()
                    StandardCard(cardType: cardType) {
                        Rectangle()
                            .foregroundColor(.clear)
                            .frame(width: 100, height: 100)
                    }
                }
            }
            
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background {
            Color.secondary.opacity(0.4)
        }
        .navigationTitle("Standard Cards")
    }
}

// card type name for preview
fileprivate extension StandardCardType {
    var name: String {
        switch self {
        case .type1:
            return "type1"
        case .type2:
            return "type2"
        case .type3:
            return "type3"
        case .type4:
            return "type4"
        case .type5:
            return "type5"
        case .type6:
            return "type6"
        case .type7:
            return "type7"
        case .type8:
            return "type8"
        case .type9:
            return "type9"
        case .type10:
            return "type10"
        }
    }
}
