//
//  ShopStandardLayeredCard.swift
//  MarriottShop
//
//  Created by Tao on 2025/10/22.
//

import SwiftUI
import CommonUI

extension EnvironmentValues {
    @Entry var isStandardLayeredCardTagStickingEdge = true
    @Entry var standardLayeredCardTextBackgroundStyle = AnyShapeStyle(.theme.gradientOverlay.shop)
}

public struct SearchStandardLayeredCard: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isStandardLayeredCardTagStickingEdge) var isTagStickingEdge
    @Environment(\.standardLayeredCardTextBackgroundStyle) var textBackgroundStyle
    
    @State var size: CGSize? = nil
    
    public let tag: LocalizedStringResource?
    public let tagIcon: Icon?
    public let logo: Logo?
    public let overline: LocalizedStringResource?
    public let title: LocalizedStringResource?
    public let bodyText: LocalizedStringResource?
    public let backgroundImageURL: URL?
    
    public init(
        tag: LocalizedStringResource? = nil,
        tagIcon: Icon? = nil,
        logo: Logo? = nil,
        overline: LocalizedStringResource? = nil,
        title: LocalizedStringResource? = nil,
        bodyText: LocalizedStringResource? = nil,
        backgroundImageURL: URL? = nil,
    ) {
        self.tag = tag
        self.tagIcon = tagIcon
        self.logo = logo
        self.overline = overline
        self.title = title
        self.bodyText = bodyText
        self.backgroundImageURL = backgroundImageURL
    }
    
    public var body: some View {
        VStack(alignment: .leading, space: .spaceSmall) {
            if let tag {
                OverlayTagView(
                    icon: tagIcon,
                    text: tag,
                    isFullCornerRadius: !isTagStickingEdge
                )
                
                .offset(x: isTagStickingEdge ? -CGFloat.space.large : 0)
                .layoutPriority(-1)
            }
            
            Spacer()
            
            VStack(alignment: .leading, space: .spaceSmall) {
                if let logo {
                    LogoImage(logo: logo)
                        .foregroundStyle(Color.white)
                        .frame(maxHeight: 30)
                }
                
                if let overline {
                    Text(overline)
                        .textStyle(.overline)
                }
                if let title {
                    Text(title)
                        .textStyle(.subtitleLarge)
                }
                if let bodyText {
                    Text(bodyText)
                        .textStyle(.bodySmall)
                }
            }
            .lineLimit(2)
            .frame(maxWidth: .infinity, alignment: .leading)
            .foregroundStyle(.theme.text.defaultInverse)
            .padding(.top, .space.large)
            .background(alignment: .bottomLeading) {
                Rectangle()
                    .foregroundStyle(textBackgroundStyle)
                    .ignoresSafeArea()
                    .frame(width: size?.width)
            }
        }
        .safeAreaPadding(.space.large)
        .onGeometryChange(for: CGSize.self, of: \.size) { size in
            self.size = size
        }
        .background(AsyncImageView(url: backgroundImageURL))
        .clipShape(
            RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
        )
        .shadow(type: .shadow01)
    }
}
