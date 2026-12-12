//
//  MyWishlistSummaryView.swift
//  Loyalty
//
//  Created by mhou516 on 5/7/26.
//

import SwiftUI
import Common
import CommonData
import CommonUI

struct MyWishlistSummaryView: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.analytics) var analytics
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(WishlistEnvironment.self) var wishlistEnvironment

    private var summaryItems: [WishlistSummaryItem] {
        Self.latestWishlistItems(from: wishlistEnvironment.currentWishlists)
    }

    var body: some View {
        StandardCard(cardType: .type3) {
            VStack(alignment: .leading, space: .demiXLarge) {
                header

                if summaryItems.isEmpty {
                    emptyState
                } else {
                    wishlistCarousel
                }
            }
            .safeAreaPadding(.vertical, SpaceToken.demiXLarge.size)
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .task {
            await refreshWishlistSummary()
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("myWishlistSummarySection")
    }

    private var header: some View {
        HStack(alignment: .center) {
            HStack(space: .spaceMedium) {
                Image.icon(.system(type: .heart_outline))
                    .frame(width: 20, height: 20)
                    .accessibilityIdentifier("myWishlistSummaryIcon")

                Text(LocalizedStringResource.Loyalty.accountMyWishlistTitle)
                    .textStyle(.subtitleLarge)
                    .accessibilityIdentifier("myWishlistSummaryTitle")
            }

            Spacer()

            TertiaryButtonNavigation(
                LocalizedStringResource.Loyalty.accountMyWishlistViewAll,
                type: .rightIcon(icon: .system(type: .arrow_forward)),
                verticalPadding: 0,
                value: QuickAction.wishlist
            )
            .trackInteractionAnalytics(for: .onTap) {
                LoyaltyAnalytics.AccountLanding.wishlistViewWishlistCTA
            }
            .accessibilityIdentifier("myWishlistSummaryViewAllButton")
        }
        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
        .appMargin()
    }

    private var emptyState: some View {
        StandardCard(cardType: .type8) {
            VStack(alignment: .center, space: .spaceLarge) {
                Text(LocalizedStringResource.Loyalty.accountMyWishlistEmptyText)
                    .textStyle(.bodySmall)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityIdentifier("myWishlistSummaryEmptyText")

                PrimaryButton(LocalizedStringResource.Loyalty.accountMyWishlistStartBrowsing, type: .small) {
                    analytics.track(event: LoyaltyAnalytics.AccountLanding.wishlistStartBrowseCTA)
                    loyaltyEnvironment.delegate?.switchToShopSuggestionScreen()
                }
                .accessibilityIdentifier("myWishlistSummaryStartBrowsingButton")
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, with: .spaceLarge)
            .padding(.horizontal, with: .spaceDemiLarge)
        }
        .appMargin()
        .accessibilityIdentifier("myWishlistSummaryEmptyState")
    }

    private var wishlistCarousel: some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(summaryItems) { item in
                WishlistSummaryCard(item: item)
                    .onTapGesture {
                        analytics.track(event: LoyaltyAnalytics.AccountLanding.wishlistHotelCardCTA)
                        loyaltyEnvironment.navigateToHotelDetail(with: item.property.id)
                    }
                    .accessibilityIdentifier("myWishlistSummaryHotelCard")
            }
        }
        .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
        .scrollClipDisabled()
        .accessibilityIdentifier("myWishlistSummaryCarousel")
    }

    @MainActor
    private func refreshWishlistSummary() async {
        try? await wishlistEnvironment.handleWishlistFetch()
    }

    static func latestWishlistItems(from wishlists: [Wishlist]) -> [WishlistSummaryItem] {
        var seenPropertyIds = Set<String>()
        var items: [WishlistSummaryItem] = []

        // The API does not expose a property-level saved timestamp; use the
        // returned folder/property order, where newly saved hotels are last.
        for wishlist in wishlists.reversed() {
            for property in wishlist.properties.reversed() where !seenPropertyIds.contains(property.id) {
                seenPropertyIds.insert(property.id)
                items.append(WishlistSummaryItem(property: property, folderName: wishlist.name ?? ""))

                if items.count == 5 {
                    return items
                }
            }
        }

        return items
    }

}

struct WishlistSummaryItem: Identifiable, Hashable {
    var property: PropertyData
    var folderName: String

    var id: String {
        property.id
    }
}

private struct WishlistSummaryCard: View {
    @Environment(\.colorTheme) var colorTheme

    var item: WishlistSummaryItem

    private let cardWidth: CGFloat = 147
    private let imageHeight: CGFloat = 120
    private let textHeight: CGFloat = 88
    private let logoWidth: CGFloat = 48
    private let logoHeight: CGFloat = 32

    private var folderDisplayName: String {
        item.folderName.nilIfBlank() ?? LocalizedStringResource.Loyalty.accountMyWishlistUntitledFolder.localizedString
    }

    var body: some View {
        StandardCard(cardType: .type1) {
            VStack(alignment: .leading, spacing: 0) {
                image
                    .frame(width: cardWidth, height: imageHeight)
                    .clipped()
                    .overlay(alignment: .bottomLeading) {
                        if !item.property.brandCode.isEmpty {
                            BrandLogoImage(
                                brandCode: item.property.brandCode,
                                layout: .threeByTwo,
                                alignment: .bottomLeading,
                                renderingMode: .template(AnyShapeStyle(.white))
                            )
                            .frame(width: logoWidth, height: logoHeight, alignment: .bottomLeading)
                            .padding(.spaceRole.cardMarginDefault)
                            .accessibilityIdentifier("myWishlistSummaryBrandLogo")
                        }
                    }

                VStack(alignment: .leading, space: .spaceSmall) {
                    Text(folderDisplayName)
                        .textStyle(.overline)
                        .textCase(.uppercase)
                        .lineLimit(1)
                        .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                        .accessibilityIdentifier("myWishlistSummaryFolderName")

                    Text(item.property.name)
                        .textStyle(.subtitleSmall)
                        .lineLimit(2, reservesSpace: true)
                        .fixedSize(horizontal: false, vertical: true)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .accessibilityIdentifier("myWishlistSummaryHotelName")
                }
                .padding(with: .spaceDemiLarge)
                .frame(width: cardWidth, height: textHeight, alignment: .topLeading)
                .background(colorTheme.backgroundColor.cardBackground.colorValue)
            }
            .frame(width: cardWidth, height: imageHeight + textHeight)
        }
        .accessibilityElement(children: .contain)
    }

    @ViewBuilder
    private var image: some View {
        if let imageUrl = item.property.primaryImageUrl {
            AsyncImageView(marriottURL: imageUrl, fit: .thumbnail)
                .accessibilityIdentifier("myWishlistSummaryHotelImage")
        } else {
            ZStack {
                colorTheme.backgroundColor.actionTertiary.colorValue
                Image.icon(.system(type: .heart_filled), size: .large, color: .defaultInverse)
                    .accessibilityIdentifier("myWishlistSummaryHotelImagePlaceholder")
            }
        }
    }
}

#Preview("My Wishlist - Empty", traits: .chinese, .loyalty, .wishlist) {
    MyWishlistSummaryView()
}

#Preview("My Wishlist - Hotels", traits: .chinese, .loyalty, .wishlist) {
    @Previewable @Environment(WishlistEnvironment.self) var wishlistEnvironment

    ScrollView {
        MyWishlistSummaryView()
    }
    .task {
        try? await wishlistEnvironment.handleWishlistFetch()
    }
}
