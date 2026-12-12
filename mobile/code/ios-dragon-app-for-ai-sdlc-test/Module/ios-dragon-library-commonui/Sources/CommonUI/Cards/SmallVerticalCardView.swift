//
//  SmallVerticalCardView.swift
//  CommonUI
//
//  Created by Tao on 2025/8/1.
//

import SwiftUI
import Common

public struct TextLineLimitation {
    public let number: Int
    public let reservesSpace: Bool
    
    public init(number: Int, reservesSpace: Bool) {
        self.number = number
        self.reservesSpace = reservesSpace
    }
}

public extension EnvironmentValues {
    @Entry var smallVerticalCardHeroAspectRatio: CGFloat? = nil
    @Entry var smallVerticalCardViewTitleLineLimit = TextLineLimitation(
        number: 2,
        reservesSpace: false
    )

    @Entry var smallVerticalCardViewTitleForegroundStyle: AnyShapeStyle = AnyShapeStyle(.theme.text.default)
    @Entry var smallVerticalCardViewBorderColor: Color = EnvironmentValues.defaultColorTheme.borderColor.borderDefault.colorValue
}

/// o-card-verticalSmall
public struct SmallVerticalCardView<HeroContent: View, Background: View>: View {
    @Environment(\.colorTheme) var colorTheme

    @Environment(\.smallVerticalCardViewTitleLineLimit) var titleLineLimit
    @Environment(\.smallVerticalCardViewTitleForegroundStyle) var titleForegroundStyle
    @Environment(\.smallVerticalCardViewBorderColor) var borderColor
    @Environment(\.smallVerticalCardHeroAspectRatio) var heroAspectRatio
    
    @State var heroSize: CGSize?
    
    let overline: LocalizedStringResource?
    let title: LocalizedStringResource
    let bodyText: Text?
    let labelText: Text?
    let badgeText: Text?

    let heroContent: HeroContent
    let background: Background
    
    public init(
        overline: LocalizedStringResource? = nil,
        title: LocalizedStringResource,
        bodyText: Text? = nil,
        labelText: Text? = nil,
        badgeText: Text? = nil,
        @ViewBuilder heroContent: () -> HeroContent,
        @ViewBuilder background: () -> Background = { ThemeStyle.theme.background.card }
    ) {
        self.overline = overline
        self.title = title
        self.bodyText = bodyText
        self.labelText = labelText
        self.badgeText = badgeText
        self.heroContent = heroContent()
        self.background = background()
    }
    
    public init(
        tagIconURL: URL? = nil,
        tagIcon: Icon? = nil,
        tag: LocalizedStringResource? = nil,
        imageResource: ImageResource,
        brandLogo: BrandLogo? = nil,
        overline: LocalizedStringResource? = nil,
        title: LocalizedStringResource,
        bodyText: Text? = nil,
        labelText: Text? = nil,
        badgeText: Text? = nil,
        @ViewBuilder background: @escaping () -> Background = { ThemeStyle.theme.background.card }
    ) where HeroContent == SmallHeroView<Image> {
        self.init(
            overline: overline,
            title: title,
            bodyText: bodyText,
            labelText: labelText,
            badgeText: badgeText,
            heroContent: {
                SmallHeroView(
                    tagIconURL: tagIconURL,
                    tagIcon: tagIcon,
                    tag: tag,
                    brandLogo: brandLogo,
                    imageResource: imageResource
                )
            },
            background: background
        )
    }
    
    public init(
        tagIconURL: URL? = nil,
        tagIcon: Icon? = nil,
        tag: LocalizedStringResource? = nil,
        imageURL: URL? = nil,
        brandLogo: BrandLogo? = nil,
        overline: LocalizedStringResource? = nil,
        title: LocalizedStringResource,
        bodyText: Text? = nil,
        labelText: Text? = nil,
        badgeText: Text? = nil,
        @ViewBuilder background: () -> Background = { ThemeStyle.theme.background.card }
    ) where HeroContent == SmallHeroView<AsyncImageView> {
        self.init(
            overline: overline,
            title: title,
            bodyText: bodyText,
            labelText: labelText,
            badgeText: badgeText,
            heroContent: {
                SmallHeroView(
                    tagIconURL: tagIconURL,
                    tagIcon: tagIcon,
                    tag: tag,
                    brandLogo: brandLogo,
                    imageURL: imageURL
                )
            },
            background: background
        )
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let heroAspectRatio {
                heroContent
                    .aspectRatio(heroAspectRatio, contentMode: .fit)
            } else {
                heroContent
            }

            VStack(alignment: .leading, spacing: 0) {
                if let overline {
                    Text(overline)
                        .lineLimit(1)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.defaultInverse)
                    Spacer(minLength: .space.medium)
                }
                
                Text(title)
                    .lineLimit(
                        titleLineLimit.number,
                        reservesSpace: titleLineLimit.reservesSpace
                    )
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(titleForegroundStyle)
                
                if bodyText != nil || labelText != nil {
                    Spacer(minLength: .space.small)
                }
                
                if let bodyText {
                    bodyText
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                }
                
                if let labelText {
                    labelText
                        .lineLimit(1)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.defaultInverse)
                }
            }
            .padding(DesignToken.Spacing.large)
            .fixedSize(horizontal: false, vertical: true)

        }
        .background { background }
        .border(
            color: borderColor,
            borderStyle: .borderStyleSolid,
            borderWidth: .borderWidthHairline,
            borderRadius:  .borderRadiusLarge
        )
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        .shadow(type: .shadow04)
    }
    
    @ViewBuilder
    func badgeView() -> some View {
        if let badgeText {
            badgeText
                .textStyle(.labelExtraSmall)
                .foregroundStyle(.theme.text.success)
                .padding(.vertical, with: .spaceSmall)
                .padding(.horizontal, with: .spaceMedium)
                .background {
                    Capsule().fill(.theme.background.bonvoyWhite)
                }
                .offset(x: 2, y: -2)
        }
    }
}

#Preview {
    HStack(space: .spaceLarge) {
        SmallVerticalCardView(
            tagIcon: .system(type: .add_to_calendar),
            tag: "Trending",
            imageURL: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
            title: "Property",
            labelText: Text("Label content"),
            background: {
                AsyncImageView(url: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"))
                    .blur(radius: 5)
                    .overlay(.theme.gradientOverlay.default)
            }
        )


        .environment(\.isSmallHeroViewTagStickingEdge, false)
        .fixedSize(horizontal: false, vertical: false)
        
        SmallVerticalCardView(
            tag: "Trending",
            imageResource: ImageResource(name: "PlaceholderTableImage", bundle: .module),
            title: "Property Name",
            labelText: Text("label content")
        )


        .aspectRatio(163.0 / 240, contentMode: .fit)
    }

    .padding(.horizontal, 16)
}

#Preview {
    SmallVerticalCardView(
        tag: "Trending",
        imageResource: ImageResource(name: "PlaceholderTableImage", bundle: .module),
        brandLogo: .marriott,
        title: "Property Name sdfadsa",
        labelText: Text("label content")
    )

    .padding(.horizontal)
    
    SmallVerticalCardView(
        tag: "Trending",
        imageResource: ImageResource(name: "PlaceholderTableImage", bundle: .module),
        brandLogo: .marriott,
        title: "Property Name",
        labelText: Text("label content")
    )

    .padding(.horizontal)
}

#Preview {
    SmallVerticalCardView(
        tag: "Trending",
        imageURL: URL(string: ""),
        brandLogo: .marriott,
        title: "Property Name",
        labelText: Text("label content")
    )
}

#Preview {
    SmallVerticalCardView(
        tagIconURL: URL(cachePath:"/content/dam/marriott-digital/mi/global/brand-logos/hero/marriott-bonvoy-logo-plum-h.png"),
        tag: "Tag with URL icon",
        imageURL: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
        title: "Property Name",
        labelText: Text("label content")
    )
    .environment(\.isSmallHeroViewTagStickingEdge, false)
    .padding(.horizontal)
}

#Preview {
    SmallVerticalCardView(
        tag: "Trending",
        imageResource: ImageResource(name: "PlaceholderTableImage", bundle: .module),
        brandLogo: .marriott,
        title: "Property Name",
        labelText: Text("label content")
    )
    .environment(
        \.smallVerticalCardViewTitleLineLimit,
         TextLineLimitation(
            number: 2,
            reservesSpace: true
         )
    )
    .environment(\.isSmallHeroViewTagStickingEdge, false)
    .aspectRatio(2, contentMode: .fit)
    .padding(.horizontal)
}
