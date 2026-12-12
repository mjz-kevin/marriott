//
//  WishlistMapFilterView.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/19.
//

import CommonUI
import SwiftUI

struct WishlistMapFilterView: View {
    @Environment(WishlistMap.self) var wishlistMap
    
    var hotelTypeContainer: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            WishlistAmenityFilterListView(wishlistMap: wishlistMap, selectionType: .buttons)
            HorizontalDivider()
        }
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: .zero) {
            hotelTypeContainer
                .padding(.vertical, .space.medium)
                .appMargin()
            Spacer()
            WishlistAmenityFilterListView(wishlistMap: wishlistMap, selectionType: .list)
        }
        .scaffold(
            largeTitle: WishlistScreen.WishlistLocalizable.wishlistMapFiltersTitleLabel.localizedString,
            leading:
                .dismiss(action: {
                    wishlistMap.clearAll()
                    wishlistMap.showResults()
                }),
            accessory: AnyView(
                TertiaryButton(WishlistScreen.WishlistLocalizable.wishlistMapFilterHotelTypeCTAButtonTitle,
                               action: {
                                   wishlistMap.clearAll()
                               })
            )
        )
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                PrimaryButton(wishlistMap.showResultButtonTitle) {
                    wishlistMap.showResults()
                }
                .appMargin()
                .padding(.vertical, .space.large)
            }
            .padding(.zero)
            .background(.theme.background.content)
        }
    }
}

#Preview(traits: .wishlist, .chinese) {
    NavigationStack {
        WishlistMapFilterView()
            .environment(WishlistMap(wishlist: .sample))
    }
}
