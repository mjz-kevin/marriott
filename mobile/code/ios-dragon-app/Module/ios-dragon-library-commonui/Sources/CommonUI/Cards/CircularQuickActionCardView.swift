//
//  CircularQuickActionCardView.swift
//  Common
//
//  Created by Alan Downs on 10/25/24.
//

import SwiftUI


public enum CircularQuickActionCardType {
    case defaultTint
    case hotelBranded(Color.HotelBrand)
    case custom(Color)
}

/// Quick action cards are single, contained units that are easy to scan and clearly communicate the action when tapped. They can be grouped in a horizontal collection (a-collection-hStacked).
public struct CircularQuickActionCardView: View {
    @Environment(\.colorTheme) var theme
    @Environment(\.hotelBrand) var brandColor
    
    var icon: Icon
    var title: LocalizedStringResource
    var type: CircularQuickActionCardType = .defaultTint

    var isBackgroundBranded: Bool = false
    var size: CGFloat
    
    
    public init(icon: Icon,
                title: LocalizedStringResource,
                type: CircularQuickActionCardType = .defaultTint,
                isBackgroundBranded: Bool = false,
                size: CGFloat = 64
    ) {
        self.icon = icon
        self.title = title
        self.type = type
        self.isBackgroundBranded = isBackgroundBranded
        self.size = size
    }
    
    var hotelBranded: Bool {
        if case .hotelBranded = type {
            return true
        } else {
            return false
        }
    }
    
    /// Icon color based on isBackgroundBranded
    var iconColor: Color {
        switch type {
        case .defaultTint:
            return .primary
        case .hotelBranded(let hotelBrand):
            return isBackgroundBranded ? hotelBrand.category(.brandActionReverse) : hotelBrand.category(.brandIcon)
        case .custom(let color):
            return color
        }
    }
    
    /// Background color based on isBackgroundBranded
    var backgroundColor: Color? {
        if case .hotelBranded(let hotelBrand) = type, isBackgroundBranded {
            return hotelBrand.category(.brandActionBackground)
        } else {
            return nil
        }
    }
    
    var useIconColor: Bool {
        if case .defaultTint = type {
            return false
        } else {
            return true
        }
    }
    
    public var body: some View {
        VStack {
            StandardCard(cardType: .type5(backgroundColor: backgroundColor)) {
                ZStack {
                    Color.clear
                        .frame(width: size, height: size)
                    
                    icon.image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(useIconColor ? AnyShapeStyle(iconColor) : AnyShapeStyle(TintShapeStyle()) )
                        .accessibilityIdentifier("quickActionIcon")
                }
            }
            
            Text(title)
                .foregroundColor(theme.textColor.defaultText.colorValue)
                .textStyle(.bodyExtraSmall)
                .frame(width: size)
                .multilineTextAlignment(.center)
                .lineLimit(2)
                .accessibilityIdentifier("quickActionTitle")
        }
    }
}

#Preview("Standard Quick Action Card") {
    CircularQuickActionCardView(icon: .hospitality(type: .activity), title: "Action", type: .hotelBranded(.cityExpress))
}

#Preview("Standard Quick Action Card - long title") {
    CircularQuickActionCardView(icon: .hospitality(type: .activity), title: "Quick Action Text", type: .hotelBranded(.cityExpress))
}

#Preview("Branded Quick Action Card") {
    CircularQuickActionCardView(icon: .hospitality(type: .alarm), title: "Action", type: .hotelBranded(.cityExpress), isBackgroundBranded: true)
}

#Preview("Default Using Tint") {
    HStack {
        CircularQuickActionCardView(icon: .hospitality(type: .alarm), title: "Just Red")
            .tint(.red)
        CircularQuickActionCardView(icon: .hospitality(type: .alarm), title: "Silver Middle")
    }
    .tint(.loyaltyGradient.silverMiddle)
}
