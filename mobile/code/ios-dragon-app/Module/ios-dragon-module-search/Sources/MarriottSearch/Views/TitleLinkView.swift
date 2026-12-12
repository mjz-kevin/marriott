//
//  TitleLinkView.swift
//  MarriottShop
//
//  Created by Tao on 2025/8/19.
//

import Foundation
import SwiftUI
import CommonUI

extension EnvironmentValues {
    @Entry var isTitleLinkViewShowingDevider: Bool = true
    @Entry var isTitleLinkViewShowingIndicator: Bool = false
}

struct TitleLinkView: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isTitleLinkViewShowingDevider) var isDeivderShowing
    @Environment(\.isTitleLinkViewShowingIndicator) var isIndicatorShowing
    
    @State var numberSize: CGSize?
    var minNumberBackgroundSize: CGSize? {
        guard let numberSize else { return nil }
        if numberSize.width <= numberSize.height {
            return CGSize(width: numberSize.height, height: numberSize.height)
        } else {
            return numberSize
        }
    }
    
    let icon: Icon
    let text: LocalizedStringResource
    let number: Int?
    
    var body: some View {
        HStack(space: .spaceLarge) {
            Image(icon: icon)
                .resizable()
                .frame(width: 16, height: 16)
                .foregroundStyle(.brand.icon)
            Text(text)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
            
            if let number {
                Text("\(number)")
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(.theme.text.defaultReverse)
                    .padding(.vertical, 3)
                    .padding(.horizontal, with: .spaceSmall)
                    .onFrameChange(coordinateSpace: .local) { rect in
                        numberSize = rect.size
                    }
                    .frame(
                        minWidth: minNumberBackgroundSize?.width,
                        minHeight: minNumberBackgroundSize?.height
                    )
                    .background(
                        RoundedRectangle(
                            cornerRadius: minNumberBackgroundSize?.width ?? 0
                        )
                        .foregroundStyle(.theme.icon.default)
                    )
                    .frame(
                        maxWidth: .infinity,
                        alignment: isIndicatorShowing ? .leading : .trailing
                    )
            } else {
                Spacer()
            }
            
            if isIndicatorShowing {
                Image(icon: .system(type: .arrow_right))
                    .resizable()
                    .frame(width: 16, height: 16)
                    .foregroundStyle(.theme.icon.default)
            }
        }
        .frame(minHeight: 48, alignment: .center)
        .overlay {
            if isDeivderShowing {
                colorTheme.uiElementsColor.divider.colorValue
                    .frame(height: 1)
                    .frame(maxHeight: .infinity, alignment: .top)
                    .ignoresSafeArea(edges: .horizontal)
            }
        }
    }
}

#Preview {
    TitleLinkView(
        icon: .system(type: .phone),
        text: LocalizedStringResource(stringLiteral: "Fitness Center"),
        number: nil
    )
    .environment(\.isTitleLinkViewShowingIndicator, true)
    .safeAreaPadding(.horizontal, 50)
    
    TitleLinkView(
        icon: .system(type: .phone),
        text: LocalizedStringResource(stringLiteral: "Fitness Center"),
        number: 9000
    )
    .safeAreaPadding(.horizontal, 50)
    
    TitleLinkView(
        icon: .system(type: .phone),
        text: LocalizedStringResource(stringLiteral: "Fitness Center"),
        number: 1
    )
    .environment(\.isTitleLinkViewShowingIndicator, true)
    .safeAreaPadding(.horizontal, 30)
}
