//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 10/15/24.
//

import SwiftUI
import CommonUI

struct BorderExampleView: View {
    var body: some View {
        VStack(spacing: 16) {
            ForEach(BorderStyleModifier.BorderWidth.allCases, id: \.self) { borderWidth in
                StandardCard {
                    HStack {
                        Text("\(borderWidth.name)")
                            .textStyle(.bodyMedium)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        Color.clear
                            .frame(width: 50, height: 50)
                            .border(color: .blue, borderStyle: .borderStyleSolid, borderWidth: borderWidth, borderRadius: .borderRadiusCardSharp)
                        
                        Color.clear
                            .frame(width: 50, height: 50)
                            .border(color: .blue, borderStyle: .borderStyleDotted, borderWidth: borderWidth, borderRadius: .borderRadiusCardSharp)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding()
                }
            }
        }
        .padding(.top, .spaceRole.appMargin)
        .appMargin()
        .scaffold(title: "Border")
        .background(.theme.background.content)
    }
}

#Preview {
    BorderExampleView()
}

// MARK: - Border Name Extensions
fileprivate extension BorderStyleModifier.BorderWidth {
    var name: String {
        switch self {
        case .borderWidthHairline:
            return "hairline"
        case .borderWidthThin:
            return "thin"
        case .borderWidthStandard:
            return "standard"
        case .borderWidthMedium:
            return "medium"
        case .borderWidthThick:
            return "thick"
        }
    }
}

fileprivate extension BorderStyleModifier.BorderRadius {
    var name: String {
        switch self {
        case .borderRadiusXXSmall:
            return "XXSmall"
        case .borderRadiusXSmall:
            return "XSmall"
        case .borderRadiusSmall:
            return "Small"
        case .borderRadiusMedium:
            return "Medium"
        case .borderRadiusLarge:
            return "Large"
        case .borderRadiusXLarge:
            return "XLarge"
        case .borderRadiusCircle(radius: let radius):
            return "Circle(\(radius))"
        case .borderRadiusCardSharp:
            return "CardSharp"
        case .borderRadiusCardDefault:
            return "CardDefault"
        case .borderRadiusCardSmall:
            return "CardSmall"
        }
    }
}
