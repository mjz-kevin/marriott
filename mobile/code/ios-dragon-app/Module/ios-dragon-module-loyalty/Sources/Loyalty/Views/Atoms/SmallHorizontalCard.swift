//
//  SmallHorizontalCard.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/9.
//

import SwiftUI
import CommonData
import CommonUI


struct PropertySmallHorizontalCard: View {
    var property: PropertyData = .nycmq
    var overlayText: String = ""

    var body: some View {
        SmallHorizontalCard(
            heading: property.name,
            overlayText: overlayText,
            imageURL: property.primaryImageUrl
        )
    }
}

struct SmallHorizontalCard: View {
    var heading: String
    var overlayText: String? = nil
    var imageURL: String? = nil
    
    enum Constants {
        static let imageSizeHeight: Double = 109.0
    }
    
    @ViewBuilder
    var actionOverlay: some View {
        if let overlayText: String {
            HStack(alignment: .top, spacing: SpaceToken.spaceSmall.size) {
                Text(overlayText)
                    .accessibilityIdentifier("horizontalPropertyOverlayText")
            }
            .padding(with: .spaceMedium)
            .background(.theme.solidOverlay.blur)
            .clipShape(RoundedRectangle(cornerRadius: 8))
            .foregroundStyle(.theme.text.defaultInverse)
            .textStyle(.bodyExtraSmall)
            .padding(.top, .space.medium)
        }
    }
    
    init(heading: String,
         overlayText: String? = nil,
         imageURL: String? = nil) {
        self.heading = heading
        self.overlayText = overlayText
        self.imageURL = imageURL
    }
    
    var body: some View {
        StandardCard(cardType: .type1) {
            HStack(alignment: .center, spacing: 0) {
                image
                    .frame(width: Constants.imageSizeHeight, height: Constants.imageSizeHeight)
                    .aspectRatio(1, contentMode: .fill)
                    .clipped()
                Text(heading)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .fixedSize(horizontal: false, vertical: true)
                    .lineLimit(2, reservesSpace: false)
                    .padding(.space.large)
                    .accessibilityIdentifier("horizontalPropertyName")
                    .safeAreaPadding(DesignToken.SpaceRole.cardMarginDefault)
                    .background(.theme.background.content)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .clipped()
        }
        .overlay(alignment: .topLeading) {
            if overlayText?.nilIfBlank() != nil {
                actionOverlay
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("horizontalProperty")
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
        .accessibilityIdentifier("horizontalPropertyImage")
    }
}

#Preview("Recommended for You", traits: .english) {
    @Previewable @Environment(\.colorTheme) var colorTheme
    
    ScrollView {
        VStack(alignment: .leading) {
            Text("Recommended for You")
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
            
            
            ScrollView(.horizontal, showsIndicators: false) {
                LazyHStack {
                    ForEach(PropertyData.mostLovedProperties) { property in
                        PropertySmallHorizontalCard(property: property, overlayText: "9 Offers")
                            .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: 16)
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
