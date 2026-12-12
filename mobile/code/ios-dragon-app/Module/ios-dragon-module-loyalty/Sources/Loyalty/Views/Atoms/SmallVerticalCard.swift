//
//  SmallVerticalCard.swift
//  CommonUI
//
//  Created by Bain Kennedy on 5/7/25.
//

import SwiftUI
import CommonData
import CommonUI


struct PropertySmallVerticalCard<Content: View>: View {
    var property: PropertyData = .nycmq

    var actionOverlay: () -> Content

    var body: some View {
        SmallVerticalCard(
            heading: property.name,
            brandCode: property.brandCode,
            imageURL: property.primaryImageUrl,
            actionOverlay: actionOverlay
        )
    }
}

struct SmallVerticalCard<Content: View>: View {
    @Environment(\.colorTheme) var colorTheme

    var heading: String
    var label: String? = nil
    var bodyLabel: String? = nil
    var brandCode: String? = nil
    var imageURL: String? = nil
    
    var icon: Icon? = nil

    var actionOverlay: Content
    
    init(heading: String,
         label: String? = nil,
         bodyLabel: String? = nil,
         brandCode: String? = nil,
         imageURL: String? = nil,
         icon: Icon? = nil,
         @ViewBuilder actionOverlay: () -> Content) {
        self.heading = heading
        self.label = label
        self.bodyLabel = bodyLabel
        self.brandCode = brandCode
        self.imageURL = imageURL
        self.icon = icon
        self.actionOverlay = actionOverlay()
    }
    
    var body: some View {
        StandardCard(cardType: .type1) {
            VStack(alignment: .leading, spacing: 0) {
                GeometryReader { proxy in
                    image
                        .frame(width: proxy.size.width)
                        .overlay(alignment: .bottomLeading) {
                            if let brandCode {
                                BrandLogoImage(brandCode: brandCode, renderingMode: .template(AnyShapeStyle(.white)))
                                    .frame(height: 32)
                                    .padding(with: .spaceLarge)
                                    .accessibilityIdentifier("wishlistPropertyIcon")
                            }
                        }
                }
                
                VStack(alignment: .leading, space: .spaceMedium) {
                    Text(heading)
                        .textStyle(.subtitleSmall)
                        .fixedSize(horizontal: false, vertical: true)
                        .allowsTightening(true)
                        .lineLimit(2, reservesSpace: true)
                        .accessibilityIdentifier("wishlistPropertyName")
                    
                    Group {
                        if let label {
                            Text(label)
                                .textStyle(.labelSmall)
                                .accessibilityIdentifier("propertyLabel")
                        } else if let bodyLabel {
                            Text(bodyLabel)
                                .textStyle(.bodyExtraSmall)
                                .accessibilityIdentifier("propertyBodyLabel")
                        }
                    }
                    .lineLimit(2, reservesSpace: true)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                }
                .safeAreaPadding(DesignToken.SpaceRole.cardMarginDefault)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(colorTheme.backgroundColor.contentBackground.colorValue)
            }
            .clipped()
        }
        .overlay(alignment: .topTrailing) {
            actionOverlay
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("wishlistProperty")
    }
    
    @ViewBuilder
    var image: some View {
        Group {
            if let imageURL {
                AsyncImageView(marriottURL: imageURL, fit: .thumbnail)
            } else {
                Image("Preview/Golf", bundle: .module)
                    .resizable()
                    .scaledToFill()
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("wishlistPropertyImage")
    }
}

extension SmallVerticalCard where Content == EmptyView {
    init(heading: String, label: String? = nil, bodyLabel: String? = nil, brandCode: String? = nil, imageURL: String? = nil, icon: Icon? = nil) {
        self.heading = heading
        self.label = label
        self.bodyLabel = bodyLabel
        self.brandCode = brandCode
        self.imageURL = imageURL
        self.icon = icon
        self.actionOverlay = { EmptyView() }()
    }
}

#Preview("Most Loved Properties", traits: .english) {
    @Previewable @Environment(\.colorTheme) var colorTheme
    
    ScrollView {
        VStack(alignment: .leading) {
            Text("Most Loved Properties")
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
            
            
            ScrollView(.horizontal, showsIndicators: false) {
                LazyHStack {
                    ForEach(PropertyData.mostLovedProperties) { property in
                        PropertySmallVerticalCard(property: property) {
                            EmptyView()
                        }
                            .aspectRatio(3/4, contentMode: .fit)
                            .containerRelativeFrame(.horizontal, count: 2, span: 1, spacing: 10)
                            .clipped()
                        
                    }
                }
                .scrollTargetLayout()
            }
            .scrollTargetBehavior(.viewAligned)
        }
    }
    .appMargin()
}


#Preview(traits: .english) {
    @Previewable @State var favorited: Bool = false
    @Previewable @State var favorited2: Bool = false

    ScrollableHStack(type: .fixedWidthMedium) {
        SmallVerticalCard(
            heading: "Marriott's Grande Vista 2"
        ) {
            SquareButton(icon: .system(type:  favorited2 ? .heart_filled : .heart_outline), isSizeSmall: true, inverse: true) {
                print("Heart Button 2")
                favorited2.toggle()
            }
            .padding(8)
        }
    }
    .appMargin()
}

#Preview(traits: .english) {
    SmallVerticalCard(
        heading: "The Lexington Hotel, Autograph Collection",
        label: "Points on Flights"
    )
}

#Preview(traits: .english) {
    SmallVerticalCard(
        heading: "The Lexington Hotel, Autograph Collection",
        bodyLabel: "Points on Flights"
    )
}
