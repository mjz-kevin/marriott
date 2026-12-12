//
//  StandardView.swift
//  Common
//
//  Created by Bain Kennedy on 10/22/24.
//

import SwiftUI

public struct StandardView<Content: View>: View {
    @Environment(\.colorTheme) var colorTheme
    
    var type: StandardViewType = .type1
    var content: () -> Content
   
    public init(type: StandardViewType = .type1, content: @escaping () -> Content) {
        self.type = type
        self.content = content
    }
    
    public var body: some View {
        content()
            .modifier(ViewTypeConfigModifier(config: type.config(theme: colorTheme)))
    }
}

struct ViewTypeConfigModifier: ViewModifier {
    var config: ViewTypeConfig
    
    func body(content: Content) -> some View {
        content
            .background(config.background ?? .clear, in: RoundedRectangle(cornerRadius: config.borderRadius.radius))
            .border(color: config.borderColor, borderStyle: config.borderStyle, borderWidth: config.borderWidth, borderRadius: config.borderRadius)
            .shadow(type: config.shadow)
    }
}

struct ViewTypeConfig {
    var borderColor: Color
    var borderWidth: BorderStyleModifier.BorderWidth
    var borderStyle: BorderStyleModifier.BorderStyle
    var borderRadius: BorderStyleModifier.BorderRadius
    
    var background: Color?
    var shadow: ViewShadowModifier.ShadowType
}

public enum StandardViewType: String, CaseIterable {
    case type1
    case type2
    case type3
    
    func config(theme: Theme) -> ViewTypeConfig {
        switch self {
        case .type1:
            return ViewTypeConfig(
                borderColor: theme.borderColor.cardBorderDefault.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusLarge,
                background: theme.backgroundColor.cardBackground.colorValue,
                shadow: .shadow02
            )
        case .type2:
            return ViewTypeConfig(
                borderColor: theme.borderColor.borderAlternate.colorValue,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleDotted,
                borderRadius: .borderRadiusSmall,
                background: .clear,
                shadow: .none
            )
        case .type3:
            return ViewTypeConfig(
                borderColor: .clear,
                borderWidth: .borderWidthThin,
                borderStyle: .borderStyleSolid,
                borderRadius: .borderRadiusMedium,
                background: theme.backgroundColor.baseBackground.colorValue,
                shadow: .none
            )
        }
    }
}

#Preview("Card Types") {
    NavigationStack {
        List {
            ForEach(StandardViewType.allCases, id: \.self) { viewType in
                HStack {
                    Text(viewType.rawValue)
                    Spacer()
                    StandardView(type: viewType) {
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

