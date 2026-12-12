//
//  WishlistMapView.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/18.
//

import CommonData
import CommonUI
import MapKit
import SwiftUI

struct WishlistMapView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(WishlistEnvironment.self) var wishlistEnvironment
    @State var propertyViewHeight: CGFloat = 0
    @State var wishlistMap: WishlistMap
    
    init(wishlist: Wishlist) {
        self.wishlistMap = .init(wishlist: wishlist)
    }
    
    func getWishlistProperty(from id: String) -> PropertyData? {
        let wishlist: Wishlist? = wishlistEnvironment.currentWishlists.first { $0.id == self.wishlistMap.wishlist.id }
        return wishlist?.properties.first { $0.id == id }
    }
    
    var filterButton: some View {
        VStack {
            Button {
                wishlistMap.showFilterModal.toggle()
            } label: {
                HStack {
                    Image.icon(.system(type: .filter))
                        .resizable()
                        .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                        .foregroundStyle(.theme.icon.default)
                }
            }
            .padding(.space.demiLarge)
            .background(.theme.background.content)
            .clipShape(Circle())
            .shadow(type: .shadow02)
        }
        .overlay {
            if wishlistMap.itemFilterCount != 0 {
                ZStack(alignment: .topTrailing) {
                    ZStack {
                        Text(String(wishlistMap.itemFilterCount))
                            .textStyle(.buttonSmall)
                            .foregroundStyle(.theme.text.defaultInverse)
                            .padding(2.5)
                            .frame(width: 22, height: 22)
                            .background(
                                Circle()
                                    .fill(.theme.background.contentInverse)
                            )
                            .transition(.scale)
                    }
                    .offset(x: 20, y: -18)
                }
            } else {
                EmptyView()
            }
        }
    }
    
    var map: some View {
        Map(position: $wishlistMap.mapRegion) {
            ForEach(wishlistMap.filteredPlaceList, id: \.id) { item in
                Annotation("", coordinate: item.place.coordinate) {
                    mapPinButton(item: item)
                }
            }
        }
        .mapStyle(.standard)
    }

    private func mapPinButton(item: WishlistPlace) -> some View {
        WishlistMapAnnotation(isSelected:  Binding(get: {
            wishlistMap.selectedMapItemId == item.id && wishlistMap.showPropertyCard
        }, set: { selected in
            wishlistMap.toggleSelectAnnotation(isSelected: selected, place: item)
        }))
    }
    
    func isFavorite(property: PropertyData) -> Bool {
        wishlistMap.wishlist.isPropertyIn(with: property.id)
    }
    
    @ViewBuilder
    func propertyView(for prop: PropertyData) -> some View {
        StandardCard(cardType: .type1) {
            VStack(alignment: .leading, spacing: 0) {
                LegacyCarousel((prop.primaryImageUrls ?? []), id: \.self, content: { imageUri in
                    AsyncImageView(marriottURL: imageUri, fit: .thumbnail)
                })
                .frame(maxWidth: .infinity)
                .frame(height: 136)
                .overlay(alignment: .topTrailing) {
                    SquareButton(icon: .system(type:  isFavorite(property: prop) ? .heart_filled: .heart_outline), isSizeSmall: true, inverse: false) {
                        wishlistMap.toggleRemoveProperty(prop)
                    }
                    .padding(.space.medium)
                    .accessibilityIdentifier("wishlistPropertyFavoriteButton")
                }
                .accessibilityIdentifier("propertyCarouselView")
                
                VStack(alignment: .leading, space: .spaceMedium) {
                    Text(prop.name)
                        .textStyle(.subtitleMedium)
                        .accessibilityIdentifier("propertyName")
                    if let propertyData: PropertyData = getWishlistProperty(from: prop.id),
                       let starRating = propertyData.starRating, starRating != 0.0 {
                        HStack(space: .spaceMedium) {
                            PropIconText("\(propertyData.displayedStarRatingReview ?? "")", icon: .system(type: .star_filled))
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("propertyRating")
                        }
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                    }
                }
                .padding(with: .spaceLarge)
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("favoritePropertyCard")
    }
    
    var body: some View {
        VStack {
            GeometryReader { geometry in
                map
                    .frame(width: geometry.size.width, height: geometry.size.height + geometry.safeAreaInsets.top + propertyViewHeight)
                    .scaffold(title: wishlistMap.wishlist.name ?? "")
                    .overlay(alignment: .topTrailing) {
                        filterButton
                            .padding(.top, geometry.safeAreaInsets.top + .space.demiXLarge)
                            .padding(.trailing, .space.demiXLarge)
                    }
            }
        }
        .safeAreaInset(edge: .bottom, content: {
            ZStack(alignment: .bottom) {
                PrimaryButton(WishlistScreen.WishlistLocalizable.wishlistMapListViewButtonTitle, type: .small, icon: .system(type: .list_view)) {
                    loyaltyEnvironment.navigationControl.pop()
                }
                .padding(.bottom, .space.large)
                .safeAreaPadding([.horizontal, .bottom ])
                
                if let property = wishlistMap.selectedWishlistProperty {
                    propertyView(for: property)
                        .appMargin()
                        .calcViewHeight($propertyViewHeight)
                        .padding(.bottom, .space.large)
                }
            }
        })
        .hideBonvoyTabBar()
        .background(.theme.background.content)
        .sheet(isPresented: $wishlistMap.showFilterModal) {
            NavigationStack {
                WishlistMapFilterView()
                    .environment(wishlistMap)
            }
            .presentationDetents([.large])
            .presentationDragIndicator(.visible)
            .presentationCornerRadius(.borderRadius.large)
        }
        
    }
}

#Preview(traits: .chinese, .loyalty, .wishlist) {
    NavigationStack {
        WishlistMapView(wishlist: .sample)
    }
}
