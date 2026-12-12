//
//  StandardHeroView.swift
//  CommonUI
//
//  Created by Tao on 2025/8/1.
//

import SwiftUI

/// m-hero-standard
public struct StandardHeroView<ImageContent: View>: View {
    public enum HeroType {
        case `default`
        case small
    }
    
    @Environment(\.colorTheme) var colorTheme

    @ViewBuilder let imageContent: () -> ImageContent
    @ViewBuilder let logoContent: () -> Image?
    let type: HeroType
    
    public init(
        type: HeroType,
        @ViewBuilder logoContent: @escaping () -> Image,
        @ViewBuilder imageContent: @escaping () -> ImageContent = { Rectangle() }
    ) {
        self.type = type
        self.logoContent = logoContent
        self.imageContent = imageContent
    }
    
    public init(
        brandLogo: BrandLogo? = nil,
        type: HeroType,
        @ViewBuilder imageContent: @escaping () -> ImageContent = { Rectangle() }
    ) {
        self.type = type
        self.logoContent = {
            return nil
//            logo.map(Image.init(logo:))?.resizable()
        }
        self.imageContent = imageContent
    }
    
    public init(brandLogo: BrandLogo? = nil, type: HeroType, imageResource: ImageResource? = nil) where ImageContent == Image {
        self.init(brandLogo: brandLogo, type: type) {
            let image = imageResource ?? ImageResource(name: "", bundle: .module)
            Image(image).resizable()
        }
    }
    
    public init(
        brandLogo: BrandLogo? = nil,
        size: HeroType,
        imageURL: URL?
    ) where ImageContent == AsyncImageView {
        self.init(brandLogo: brandLogo, type: size) {
            AsyncImageView(url: imageURL)
        }
    }
    
    var ratio: CGFloat {
        switch type {
        case .default:
            return DesignToken.ImageAspectRatio.sixteenNine
        case .small:
            return DesignToken.ImageAspectRatio.extraWide
        }
    }
    
    public var body: some View {
        imageContent()
            .aspectRatio(contentMode: .fill)
            .frame(width: 311, height: 311 / ratio)
            .overlay {
                colorTheme.gradientOverlay.gradientDefault
            }
            .overlay {
                if let logoImage = logoContent() {
                    logoImage
                        .resizable()
                        .renderingMode(.template)
                        .aspectRatio(contentMode: .fit)
                        .foregroundStyle(.white)
                        .frame(maxWidth: 150, maxHeight: 52, alignment: .bottomLeading)
                        .offset(
                            x: DesignToken.Spacing.large,
                            y: -DesignToken.Spacing.large
                        )
                        .frame(
                            maxWidth: .infinity,
                            maxHeight: .infinity,
                            alignment: .bottomLeading
                        )
                }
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
    StandardHeroView(
        brandLogo: .edition,
        type: .default,
        imageResource: ImageResource(
            name: "PlaceholderTableImage",
            bundle: .module
        )
    )
    
    StandardHeroView(
        brandLogo: .edition,
        size: .default,
        imageURL: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429")
    )
    
}

#Preview("Without Image", body: {
    StandardHeroView(
        brandLogo: .edition,
        type: .default,
        imageResource: nil
    )
})
