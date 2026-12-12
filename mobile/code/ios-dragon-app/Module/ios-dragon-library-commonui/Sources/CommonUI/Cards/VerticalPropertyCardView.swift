//
//  VerticalPropertyCardView.swift
//  CommonUI
//
//  Created by Tao on 2025/8/1.
//

import Foundation
import SwiftUI

/// o-card-propertyVertical
public struct VerticalPropertyCardView<HeroContent: View>: View {
    public enum CardType {
        case small
        case large
    }
    
    @Environment(\.colorTheme) var colorTheme
    @State var heroSize: CGSize?
    
    let title: String
    let bodyContent: String?
    @ViewBuilder let heroContent: () -> HeroContent
    
    public init(
        title: String,
        bodyContent: String? = nil,
        @ViewBuilder heroContent: @escaping () -> HeroContent
    ) {
        self.title = title
        self.bodyContent = bodyContent
        self.heroContent = heroContent
    }
    
    public init(
        type: CardType,
        imageResource: ImageResource?,
        brandLogo: BrandLogo? = nil,
        title: String,
        bodyContent: String? = nil,
    ) where HeroContent == StandardHeroView<Image> {
        self.init(title: title, bodyContent: bodyContent) {
            StandardHeroView(
                brandLogo: brandLogo,
                type: {
                    switch type {
                    case .large: return .default
                    case .small: return .small
                    }
                }(),
                imageResource: imageResource,
            )
        }
    }
    
    public var body: some View {
        let shape = RoundedRectangle(cornerRadius: .borderRadius.large)
        VStack(alignment: .leading, spacing: 0) {
            heroContent()
                .onFrameChange(coordinateSpace: .local) { rect in
                    heroSize = rect.size
                }

            VStack(alignment: .leading, space: .spaceMedium) {
                Text(title)
                    .lineLimit(1)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                if let bodyContent {
                    Text(bodyContent)
                        .lineLimit(1)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
            .padding(DesignToken.Spacing.large)
            .frame(maxWidth: heroSize?.width, alignment: .leading)
            
        }
        .clipShape(shape)
        .background {
            shape
                .fill(.theme.background.card)
                .stroke(.theme.border.card, lineWidth: .borderWidth.thin)
                .shadow(type: .shadow04)
        }
    }
}

#Preview {
    VerticalPropertyCardView(
        type: .small,
        imageResource: ImageResource(name: "PlaceholderTableImage", bundle: .module),
        brandLogo: .acHotels,
        title: "Property Name",
        bodyContent: "Body content"
    )
    VerticalPropertyCardView(
        type: .large,
        imageResource: ImageResource(name: "PlaceholderTableImage", bundle: .module),
        brandLogo: .marriott,
        title: "Property Name",
        bodyContent: "Body content"
    )
}
