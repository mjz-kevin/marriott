//
//  DiscoverStandardLayeredCard.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/8/26.
//  

import SwiftUI
import CommonUI

extension EnvironmentValues {
    @Entry var isStandardLayeredCardTagStickingEdge = true
    @Entry var standardLayeredCardTextBackgroundStyle = AnyShapeStyle(.theme.gradientOverlay.discover)
    @Entry var standardLayeredCardTitleStyle:  TextStyleModifier.Style = .subtitleSmall
}

public struct DiscoverStandardLayeredCard: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isStandardLayeredCardTagStickingEdge) var isTagStickingEdge
    @Environment(\.standardLayeredCardTextBackgroundStyle) var textBackgroundStyle
    @Environment(\.standardLayeredCardTitleStyle) var titleStyle
    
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
        self.backgroundImageURL = backgroundImageURL.map { url in
            // TODO: Temp solution for image loading performance
            return url.appending(queryItems: [URLQueryItem(name: "imwidth", value: "500")])
        }
    }
    
    public var body: some View {
        VStack(alignment: .leading) {
            if let tag {
                OverlayTagView(
                    icon: tagIcon,
                    text: tag,
                    isFullCornerRadius: !isTagStickingEdge
                )
                .offset(x: isTagStickingEdge ? -CGFloat.space.large : 0)
                .layoutPriority(-1)
            }
            
            Spacer(minLength: .space.small)
            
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
                        .textStyle(titleStyle)
                }
                if let bodyText {
                    Text(bodyText)
                        .textStyle(.bodySmall)
                }
            }
            .lineLimit(2)
            .foregroundStyle(.theme.text.defaultInverse)
            .padding(.top, .space.large)
            .background(alignment: .bottomLeading) {
                Rectangle()
                    .foregroundStyle(textBackgroundStyle)
                    .ignoresSafeArea()
                    .frame(width: size?.width)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .safeAreaPadding(.space.large)
        .onGeometryChange(for: CGSize.self, of: \.size) { size in
            self.size = size
        }
        .background(DiscoverImageView(url: backgroundImageURL))
        .clipShape(
            RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
        )
        .shadow(type: .shadow01)
        .contentShape(Rectangle())
    }
}

extension URL {
    init?(bundleImageName: String) {
        self.init(string: "bundleimage:///" + bundleImageName)
    }
    
    var isBundleImage: Bool {
        scheme?.lowercased() == "bundleimage"
    }
}

#Preview {
    DiscoverStandardLayeredCard(
        tag: LocalizedStringResource(stringLiteral: "tag"),
        logo: .residenceInn,
        overline: LocalizedStringResource(stringLiteral: "overline"),
        title: LocalizedStringResource(stringLiteral: "title"),
        bodyText: LocalizedStringResource(stringLiteral: "bodyTextkjalsdk"),
        backgroundImageURL: URL(bundleImageName: "Fallback/fallback_imagemc-squad-king-34273")
    )
    .fixedSize(horizontal: true, vertical: true)
    
    DiscoverStandardLayeredCard(
        tag: LocalizedStringResource(stringLiteral: "tag"),
        logo: .residenceInn,
        overline: LocalizedStringResource(stringLiteral: "overline"),
        title: LocalizedStringResource(stringLiteral: "title"),
        bodyText: LocalizedStringResource(stringLiteral: "bodyTextkjalsdk"),
        backgroundImageURL: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429")
    )
    .environment(\.isStandardLayeredCardTagStickingEdge, false)
    .aspectRatio(0.9, contentMode: .fit)
    .padding(.horizontal, 20)
}

