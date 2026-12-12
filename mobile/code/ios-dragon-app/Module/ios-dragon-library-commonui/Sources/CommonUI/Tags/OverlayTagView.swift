//
//  File.swift
//  CommonUI
//
//  Created by Tao on 2025/8/1.
//

import SwiftUI

extension EnvironmentValues {
    @Entry var overlayTagViewLineLimit = TextLineLimitation(number: 1, reservesSpace: false)
}

/// m-tag-overlay
public struct OverlayTagView: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.overlayTagViewLineLimit) var lineLimit
    
    let iconURL: URL?
    let icon: Icon?
    let text: LocalizedStringResource
    let isFullCornerRadius: Bool
    
    let cornerRadius: CGFloat = DesignToken.BorderRadius.medium
    
    public init(iconURL: URL? = nil, icon: Icon? = nil, text: LocalizedStringResource, isFullCornerRadius: Bool) {
        self.iconURL = iconURL
        self.icon = icon
        self.text = text
        self.isFullCornerRadius = isFullCornerRadius
    }
    
    public var body: some View {
        HStack(spacing: 0) {
            if let iconURL {
                AsyncImageView.BasicView(iconURL) { phase in
                    switch phase {
                    case .success(let image):
                        image
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                            .frame(width: 12, height: 12)
                            .padding(.trailing, .space.small)
                    default :
                        // Use Color.clear instead of EmptyView so the view hierarchy stays alive
                        // while BasicView loads. EmptyView would collapse and break phase updates.
                        Color.clear
                            .frame(width: 0, height: 0)
                    }
                }
            } else if let icon {
                Image(icon: icon)
                    .resizable()
                    .frame(width: 12, height: 12)
                    .padding(.trailing, .space.small)
            }
            Text(text)
                .textStyle(.bodyExtraSmall)
                .lineLimit(lineLimit.number, reservesSpace: lineLimit.reservesSpace)
        }
        .foregroundStyle(.theme.icon.defaultInverse)
        .padding(DesignToken.Spacing.medium)
        .background(
            Color(uiColor: colorTheme.solidOverlayColor.overlayBlur.lightColor)
        )
        .blurBackground(.light)
        .clipShape(
            UnevenRoundedRectangle(
                topLeadingRadius: isFullCornerRadius ? cornerRadius : 0,
                bottomLeadingRadius: isFullCornerRadius ? cornerRadius : 0,
                bottomTrailingRadius: cornerRadius,
                topTrailingRadius: cornerRadius
            )
        )
    }
}

#Preview {
    OverlayTagView(
        icon: .china(type: .balcony),
        text: "Overlay Tag",
        isFullCornerRadius: false
    )
    
    OverlayTagView(
        icon: .china(type: .balcony),
        text: "Overlay Tag",
        isFullCornerRadius: true
    )
    
    OverlayTagView(
        text: "Overlay Tag",
        isFullCornerRadius: true
    )
    
    OverlayTagView(
        iconURL: URL(string: "https://img.icons8.com/ios-filled/100/000000/star.png"),
        text: "URL Icon Tag",
        isFullCornerRadius: true
    )
}
