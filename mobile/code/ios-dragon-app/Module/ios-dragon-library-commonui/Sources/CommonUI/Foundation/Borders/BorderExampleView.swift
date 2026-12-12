//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 10/15/24.
//

import SwiftUI

struct BorderExampleView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 4) {
                ForEach(BorderStyleModifier.BorderWidth.allCases, id: \.self) { borderWidth in
                    HStack {
                        Text("\(borderWidth.name)")
                        Spacer()
                        
                        Color.clear
                            .frame(width: 50, height: 50)
                            .border(color: .blue, borderStyle: .borderStyleSolid, borderWidth: borderWidth, borderRadius: .borderRadiusCardSharp)
                        
                        Color.clear
                            .frame(width: 50, height: 50)
                            .border(color: .blue, borderStyle: .borderStyleDotted, borderWidth: borderWidth, borderRadius: .borderRadiusCardSharp)
                    }
                }
                
                ForEach(BorderStyleModifier.BorderRadius.allCases, id: \.name) { borderRadius in
                    HStack {
                        if borderRadius.name.contains("Circle") {
                            Text("Circle")
                            Spacer()
                            Color.clear
                                .frame(width: 50, height: 50)
                                .border(color: .blue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthStandard, borderRadius: .borderRadiusCircle(radius: 50))
                        } else {
                            Text("\(borderRadius.name)")
                            Spacer()
                            Color.clear
                                .frame(width: 50, height: 50)
                                .border(color: .blue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthStandard, borderRadius: borderRadius)
                        }
                            
                    }
                }
                
                Spacer()
            }
        }
        .padding()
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
