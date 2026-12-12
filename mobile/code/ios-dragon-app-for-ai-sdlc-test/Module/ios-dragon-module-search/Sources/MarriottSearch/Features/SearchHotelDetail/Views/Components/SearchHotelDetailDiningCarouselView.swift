//
//  HotelOffersSection.swift
//  MarriottShop
//
//  Created by John Suarez on 9/25/25.
//

import SwiftUI
import CommonUI
import CommonData

extension SearchHotelDetail {
    struct DiningCarouselView: View {
        @Environment(\.navControl) private var navControl
        
        let propertyRestaurants: [Property.Restaurant]
        
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                HStack(alignment: .center, spacing: .space.large) {
                    Text(.HotelDetail.dineAndDrinkTitle)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    
                    TertiaryButton(.HotelDetail.viewAllButton, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                        navControl.navigateToDiningList(restaurants: propertyRestaurants)
                    }
                    .trackInteractionAnalytics(for: .onTap) {
                        // TODO:
//                        ShopAnalytics.HotelDetails.foodAndBeverageViewAllCTA
                    }
                }
                
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(alignment: .top, spacing: .space.large) {
                        ForEach(Array(propertyRestaurants.filter { $0.onProperty }.enumerated()), id: \.element.id) { index, restaurant in
                            Card(restaurant: restaurant, defaultImageIndex: (index % 3))
                                .onTapGesture {
                                    navControl.navigateToDiningDetail(restaurant: restaurant)
                                }
                                .trackInteractionAnalytics(for: .onTap) {
                                    // TODO:
//                                    ShopAnalytics.HotelDetails.foodAndBeverageCardCTA
                                }
                        }
                    }
                }
//                .contentMargins(.horizontal, .spaceRole.appMargin, for: .scrollContent)
                .scrollClipDisabled()
            }
        }
    }
}

extension SearchHotelDetail.DiningCarouselView {
    struct Card: View {
        @Environment(\.navControl) private var navControl
        
//        let property: PropertyData?
        let restaurant: Property.Restaurant
        let defaultImageIndex : Int
        
        init(restaurant: Property.Restaurant, defaultImageIndex: Int) {
            self.restaurant = restaurant
            self.defaultImageIndex = defaultImageIndex
        }

        var body: some View {
            VStack(alignment: .leading, spacing: .zero) {
                restaurantImage
                VStack {
                    HStack(alignment: .top, spacing: .space.medium) {
                        restaurantInformation
                    }
                }
            }
            .frame(width: 311)
            .background(.theme.background.card)
            .cornerRadius(.borderRadius.large)
            .overlay {
                RoundedRectangle(cornerRadius: .borderRadius.large)
                    .inset(by: 0.5)
                    .stroke(.theme.border.default, lineWidth: .borderWidth.hairline)
            }
            .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
        }

        @ViewBuilder
        var restaurantImage: some View {
            if let imageUrl = restaurant.images.first?.url.nilIfEmpty() {
                AsyncImageView(marriottURL: imageUrl, fit: .thumbnail)
                    .frame(width: 311, height: 233)
                    .scaledToFit()
                    .clipped()
            }
            else {
                DiningDefaultImage(index: defaultImageIndex)
                    .frame(width: 311, height: 233)
                    .scaledToFit()
                    .clipped()
            }
        }

        @ViewBuilder
        var restaurantInformation: some View {
            VStack(alignment: .leading, spacing: .space.small) {
                HStack(alignment: .center) {
                    VStack(alignment: .leading, spacing: .space.small) {
                        Text(restaurant.name)
                            .textStyle(.subtitleMedium)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .lineLimit(1)
                        restaurantBadges
                    }
                }
                .padding(.horizontal, .space.large)
                .padding(.top, .space.large)
                .padding(.bottom, .space.demiXLarge)
            }
        }

        @ViewBuilder
        var restaurantBadges: some View {
            HStack {
                let cuisine = restaurant.cuisineDescription
                if let cuisine {
                    Text(cuisine)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }

                let attire = restaurant.attireDescription
                if let attire {
                    if cuisine != nil {
                        Text("•")
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                    Text(attire)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }

                if let distance = restaurant.distance {
                    if cuisine != nil || attire != nil {
                        Text("•")
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                    }

                    let distanceKm = Measurement(
                        value: distance,
                        unit: UnitLength.meters
                    ).converted(to: .kilometers)

                    Text("\(String(format: "%.1f", distanceKm.value)) 公里")
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
        }
    }
}
