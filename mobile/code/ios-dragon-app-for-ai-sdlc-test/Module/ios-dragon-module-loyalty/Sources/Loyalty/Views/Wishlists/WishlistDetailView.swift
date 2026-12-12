//
//  WishlistDetailView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/12/25.
//

import SwiftUI
import CommonData
import CommonUI

struct WishlistDetailView: View {
    @Environment(WishlistEnvironment.self) var wishlistEnvironment
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.deepLinkGenerator) var deepLinkGenerator
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    @Environment(\.openURL) var openURL
    
    @State var wishlist: Wishlist
    
    @State private var showActionSheet: Bool = false
    @State private var showRenameWishlistSheet: Bool = false
    @State private var showDeleteAlert: Bool = false
    @State private var selectedShareProperty: PropertyData?
    @State private var showShareLinkContent: Bool = false
    
    var wishlistName: String {
        wishlist.name ?? "Untitled Wishlist"
    }
    
    var alertDeleteWishlistTitle: String {
        WishlistScreen.WishlistLocalizable.alertDeleteWishlist(name: wishlistName.localizedStringResource).localizedString
    }
    
    func getWishlistProperty(from id: String) -> PropertyData? {
        let wishlist: Wishlist? = wishlistEnvironment.currentWishlists.first { $0.id == self.wishlist.id }
        return wishlist?.properties.first { $0.id == id }
    }
    
    func wishlistSaveRemoveMenuType(for property: PropertyData,
                                    completeAction: @escaping (() -> Void)) -> ContextMenuActionType {
        wishlist.properties.compactMap { $0.id }.contains(property.id) ?
            .removeFromWishlist(completeAction) : .saveToWishlist(completeAction)
    }
    
    func toggleSaveRemoveProperty(_ property: PropertyData) {
        var properties: [PropertyData] = wishlist.properties
        if wishlistSaveRemoveMenuType(for: property, completeAction: {}).isRemoveFromWishlist {
            properties.removeAll(where: { $0.id == property.id })
        } else {
            properties.append(property)
        }
        wishlist.properties = properties
    }
    
    func isFavorite(property: PropertyData) -> Bool {
        wishlist.isPropertyIn(with: property.id)
    }
    
    var body: some View {
        VStack(alignment: .leading, space: .demiXLarge) {
            Text(.Wishlists.wishlistSavedPropertiesCount(wishlist.properties.count))
                .textStyle(.bodySmall)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                .accessibilityIdentifier("wishlistSavedCount")
     
            if wishlist.properties.isEmpty {
                emptyListView
            } else {
                ForEach(wishlist.properties) { property in
                    propertyView(for: property)
                        .onTapGesture {
                            loyaltyEnvironment.navigateToHotelDetail(with: property.id)
                        }
                        .menu([
                            .bookAStay({
                                if let urlPath: URL = LoyaltyDeepLinkGenerator.generateBookStay(from: property.id) {
                                    openURL(urlPath)
                                }
                            }),
//                            .shareLink({
//                                self.selectedShareProperty = property
//                                self.showShareLinkContent.toggle()
//                            }),
                            wishlistSaveRemoveMenuType(for: property, completeAction: {
                                Task {
                                    do {
                                        try await self.wishlistEnvironment.update(property: property, in: [wishlist]) { _ in
                                            self.toggleSaveRemoveProperty(property)
                                        }
                                    } catch {
                                        print("An error occurred while deleting this action.")
                                    }
                                }
                            })
                        ])
                }
            }
        }
        .frame(maxWidth: .infinity)
        .appMargin()
        .scaffold(largeTitle: wishlistName, actions: [
            .icon(.system(type: .more), action: {
                self.showActionSheet.toggle()
            })
        ])
        .task {
            await wishlistEnvironment.fetchWishListProperties(with: wishlist) {
                self.wishlist = wishlistEnvironment.selectedWishList ?? wishlist
            }
        }
        .safeAreaInset(edge: .bottom, content: {
            if !wishlist.properties.isEmpty {
                PrimaryButton(WishlistScreen.WishlistLocalizable.wishlistDetailsMapViewButtonTitle, type: .small, icon: .hospitality(type: .map)) {
                    loyaltyEnvironment.navigateToWishlistMapScreen(wishlist: wishlist)
                }
                .padding(.bottom, .space.large)
                .safeAreaPadding([.horizontal, .bottom])
                .accessibilityIdentifier("wishlistDetailsMapViewButton")
            }
        })
        .actionSheet(isPresented: $showActionSheet) {
            ActionSheet(title: Text(WishlistScreen.WishlistLocalizable.actionSheetTitle),
                        buttons: [
                            .cancel(),
                            .default(
                                Text(WishlistScreen.WishlistLocalizable.actionSheetRename),
                                action: {
                                    self.showRenameWishlistSheet.toggle()
                                }
                            ),
                            .destructive(
                                Text(WishlistScreen.WishlistLocalizable.actionSheetDelete),
                                action: {
                                    self.showDeleteAlert.toggle()
                                }
                            ),
                            
                        ]
            )
        }        
        .sheet(isPresented: $showRenameWishlistSheet) {
            NavigationStack {
                WishlistModifiyView(wishlist: wishlist) {
                    let wishlist: Wishlist = wishlist
                    self.wishlist = wishlistEnvironment.currentWishlists.first(where: { $0.id == wishlist.id }) ?? wishlist
                    self.wishlist.properties = wishlist.properties
                }
            }
        }
        .alert(alertDeleteWishlistTitle, isPresented: $showDeleteAlert) {
            Button(String(localized: WishlistScreen.WishlistLocalizable.alertCancel), role: .cancel) {}
            .accessibilityIdentifier("alertCancelButton")
            
            Button(String(localized: WishlistScreen.WishlistLocalizable.alertDelete), role: .destructive) {
                Task {
                    do {
                        try await self.wishlistEnvironment.removeWishlist(wishlist)
                        dismiss()
                    } catch {
                        print("An error occurred while deleting this action.")
                    }
                }
            }
            .accessibilityIdentifier("alertDeleteButton")
        } message: {
            Text(WishlistScreen.WishlistLocalizable.alertMessage)
                .accessibilityIdentifier("alertMessage")
        }
        .shareSheet(isPresented: $showShareLinkContent, text: selectedShareProperty?.shareLinkContent(with: deepLinkGenerator) ?? "", previewTitle: selectedShareProperty?.name ?? "", previewImageURL: selectedShareProperty?.allImages().first?.classicImageUrl.toUrl())
    }

    @ViewBuilder
    func propertyView(for prop: PropertyData) -> some View {
        StandardCard(cardType: .type1) {
            VStack(alignment: .leading, spacing: 0) {
                LegacyCarousel(images(for: prop), id: \.self, content: { imageUri in
                    AsyncImageView(marriottURL: imageUri, fit: .thumbnail)
                })
                .accessibilityIdentifier("propertyCarouselView")
                .frame(maxWidth: .infinity)
                .frame(height: 200)
                .overlay(alignment: .topTrailing) {
                    SquareButton(icon: .system(type:  isFavorite(property: prop) ? .heart_filled: .heart_outline), isSizeSmall: true, inverse: false) {
                        Task {
                            do {
                                try await self.wishlistEnvironment.update(property: prop, in: [wishlist]) { _ in
                                    self.toggleSaveRemoveProperty(prop)
                                }
                            } catch {
                                print("An error occurred while deleting this action.")
                            }
                        }
                    }
                    .padding(.space.medium)
                    .accessibilityIdentifier("wishlistPropertyFavoriteButton")
                }
                .overlay(alignment: .bottomLeading) {
                    BrandLogoImage(
                        brandCode: prop.brandCode,
                        propertyCode: prop.id,
                        layout: .threeByTwo,
                        alignment: .bottomLeading,
                        renderingMode: .template(AnyShapeStyle(.white))
                    )
                    .frame(width: 104)
                    .padding(.space.large)
                }

                VStack(alignment: .leading, space: .spaceMedium) {
                    Text(prop.name)
                        .textStyle(.subtitleMedium)
                        .accessibilityIdentifier("propertyName")
                    HStack(space: .spaceMedium) {
                        if let property = getWishlistProperty(from: prop.id),
                           let starRating = property.starRating, starRating != 0.0 {
                            PropIconText("\(property.displayedStarRatingReview ?? "")", icon: .system(type: .star_filled))
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("propertyRating")
                            Divider()
                        }
                        
                        ForEach(prop.topAmenities) { amenity in
                            if let icon: Icon = PropertyAmenity(rawValue: amenity.titleRawValue)?.icon {
                                PropIconText(amenity.title.localizedStringResource, icon: icon)
                                    .accessibilityElement(children: .contain)
                                    .accessibilityIdentifier(amenity.titleRawValue)
                            }
                        }
                    }
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                }
                .padding(with: .spaceLarge)
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("favoritePropertyCard")
    }
    
    // spa, golf, fitness, attractions
    
    func images(for prop: PropertyData) -> [String] {
        guard let imageUrls = prop.primaryImageUrls else { return [] }
        return imageUrls
    }
    
    
    var emptyListView: some View {
        VStack(alignment: .center, space: .spaceMedium) {
            Image("beachchairs", bundle: .module)
                .resizable()
                .aspectRatio(contentMode: .fill)
                .accessibilityIdentifier("emptyWishlistImage")
            
            StandardCard(cardType: .type8) {
                VStack {
                    Text(WishlistScreen.WishlistLocalizable.emptyWishlistText)
                        .accessibilityIdentifier("emptyWishlistDetailText")
                    PrimaryButton(WishlistScreen.WishlistLocalizable.startBrowsingButtonLabel, type: .small) {
                        loyaltyEnvironment.delegate?.switchToShopSuggestionScreen()
                    }
                    .accessibilityIdentifier("startBrowsingButton")
                }
                .padding(with: .spaceLarge)
                .frame(maxWidth: .infinity)
            }
        }
    }
}

struct PropIconText: View {
    var text: LocalizedStringResource
    var icon: Icon
    
    init(_ text: LocalizedStringResource, icon: Icon) {
        self.text = text
        self.icon = icon
    }

    var body: some View {
        HStack(space: .spaceSmall) {
            Image(icon: icon)
                .resizable()
                .renderingMode(.template)
                .frame(width: 12, height: 12)
                .accessibilityIdentifier("propIcon")
            Text(text)
                .textStyle(.labelExtraSmall)
                .accessibilityIdentifier("propText")
        }
    }
}

#Preview("Wishlist Detail", traits: .english, .wishlist) {
    @Previewable @Environment(WishlistEnvironment.self) var environment
    
    NavigationStack {
        if let wishlist = environment.currentWishlists.last {
            WishlistDetailView(wishlist: wishlist)
        } else {
            ProgressView()
        }
    }
    .task {
        try? await environment.handleWishlistFetch()
    }
}

#Preview("WishList Sample", traits: .english, .wishlist) {
    NavigationStack {
        WishlistDetailView(wishlist: .sample)
    }
}
