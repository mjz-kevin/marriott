//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 11/4/24.
//

import SwiftUI

/// The Empty State card is a single, contained unit that prominently communicates a single message and provides a button to encourage the user to take action.
public struct EmptyStateCardView: View {
    @Environment(\.colorTheme) var theme
    
    public var cardType: CardType = .standard
    public var bodyText: String
    public var icon: Icon?
    public var buttonTitle: String? = nil
    public var buttonOnTap: (() -> Void)? = nil
    
    public init(cardType: CardType = .standard, bodyText: String, icon: Icon? = nil, buttonTitle: String? = nil, buttonOnTap: (() -> Void)? = nil) {
        self.cardType = cardType
        self.bodyText = bodyText
        self.icon = icon
        self.buttonTitle = buttonTitle
        self.buttonOnTap = buttonOnTap
    }
    
    public var body: some View {
        ZStack(alignment: .center) {
            VStack {
                HStack(alignment: .top) {
                    iconView()
                    
                    VStack {
                        Text(bodyText)
                            .foregroundColor(theme.textColor.defaultText.colorValue)
                            .multilineTextAlignment(cardType == .noIcon ? .center : .leading)
                            .textStyle(.bodySmall)
                            .accessibilityIdentifier("emptyStateBodyText")

                        buttonView()
                    }
                }
            }
            .padding(16)
        }
        .border(color: theme.borderColor.borderDefault.colorValue, borderStyle: .borderStyleDotted, borderWidth: .borderWidthMedium, borderRadius: .borderRadiusXSmall)
    }
    
    @ViewBuilder func iconView() -> some View {
        switch cardType {
        case .noIcon:
            EmptyView()
        default:
            icon?.image
                .resizable()
                .frame(width: 24, height: 24)
                .foregroundColor(theme.iconColor.iconDefault.colorValue)
                .padding(.trailing, 16)
                .accessibilityIdentifier("emptyStateIcon")
        }
    }
    
    @ViewBuilder func buttonView() -> some View {
        switch cardType {
        case .noButton:
            EmptyView()
        case .noIcon:
            PrimaryButton(LocalizedStringResource(stringLiteral: buttonTitle ?? ""), type: .small, action: {
                buttonOnTap?()
            })
            .padding(.top, 16)
        case .standard:
            HStack {
                PrimaryButton(LocalizedStringResource(stringLiteral: buttonTitle ?? ""), type: .small, action: {
                    buttonOnTap?()
                })
                
                Spacer()
            }
            .padding(.top, 16)
        }
    }
}

// MARK: - Configuration Types
public extension EmptyStateCardView {
    enum CardType: Equatable {
        case standard
        case noButton
        case noIcon
    }
}

#Preview("Standard Card") {
    EmptyStateCardView(bodyText: "alskdjglkasjdg alskdj laskdjf lkwef wefwe f asdflk jasdlkfj asldkjf", icon: .hospitality(type: .accessibility), buttonTitle: "Button")
}

#Preview("No Button Card") {
    EmptyStateCardView(cardType: .noButton, bodyText: "alskdjglkasjdg asdf sdf sdfwe weg lskdj laskdjf lk asdflk jasdlkfj asldkjf", icon: .hospitality(type: .accessibility))
}

#Preview("No Icon Card") {
    EmptyStateCardView(cardType: .noIcon, bodyText: "alskdjglkasjdg alskdj laskdjf lk a asdf asdf sdfwrf wergasdflk jasdlkfj asldkjf", buttonTitle: "Button")
}
