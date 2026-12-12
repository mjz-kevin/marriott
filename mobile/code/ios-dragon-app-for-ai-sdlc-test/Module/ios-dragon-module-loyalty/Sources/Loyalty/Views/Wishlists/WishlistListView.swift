//
//  WishlistListView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/7/25.
//

import SwiftUI
import CommonUI



struct WishlistListView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(WishlistEnvironment.self) var wishlistEnvironment
    @Environment(\.dismiss) var dismiss
    
    @State private var showRenameWishlistSheet: Bool = false
    @State private var showDeleteAlert: Bool = false
    @State private var selectedWishlist: Wishlist? = nil
    
    var wishlists: [Wishlist] = []
    
    var body: some View {
        VStack {
            ForEach(wishlists, id: \.name) { wishlist in
                NavigationLink(value: WishlistNavigation.wishlistDetail(wishlist)) {
                    WishlistListItem(wishlist: wishlist)
                        .tint(.primary)
                        .menu([
                            .viewDetails({
                                loyaltyEnvironment.navigateToWishlistDetailScreen(wishlist: wishlist)
                            }),
                            .rename({
                                selectedWishlist = wishlist
                                showRenameWishlistSheet.toggle()
                            }),
                            .delete({
                                selectedWishlist = wishlist
                                showDeleteAlert.toggle()
                            })
                        ])
                }
                .accessibilityIdentifier("wishlistItem")
            }
        }
        .sheet(isPresented: $showRenameWishlistSheet) {
            NavigationStack {
                WishlistModifiyView(wishlist: selectedWishlist)
            }
        }
        .alert(String(localized: WishlistScreen.WishlistLocalizable.alertDeleteWishlist(name: (selectedWishlist?.name ?? "").localizedStringResource)), isPresented: $showDeleteAlert) {
            Button(String(localized: WishlistScreen.WishlistLocalizable.alertCancel), role: .cancel) {
                
            }
            .accessibilityIdentifier("alertCancelButton")
            Button(String(localized: WishlistScreen.WishlistLocalizable.alertDelete), role: .destructive) {
                Task {
                    do {
                        try await self.wishlistEnvironment.removeWishlist(selectedWishlist)
                    } catch {
                        print("An error occurred while deleting this action.")
                    }
                }
            }
            .accessibilityIdentifier("alertDeleteButton")
        } message: {
            Text(WishlistScreen.WishlistLocalizable.alertMessage)
        }
    }
}

struct WishlistListItem: View {
    @Environment(\.colorTheme) var colorTheme
    
    var wishlist: Wishlist
    
    var body: some View {
        VStack(alignment: .leading, spacing: DesignToken.SpaceRole.cardMarginDefault) {
            StandardCard(cardType: .type1) {
                imageView
            }
            .frame(height: 192)

            
            VStack(alignment: .leading, space: .spaceSmall) {
                Text(wishlist.name ?? "Untitled Wishlist")
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("wishlistName")
                Text(.Wishlists.wishlistSavedPropertiesCount(wishlist.properties.count))
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                    .accessibilityIdentifier("savedWishlistCount")
            }
        }
    }
    
    @ViewBuilder
    var imageView: some View {
        ZStack {
            let imageUrls = self.contentImageUrls
            colorTheme.backgroundColor.cardBackground.colorValue
            
            if imageUrls.count > 0 {
                GeometryReader { proxy in
                    HStack(spacing: 2) {
                        propertyImage(for: imageUrls[0])
                            .frame(width: proxy.size.width * (imageUrls.count > 1 ? 0.62 : 1.0))
                            .clipped()
                            .accessibilityIdentifier("propertyImage")

                        if imageUrls.count > 1 {
                            VStack(spacing: 2){
                                propertyImage(for: imageUrls[1])

                                if imageUrls.count > 2 {
                                    propertyImage(for: imageUrls[2])
                                        .frame(height: proxy.size.height * 0.4)
                                        .clipped()
                                }
                            }
                            .frame(width: proxy.size.width * 0.38)
                            .clipped()
                        }
                    }
                }
            } else {
                Image(icon: .system(type: .heart_filled))
                    .resizable()
                    .renderingMode(.template)
                    .frame(width: 48, height: 48)
                    .foregroundStyle(colorTheme.backgroundColor.actionTertiary.colorValue)
                    .accessibilityIdentifier("wishlistPlaceholderImage")
            }
        }
    }
    
    @ViewBuilder
    func propertyImage(for contentUri: String) -> some View {
        AsyncImageView(marriottURL: contentUri, fit: .thumbnail)
    }
    
    var contentImageUrls: [String] {
        wishlist.properties.compactMap { $0.primaryImageUrl }
    }
}

#Preview(traits: .english) {
    @Previewable @Environment(\.colorTheme) var colorTheme
    NavigationStack {
        VStack(space: .spaceLarge) {
            WishlistListItem(wishlist: .sample)
            WishlistListItem(wishlist: .emptyPropertySample)
        }
        .appMargin()
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .ignoresSafeArea(.all)
    }
}

#Preview {
    NavigationStack {
        WishlistListView()
    }
}
