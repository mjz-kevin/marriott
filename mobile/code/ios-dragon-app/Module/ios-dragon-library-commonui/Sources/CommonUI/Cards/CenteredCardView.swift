//
//  CenteredCardView.swift
//  Common
//
//  Created by Alan Downs on 10/28/24.
//

import SwiftUI

/// The Centered card is a single, contained unit that displays content and actions on a single topic. The elements on the card are positioned vertically to establish hierarchy with the hero image (when included) at the top of the card followed by the card header, title, body copy, and button(s) if displayed.  
public struct CenteredCardView: View {
    @Environment(\.colorTheme) var theme
    
    var cardType: CardType = .standard
    var headerText: String
    var bodyText: String? = nil
    var buttonType: ButtonType = .hidden
    var hotelBrand: Color.HotelBrand? = nil
    var cardOnTap: (() -> Void)? = nil
    var buttonOnTap: (() -> Void)? = nil
    
    public init(cardType: CardType = .standard, headerText: String, bodyText: String? = nil, buttonType: ButtonType = .hidden, hotelBrand: Color.HotelBrand? = nil, cardOnTap: (() -> Void)? = nil, buttonOnTap: (() -> Void)? = nil) {
        self.cardType = cardType
        self.headerText = headerText
        self.bodyText = bodyText
        self.buttonType = buttonType
        self.hotelBrand = hotelBrand
        self.cardOnTap = cardOnTap
        self.buttonOnTap = buttonOnTap
    }
    /// Top padding for different top element layouts/card type
    var topPadding: CGFloat {
        switch cardType {
        case .standard:
            return 24
        case .imageTopOffset,
             .imageTopHeader,
             .iconStandard:
            return 16
        case .iconSmall:
            return 12
        }
    }
    
    /// Icon color based on card type
    var iconColor: Color {
        switch cardType {
        case .iconStandard,
             .iconSmall:
            hotelBrand?.category(.brandIcon) ?? .clear
        default:
            .clear
        }
    }
    
    /// Header text style based on card type
    var headerTextStyle: TextStyleModifier.Style {
        switch cardType {
        case .iconSmall:
            .subtitleSmall
        default:
            .subtitleMedium
        }
    }
    
    public var body: some View {
        StandardCard() {
            VStack {
                imageView
                iconView
                
                VStack {
                    Text(headerText)
                        .foregroundColor(theme.textColor.defaultText.colorValue)
                        .textStyle(headerTextStyle)
                        .padding(.bottom, 8)
                    
                    bodyTextView
                    
                    // TODO add button
                }
                .padding(.top, topPadding)
                .padding(.bottom, 24)
                .padding(.horizontal, 32)
            }
        }
        .onTapGesture {
            cardOnTap?()
        }
    }
    
    @ViewBuilder var imageView: some View {
        switch cardType {
        case .imageTopOffset(let image):
            image
                .resizable()
                .frame(width: 56, height: 56)
                .shadow(type: .shadow02)
                .padding(.top, -28)
        case .imageTopHeader(let image):
            image
                .resizable()
                .frame(width: 164, height: 32)
                .padding(.top, 24)
        default:
            EmptyView()
        }
    }
    
    @ViewBuilder var iconView: some View {
        switch cardType {
        case .iconStandard(let icon):
            ZStack(alignment: .center) {
                icon.image
                    .resizable()
                    .frame(width: 32, height: 32)
                    .foregroundColor(iconColor)
                    .padding(24)
                    .border(color: theme.borderColor.cardBorderDefault.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusCircle(radius: 100))
            }
            .frame(width: 80, height: 80)
            .padding(.top, 16)
        case .iconSmall(let icon):
            ZStack(alignment: .center) {
                icon.image
                    .resizable()
                    .frame(width: 32, height: 32)
                    .foregroundColor(iconColor)
            }
            .padding(.top, 16)
        default:
            EmptyView()
        }
    }
    
    @ViewBuilder var bodyTextView: some View {
        if let bodyText {
            Text(bodyText)
                .foregroundStyle(theme.textColor.alternateText.colorValue)
                .textStyle(.labelExtraSmall)
                .multilineTextAlignment(.center)
                .padding(.bottom, 16)
        } else {
            EmptyView()
        }
    }
    
    @ViewBuilder var buttonView: some View {
        switch buttonType {
        case .primary(let title):
            PrimaryButton(LocalizedStringResource(stringLiteral: title)) {
                buttonOnTap?()
            }
        case .tertiary(let title):
            TertiaryButton(LocalizedStringResource(stringLiteral: title)) {
                buttonOnTap?()
            }
        default:
            EmptyView()
        }
    }
}

// MARK: - Configuration types
public extension CenteredCardView {
    /// Centered Card layout configuration type
    enum CardType: Equatable {
        case standard
        case imageTopOffset(image: Image)
        case imageTopHeader(image: Image)
        case iconStandard(icon: Icon)
        case iconSmall(icon: Icon)
        
        // equatable conformance
        static public func == (lhs: CardType, rhs: CardType) -> Bool {
            switch (lhs, rhs) {
            case (.standard, .standard):
                return true
            case (.imageTopOffset, .imageTopOffset):
                return true
            case (.imageTopHeader, .imageTopHeader):
                return true
            case (.iconStandard, .iconStandard):
                return true
            case (.iconSmall, .iconSmall):
                return true
            default:
                return false
            }
        }
    }
    
    /// Centered Card button configuration type
    enum ButtonType {
        case hidden
        case primary(title: String)
        case tertiary(title: String)
    }
}

#Preview("Standard") {
    CenteredCardView(headerText: "Subtitle", bodyText: "asdfjalsdkjf laksjdf lakj asdlkfj lasdkfjas asdfasd asdf asdf asdf asdf asd fwegr")
}

#Preview("Image Top Offset") {
    CenteredCardView(cardType: .imageTopOffset(image: Image("MGMIcon", bundle: .module)), headerText: "Subtitle Medium", bodyText: "asdfjalsdkjf laksjdf lakj asdlkfj lasdkfjas asdfasd asdf asdf asdf asdf asd fwegr")
}

#Preview("Image Top Header") {
    CenteredCardView(cardType: .imageTopHeader(image: Image("LogoHeader", bundle: .module)), headerText: "Subtitle Medium", bodyText: "asdfjalsdkjf laksjdf lakj asdlkfj lasdkfjas asdfasd asdf asdf asdf asdf asd fwegr")
}

#Preview("Icon Standard") {
    CenteredCardView(cardType: .iconStandard(icon: .hospitality(type: .accessibility)), headerText: "Subtitle Medium", hotelBrand: .acHotels)
}

#Preview("Icon Small") {
    CenteredCardView(cardType: .iconSmall(icon: .hospitality(type: .accessibility)), headerText: "Subtitle Medium", hotelBrand: .acHotels)
}
