//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/17/25.
//

import SwiftUI

public enum ExpandableCardImage {
    case image(image: Image, maxHeight: CGFloat? = nil)
    case icon(icon: Icon)
}

public enum ExpanbacleCardButtonType {
    case text(text: String)
    case icon(icon: Icon)
}

public struct ExpandableCardView: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    
    @Binding var selected: Bool
    var brandColor: Color.HotelBrand
    var image: ExpandableCardImage
    var subtitle: LocalizedStringResource
    var priceValue: LocalizedStringResource
    var priceBody: LocalizedStringResource
    var buttonType: ExpanbacleCardButtonType
    var expandedBody: LocalizedStringResource? = nil
    var expandedLabel: LocalizedStringResource? = nil
    var expandedTextLink: LocalizedStringResource? = nil
    var expandedTextLinkAction: (() -> Void)? = nil
    
    public init(selected: Binding<Bool>, brandColor: Color.HotelBrand, image: ExpandableCardImage, subtitle: LocalizedStringResource, priceValue: LocalizedStringResource, priceBody: LocalizedStringResource, buttonType: ExpanbacleCardButtonType, expandedBody: LocalizedStringResource? = nil, expandedLabel: LocalizedStringResource? = nil, expandedTextLink: LocalizedStringResource? = nil, expandedTextLinkAction: (() -> Void)? = nil) {
        self._selected = selected
        self.brandColor = brandColor
        self.image = image
        self.subtitle = subtitle
        self.priceValue = priceValue
        self.priceBody = priceBody
        self.buttonType = buttonType
        self.expandedBody = expandedBody
        self.expandedLabel = expandedLabel
        self.expandedTextLink = expandedTextLink
        self.expandedTextLinkAction = expandedTextLinkAction
    }
    
    private var showExpandedTextLink: Bool {
        expandedTextLink != nil && expandedTextLinkAction != nil
    }
    
    public var body: some View {
        StandardCard(cardType: .type1) {
            Button(action: {
                selected.toggle()
            }) {
                VStack(spacing: 0) {
                    HStack(alignment: .center, spacing: 0) {
                        if case .icon(let icon) = image {
                            ZStack(alignment: .center) {
                                Image(icon: icon)
                                    .resizable()
                                    .frame(width: 24, height: 24)
                                    .foregroundStyle(brandColor.category(.brandIcon))
                            }
                            .frame(width: 54, height: 69)
                            .background(brandColor.category(.brandActionBackground).opacity(0.08), in: Rectangle())
                            .cornerRadius(0)
                        } else if case .image(let image, let maxHeight) = image {
                            image
                                .constrain(
                                    minWidth: 54,
                                    maxWidth: 54,
                                    minHeight: 69,
                                    maxHeight: min(84, maxHeight ?? 84),
                                    contentMode: .fill
                                )
                        }
                        HStack(alignment: .center, space: .spaceMedium) {
                            VStack(alignment: .leading, space: .spaceSmall) {
                                Text(subtitle)
                                    .lineLimit(3)
                                    .textStyle(.subtitleMedium)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                    .multilineTextAlignment(.leading)
                                    
                                HStack(alignment: .firstTextBaseline, space: .spaceSmall) {
                                    Text(priceValue)
                                        .textStyle(.priceSmall)
                                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                        .multilineTextAlignment(.leading)
                                    Text(priceBody)
                                        .textStyle(.bodyExtraSmall)
                                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                        .multilineTextAlignment(.leading)
                                }
                            }
                            Spacer()
                            if case .icon(let icon) = buttonType {
                                Image(icon: icon)
                                    .resizable()
                                    .frame(width: 24, height: 24)
                                    .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                            } else if case .text(let text) = buttonType {
                                Text(text)
                                    .textStyle(.buttonSmall)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                    .multilineTextAlignment(.leading)
                            }
                        }
                        .padding(with: .spaceLarge)
                    }
                    if selected {
                        HorizontalDivider()
                        VStack(alignment: .leading, spacing: 0) {
                            if let expandedBody = expandedBody {
                                Text(expandedBody)
                                    .textStyle(.bodyExtraSmall)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                    .multilineTextAlignment(.leading)
                            }
                            if (expandedBody != nil && (expandedLabel != nil || showExpandedTextLink)) {
                                Spacer()
                                    .frame(height: SpaceToken.spaceDemiLarge.size)
                            }
                            if let expandedLabel = expandedLabel {
                                Text(expandedLabel)
                                    .textStyle(.labelExtraSmall)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                    .multilineTextAlignment(.leading)
                            }
                            if (expandedLabel != nil && showExpandedTextLink) {
                                Spacer()
                                    .frame(height: SpaceToken.spaceSmall.size)
                            }
                            if let expandedTextLink = expandedTextLink, let action = expandedTextLinkAction {
                                TertiaryButton(expandedTextLink, type: .underline, customTextColor: colorTheme.textColor.alternateText.colorValue, verticalPadding: 3, action: action)
                            }
                        }
                        .padding([.leading, .top, .trailing], with: .spaceLarge)
                        .padding(.bottom, expandedTextLink != nil ? 15 : SpaceToken.demiXLarge.size)
                    }
                }
            }
        }
        .shadow(type: selected ? .none : .shadow02)
        .overlay {
            RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius, style: RoundedCornerStyle.continuous)
                .stroke(selected ? brandColor.category(.brandIcon) : Color.clear)
        }
    }
}

#Preview {
    @Previewable @State var selected1: Bool = false
    @Previewable @State var selected2: Bool = false
    @Previewable @State var selected3: Bool = false
    @Previewable @State var selected4: Bool = false
    @Previewable @State var selected5: Bool = true
    @Previewable @State var selected6: Bool = true
    @Previewable @State var selected7: Bool = true
    @Previewable @State var selected8: Bool = true
    
    ScrollView {
        VStack {
            ExpandableCardView(selected: $selected1, brandColor: Color.HotelBrand.marriottHotels, image: .image(image: Image("Preview/Cruise", bundle: .module), maxHeight: 69), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .text(text: selected1 ? "Remove" :"Add"), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.")
            
            ExpandableCardView(selected: $selected2, brandColor: Color.HotelBrand.marriottHotels, image: .image(image: Image("Preview/Cruise", bundle: .module), maxHeight: 69), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .icon(icon: selected2 ? .system(type: .minus) : .system(type: .plus)), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.")
            
            ExpandableCardView(selected: $selected3, brandColor: Color.HotelBrand.marriottHotels, image: .icon(icon: .hospitality(type: .bed)), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .text(text: selected3 ? "Remove" :"Add"), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.")
            ExpandableCardView(selected: $selected4, brandColor: Color.HotelBrand.marriottHotels, image: .icon(icon: .hospitality(type: .bed)), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .icon(icon: selected4 ? .system(type: .minus) : .system(type: .plus)), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.")
            
            ExpandableCardView(selected: $selected5, brandColor: Color.HotelBrand.marriottHotels, image: .image(image: Image("Preview/Cruise", bundle: .module), maxHeight: 69), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .text(text: selected5 ? "Remove" :"Add"), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.")
            
            ExpandableCardView(selected: $selected6, brandColor: Color.HotelBrand.marriottHotels, image: .icon(icon: .hospitality(type: .bed)), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .icon(icon: selected6 ? .system(type: .minus) : .system(type: .plus)), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.")
            
            ExpandableCardView(selected: $selected7, brandColor: Color.HotelBrand.marriottHotels, image: .image(image: Image("Preview/Cruise", bundle: .module), maxHeight: 69), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .text(text: selected7 ? "Remove" :"Add"), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.", expandedLabel: "Note: Not required for service animals", expandedTextLink: "Service Animal Policy", expandedTextLinkAction: {})
            
            ExpandableCardView(selected: $selected8, brandColor: Color.HotelBrand.marriottHotels, image: .icon(icon: .hospitality(type: .bed)), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .icon(icon: selected8 ? .system(type: .minus) : .system(type: .plus)), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.", expandedLabel: "Note: Not required for service animals", expandedTextLink: "Service Animal Policy", expandedTextLinkAction: {})
        }
        .padding(20)
        .previewLocale()
        .frame(width: 350)
    }
}
