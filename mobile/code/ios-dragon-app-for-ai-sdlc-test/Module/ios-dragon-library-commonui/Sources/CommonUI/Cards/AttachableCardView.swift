//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/17/25.
//

import SwiftUI

public enum AttachableCardType {
    case icon(icon: Icon, heading: LocalizedStringResource, iconColor: Color.HotelBrand)
    case price(price1Heading: String, price1Body: String, price2Heading: String? = nil, price2Body: String? = nil, label: String? = nil)
}

public struct AttachableCardView: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    
    var type: AttachableCardType
    var action: () -> Void
    
    public init(type: AttachableCardType, action: @escaping () -> Void) {
        self.type = type
        self.action = action
    }
    
    public var body: some View {
        VStack(alignment: .leading, space: .spaceSmall) {
            HorizontalDivider()
            if case .icon(let icon, let heading, let hotelBrand) = type {
                Button(action: action) {
                    HStack(space: .spaceLarge) {
                        Image(icon: icon)
                            .resizable()
                            .frame(width: 24, height: 24)
                            .foregroundStyle(hotelBrand.category(.brandIcon))
                        Text(heading)
                            .textStyle(.buttonSmall)
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        Spacer()
                        Image(icon: Icon.system(type: .arrow_right))
                            .resizable()
                            .frame(width :24, height: 24)
                            .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                    }
                    .padding(with: .spaceLarge)
                }
            } else if case .price(let price1Heading, let price1Body, let price2Heading, let price2Body, let label) = type {
                Button(action: action) {
                    VStack(alignment: .leading, space: .spaceSmall) {
                        HStack(alignment: .center, space: .spaceSmall) {
                            Text(price1Heading)
                                .textStyle(.subtitleExtraLarge)
                                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            Text(price1Body)
                                .textStyle(.labelExtraSmall)
                                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                .alignmentGuide(SwiftUICore.VerticalAlignment.center) { context in
                                    context[.top] + 3
                                }
                            Spacer()
                            Image(icon: Icon.system(type: .arrow_right))
                                .resizable()
                                .frame(width :24, height: 24)
                                .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                        }
                        HStack(space: .spaceSmall) {
                            if let price2Heading = price2Heading {
                                Text(price2Heading)
                                    .textStyle(.subtitleMedium)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            }
                            if let price2Body = price2Body {
                                Text(price2Body)
                                    .textStyle(.labelExtraSmall)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            }
                        }
                        if let label = label {
                            Text(label)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                        }
                    }
                    .padding(with: .spaceLarge)
                }
            }
        }
    }
}

#Preview {
    VStack(spacing: 0) {
        AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay"), action: {})
        AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay", price2Heading: "$500", price2Body: "USD / Night"), action: {})
        AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay", price2Heading: "$500", price2Body: "USD / Night", label: "Taxes & Fees Included"), action: {})
        AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay", label: "Taxes & Fees Included"), action: {})
        AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay", price2Heading: "$500", price2Body: "USD / Night", label: "Taxes & Fees Included"), action: {})
        AttachableCardView(type: .icon(icon: Icon.hospitality(type: .checkin), heading: "Check in", iconColor: Color.HotelBrand.marriottHotels), action: {})
    }
    .previewLocale()
}
