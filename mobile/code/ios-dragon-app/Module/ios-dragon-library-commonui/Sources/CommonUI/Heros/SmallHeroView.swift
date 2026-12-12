//
//  SmallHeroView.swift
//  CommonUI
//
//  Created by Tao on 2025/8/1.
//

import SwiftUI

public extension EnvironmentValues {
    @Entry var isSmallHeroViewTagStickingEdge: Bool = true
    @Entry var smallHeroViewImageOverlayStyle: AnyShapeStyle = AnyShapeStyle(.theme.gradientOverlay.default)
}

/// m-hero-small
public struct SmallHeroView<ImageContent: View>: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isSmallHeroViewTagStickingEdge) var isTagStickingEdge
    @Environment(\.smallHeroViewImageOverlayStyle) var imageOverlayStyle

    @ViewBuilder let imageContent: ImageContent
    
    let tag: LocalizedStringResource?
    let tagIconURL: URL?
    let tagIcon: Icon?
    let brandLogo: BrandLogo?
    
    public init(
        tagIconURL: URL? = nil,
        tagIcon: Icon? = nil,
        tag: LocalizedStringResource? = nil,
        brandLogo: BrandLogo? = nil,
        @ViewBuilder imageContent: () -> ImageContent
    ) {
        self.tagIconURL = tagIconURL
        self.tagIcon = tagIcon
        self.tag = tag
        self.brandLogo = brandLogo
        self.imageContent = imageContent()
    }
    
    public init(
        tagIconURL: URL? = nil,
        tagIcon: Icon? = nil,
        tag: LocalizedStringResource? = nil,
        brandLogo: BrandLogo? = nil,
        imageResource: ImageResource
    ) where ImageContent == Image {
        self.init(tagIconURL: tagIconURL, tagIcon: tagIcon, tag: tag, brandLogo: brandLogo) {
            Image(imageResource)
                .resizable()
        }
    }
    
    public init(
        tagIconURL: URL? = nil,
        tagIcon: Icon? = nil,
        tag: LocalizedStringResource? = nil,
        brandLogo: BrandLogo? = nil,
        imageURL: URL? = nil
    ) where ImageContent == AsyncImageView {
        self.init(tagIconURL: tagIconURL, tagIcon: tagIcon, tag: tag, brandLogo: brandLogo) {
            AsyncImageView(url: imageURL)
        }
    }
    
    public var body: some View {
        VStack(alignment: .leading) {
            if let tag {
                OverlayTagView(
                    iconURL: tagIconURL,
                    icon: tagIcon,
                    text: tag,
                    isFullCornerRadius: !isTagStickingEdge
                )
                .offset(
                    x: isTagStickingEdge ? -DesignToken.Spacing.large : 0
                )
            }
            
            Spacer()


            
            if let brandLogo {
                BrandLogoImage(
                    brandLogo,
                    alignment: .bottomLeading,
                    renderingMode: .template(AnyShapeStyle(.white))
                )
                .frame(width: 80, alignment: .bottomLeading)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .safeAreaPadding(DesignToken.Spacing.large)
        .background {
            imageContent
                .aspectRatio(contentMode: .fill)
                .overlay(imageOverlayStyle)
        }
        .clipShape(
            UnevenRoundedRectangle(
                topLeadingRadius: DesignToken.BorderRadius.large,
                topTrailingRadius: DesignToken.BorderRadius.large
            )
        )
    }
}

#Preview {
    SmallHeroView(
        tag: "Tag",
        brandLogo: .marriott,
        imageResource: ImageResource(
            name: "PlaceholderTableImage",
            bundle: .module
        )
    )
    .fixedSize(horizontal: false, vertical: false)
    .safeAreaPadding(.horizontal, 20)
    
    SmallHeroView(
        tag: "Tag",
        brandLogo: .marriott,
        imageURL: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429")!
    )
    .fixedSize(horizontal: false, vertical: true)
    .environment(\.isSmallHeroViewTagStickingEdge, false)

    
    SmallHeroView(
        tag: "Tag",
        brandLogo: .marriott,
        imageResource: ImageResource(
            name: "PlaceholderTableImage",
            bundle: .module
        )
    )
    .fixedSize(horizontal: true, vertical: false)
    .padding()
}
