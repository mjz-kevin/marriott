//  CreditCardCard.swift
//  Common
//
//  Created by Bain Kennedy on 11/18/24.
//

import SwiftUI
import Common
 
public struct CreditCardLargeView<ImageContent: View>: View {
    @Environment(\.colorTheme) var colorTheme
    
    @ViewBuilder private let imageContent: ImageContent
    var variant: Variant
    var headlineTitle: String
    var caption: String? = nil
    
    var extraTerms: String? = nil
    
    let actionText: String?
    var action: () -> Void
    
    public enum Variant {
        case `default`
        case math
    }
    
    public init(
        @ViewBuilder imageContent: () -> ImageContent,
        variant: Variant = .default,
        headlineTitle: String,
        caption: String? = nil,
        extraTerms: String? = nil,
        actionText: String? = "Learn More",
        action: @escaping () -> Void
    ) {
        self.imageContent = imageContent()
        self.variant = variant
        self.headlineTitle = headlineTitle
        self.caption = caption
        self.extraTerms = extraTerms
        self.actionText = actionText
        self.action = action
    }
    
    public init(
        imageURL: URL? = nil,
        variant: Variant = .default,
        headlineTitle: String,
        caption: String? = nil,
        extraTerms: String? = nil,
        actionText: String? = "Learn More",
        action: @escaping () -> Void
    ) where ImageContent == CreditCardRemoteImage {
        self.init(
            imageContent: { CreditCardRemoteImage(url: imageURL) },
            variant: variant,
            headlineTitle: headlineTitle,
            caption: caption,
            extraTerms: extraTerms,
            actionText: actionText,
            action: action
        )
    }
    
    public var body: some View {
        VStack(space: .spaceMedium) {
            imageContent
                .frame(width: 150, height: 95)
                .accessibilityIdentifier("creditCardImage")
            textContent()
        }
        .frame(maxWidth: .infinity)
        .multilineTextAlignment(.center)
        .padding(.bottom, with: .spaceLarge)
        .background {
            StandardCard(cardType: .type1) {
                Color.clear
            }
            .padding(.top, 31.0)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }
    
    @ViewBuilder
    func textContent() -> some View {
        VStack(space: .spaceMedium) {
            VStack(space: .spaceMedium) {
                Text(headlineTitle)
                    .textStyle(.subtitleLarge)
                    .accessibilityIdentifier("creditCardTitle")
             
                if let caption {
                    Text(caption)
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("creditCardBody")
                }
            }
            .foregroundStyle(.theme.text.default)
            
            if variant == .math {
                VStack(space: .spaceMedium) {
                    lineItem("Total Stay", value: "513.54 USD")
                    lineItem("Statement Credit", value: "-250.00 USD")
                    lineItem("Total After Credit*", value: "263.54 USD", lastItem: true)
                }
            }
            
            if let actionText {
                PrimaryButton(LocalizedStringResource(stringLiteral: actionText), type: .small) {
                    action()
                }
                .padding(.vertical, with: .spaceMedium)
            }
            
            if let extraTerms {
                Text(extraTerms)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                    .padding(.top, with: .spaceLarge)
            }
        }
        .padding(.horizontal, .spaceRole.cardMarginDefault)
    }
    
    
    @ViewBuilder
    func lineItem(_ title: String, value: String, lastItem: Bool = false) -> some View {
        HStack {
            Text(title)
                .textStyle(lastItem ? .subtitleMedium : .bodyExtraSmall)
                .foregroundStyle(lastItem ? colorTheme.textColor.defaultText.colorValue : colorTheme.textColor.alternateText.colorValue)
            Spacer()
            Text(value)
                .textStyle(lastItem ? .subtitleMedium : .bodyExtraSmall)
                .foregroundStyle(lastItem ? colorTheme.textColor.successText.colorValue : colorTheme.textColor.defaultText.colorValue)
        }
    }
}

public struct CreditCardRemoteImage: View {
    let url: URL?

    public var body: some View {
        AsyncImageView.BasicView(url)
    }
}

public struct CreditCardSmallView: View {

    @Environment(\.colorTheme) var colorTheme
   
    let imageURL: URL?
    var headlineTitle: String
    var caption: String? = nil
   
    var actionTitle: String? = nil
    
    var vertical: Bool = false
    
    var action: (() -> Void)?
    
    public init(
        imageURL: URL? = nil,
        headlineTitle: String,
        caption: String? = nil,
        actionTitle: String? = nil,
        vertical: Bool = false,
        action: (() -> Void)? = nil
    ) {
        self.imageURL = imageURL
        self.headlineTitle = headlineTitle
        self.caption = caption
        self.actionTitle = actionTitle
        self.vertical = vertical
        self.action = action
    }
    
    public var body: some View {
        Button {
            action?()
        } label: {
            HStack(alignment: .center, spacing: 0) {
                AsyncImageView.BasicView(imageURL) { phase in
                    switch phase {
                    case .success(let image):
                        image.resizable().aspectRatio(contentMode: .fit)
                    default:
                        AsyncImageView.DefaultLoadingView()
                            .frame(width: 90)
                    }
                }
                .frame(height: 50)
                .accessibilityIdentifier("bonvoyCreditCard")
                
                VStack(alignment: .leading, space: .spaceSmall) {
                    Text(headlineTitle)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .accessibilityIdentifier("creditCardHeadline")
                    if let caption {
                        Text(caption)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                            .accessibilityIdentifier("creditCardCaption")
                            .lineLimit(2)
                    }
                    
                    if let actionTitle {
                        Text(actionTitle)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            .padding(.top, 8)
                            .accessibilityIdentifier("creditcardActionTitle")
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal, SpaceToken.spaceLarge.size)
            }
            .padding(.vertical)
            .background {
                StandardCard(cardType: .type1) {
                    Color.clear
                }
                .overlay(alignment: vertical ? .leading : .bottom) {
                    RoundedRectangle(cornerRadius: 16)
                        .mask {
                            GeometryReader { geo in
                                if vertical {
                                    Rectangle()
                                        .frame(width: 6) // Masking half width
                                        .offset(x: geo.size.width - 6)
                                } else {
                                    Rectangle()
                                        .frame(height: 6) // Masking half width
                                        .offset(y: geo.size.height - 6)
                                }
                            }
                        }
                }
                .padding(.leading, 24.0)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
            // This is for the type
            .foregroundStyle(TintShapeStyle())
        }
        .buttonStyle(.navStyle)
    }
}

#Preview("Credit Card Card") {
    let colors: [Color] = [
        .loyaltySolid.memberSolid,
        .loyaltySolid.memberSilver,
        .loyaltySolid.goldSolid,
        .loyaltySolid.platinumSolid,
        .loyaltySolid.titaniumSolid,
        .loyaltySolid.ambassadorSolid,
        .clear
    ]
    
    let imageURL = URL(string: "https://cache.marriott.com/content/dam/marriott-digital/digital-merchandising/global/en_us/cobrand-cards/assets/pdt-cardDays-1500x1404-957961178720116.png")
    
    ScrollView {
        VStack(spacing: 20) {
            CreditCardLargeView(
                imageURL: imageURL,
                headlineTitle: "Earn 75,000 Points",
                caption: "With the Bonvoy Brilliant Amex Card.\nTerms Apply"
            ) {
                print("Pressed")
            }
            
            ForEach(colors, id: \.self) { color in
                Group {
                    CreditCardSmallView(
                        imageURL: imageURL,
                        headlineTitle: "Earn 75,000 Points",
                        caption: "With the Bonvoy Brilliant Amex Card.\nTerms Apply",
                        vertical: true
                    ) {
                        print("Pressed Small Card")
                    }
                    CreditCardSmallView(
                        imageURL: imageURL,
                        headlineTitle: "Earn 100,000 Points",
                        caption: "Unlock your next trip.",
                        actionTitle: "Explore the benefits",
                        vertical: false
                    ) {
                        print("Pressed Small Card")
                    }
                }
                    .tint(color)
            }
            
            CreditCardSmallView(
                imageURL: imageURL,
                headlineTitle: "Earn 75,000 Points",
                vertical: false) {
                print("Pressed Small Card")
            }
        }
        .safeAreaPadding(.all)
    }
}
