//
//  ImageTileCardView.swift
//  Common
//
//  Created by Alan Downs on 10/25/24.
//

import SwiftUI

/// The image tile card is a single, contained unit that provides a visually compelling tap target by utilizing eye-catching imagery with concise headers.  In cases where an image isn't supplied by hotel partners, the background image will be blurred, along with the featured icon.
public struct ImageTileCardView: View {
    @Environment(\.colorTheme) var theme
    
    public var cardType: ImageTileCardViewType = .square
    public var image: Image
    public var icon: Icon? = nil
    public var heading: String
    public var isImageBackgroundBlurred: Bool = false
    public var hotelBrand: Color.HotelBrand? = nil
    public var onTap: (() -> Void)? = nil
    
    public init(cardType: ImageTileCardViewType, image: Image, icon: Icon? = nil, heading: String, isImageBackgroundBlurred: Bool = false, hotelBrand: Color.HotelBrand? = nil, onTap: (() -> Void)? = nil) {
        self.cardType = cardType
        self.image = image
        self.icon = icon
        self.heading = heading
        self.isImageBackgroundBlurred = isImageBackgroundBlurred
        self.hotelBrand = hotelBrand
        self.onTap = onTap
    }
    
    /// Image height based on card type
    var imageHeight: CGFloat {
        switch cardType {
        case .tall:
            return 184
        case .square:
            return 147
        }
    }
    
    /// Icon color based on brand
    var iconColor: Color {
        if let hotelBrand {
            hotelBrand.category(.brandIcon)
        } else {
            theme.iconColor.iconBasic.colorValue
        }
    }
    
    public var body: some View {
        VStack(alignment: .leading) {
            ZStack(alignment: .bottomLeading) {
                image
                    .resizable()
                    .frame(width: 147, height: imageHeight)
                    .aspectRatio(contentMode: .fill)
                    .blur(radius: isImageBackgroundBlurred ? 25 : 0)
                    .overlay {
                        theme.gradientOverlay.gradientDefault
                    }
                    .cornerRadius(BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
                    
                    iconView
                        .padding(16)
            }
        
            Text(heading)
                .textStyle(.subtitleSmall)
                .foregroundColor(theme.textColor.defaultText.colorValue)
                .padding(.top, 16)
        }
        .onTapGesture {
            onTap?()
        }
    }
    
    @ViewBuilder var iconView: some View {
        if let icon {
            ZStack(alignment: .center) {
                icon.image
                    .resizable()
                    .frame(width: 16, height: 16)
                    .foregroundColor(iconColor)
            }
            .frame(width: 28, height: 28)
            .background(theme.backgroundColor.contentBackground.colorValue)
            .cornerRadius(BorderStyleModifier.BorderRadius.borderRadiusXSmall.radius)
        } else {
            EmptyView()
        }
    }
}

public extension ImageTileCardView {
    enum ImageTileCardViewType {
        case tall
        case square
    }
}

#Preview("Square Image") {
    ImageTileCardView(cardType: .square, image: Image("PlaceholderTableImage", bundle: .module), heading: "Heading")
}

#Preview("Tall Image") {
    ImageTileCardView(cardType: .tall, image: Image("PlaceholderTableImage", bundle: .module), heading: "Heading")
}

#Preview("Blurred Image") {
    ImageTileCardView(cardType: .square, image: Image("PlaceholderTableImage", bundle: .module), heading: "Heading", isImageBackgroundBlurred: true)
}

#Preview("Square With Icon Image") {
    ImageTileCardView(cardType: .square, image: Image("PlaceholderTableImage", bundle: .module), icon: Icon.hospitality(type: .airport),heading: "Heading")
}
