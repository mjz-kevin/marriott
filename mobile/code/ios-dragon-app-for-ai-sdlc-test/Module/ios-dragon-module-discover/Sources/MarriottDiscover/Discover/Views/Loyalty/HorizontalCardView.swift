//
//  HorizontalCardView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/5/6.
//

import SwiftUI
import CommonUI
import CommonData

struct HorizontalCardDisplayModel: Identifiable {
    let id: String
    let name: String
    let imageURL: URL?
    let pointsText: String?
    let tracking: LoyaltySubPageModel.Tracking?

    init(id: String, name: String, imageURL: URL?, pointsText: String? = nil, tracking: LoyaltySubPageModel.Tracking?) {
        self.id = id
        self.name = name
        self.imageURL = imageURL
        self.pointsText = pointsText
        self.tracking = tracking
    }

    init?(property: Property, pointsText: String? = nil, tracking: LoyaltySubPageModel.Tracking?) {
        guard let name = property.name, !name.isEmpty else { return nil }
        self.init(
            id: property.id,
            name: name,
            imageURL: property.horizontalCardImageURL,
            pointsText: pointsText,
            tracking: tracking
        )
    }
}

struct HorizontalCardView: View {
    let model: HorizontalCardDisplayModel
    var onClicked: (() -> Void)? = nil

    @Environment(\.openURL) private var openURL

    private var cardWidth: CGFloat {
        UIScreen.main.bounds.width - .space.xLarge * 2
    }

    private var hotelDetailURL: URL? {
        URL(string: "marriottcn://mobile?fid=HI&sr=MRW&m=\(model.id)")
    }

    var body: some View {
        StandardCard(cardType: .type1) {
            HStack(alignment: .center, spacing: .space.large) {
                imageView
                    .frame(width: Constants.imageSize, height: Constants.imageSize)
                    .clipped()

                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(model.name)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        .fixedSize(horizontal: false, vertical: true)
                        .lineLimit(2, reservesSpace: false)
                        .multilineTextAlignment(.leading)

                    if let pointsText = model.pointsText {
                        Text(pointsText)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                            .lineLimit(1)
                    }
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
                .padding([.vertical, .trailing], .space.large)
            }
            .frame(width: cardWidth, height: Constants.cardHeight, alignment: .leading)
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("horizontalHotelCard")
        .onTapGesture {
            if let url = hotelDetailURL {
                openURL(url)
            }
            onClicked?()
        }
    }

    private var imageView: some View {
        DiscoverImageView(url: model.imageURL)
            .accessibilityIdentifier("horizontalHotelCardImage")
    }
}

struct HorizontalCardSkeletonView: View {
    private var cardWidth: CGFloat {
        UIScreen.main.bounds.width - .space.xLarge * 2
    }

    var body: some View {
        StandardCard(cardType: .type1) {
            HStack(alignment: .center, spacing: .space.large) {
                SkeletonImage()
                    .frame(width: Constants.imageSize, height: Constants.imageSize)

                VStack(alignment: .leading, spacing: .space.medium) {
                    SkeletonText(size: .medium, length: .threeQuarters)
                    SkeletonText(size: .small, length: .half)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding([.vertical, .trailing], .space.large)
            }
            .frame(width: cardWidth, height: Constants.cardHeight, alignment: .leading)
        }
    }
}

private enum Constants {
    static let imageSize: CGFloat = 109
    static let cardHeight: CGFloat = 109
}

private extension Property {
    var horizontalCardImageURL: URL? {
        guard let path = media?.primary.first?.path else { return nil }
        if let url = URL(string: path), url.scheme != nil { return url }
        return URL(cachePath: path)
    }
}

#Preview("Horizontal Card", traits: .discover) {
    HorizontalCardView(
        model: .init(
            id: "SHAJW",
            name: "日赛谷丽思卡尔顿卡尔顿卡尔顿卡尔顿隐世酒店",
            imageURL: LoyaltySubPageModel.commonImages[1],
            pointsText: "53,000 积分 / 住宿",
            tracking: nil
        )
    )
    .padding(.horizontal, .space.xLarge)
}

#Preview("Horizontal Card Skeleton", traits: .discover) {
    HorizontalCardSkeletonView()
        .padding(.horizontal, .space.xLarge)
}
