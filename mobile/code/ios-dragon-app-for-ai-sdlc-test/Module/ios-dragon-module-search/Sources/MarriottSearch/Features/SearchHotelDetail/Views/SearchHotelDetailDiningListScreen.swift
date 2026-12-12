//
//  DiningListView.swift
//  MarriottShop
//
//  Created by John Suarez on 8/12/25.
//

import CommonData
import CommonUI
import Common
import Foundation
import SwiftUI

extension SearchHotelDetail {
    struct DiningListScreen: View {
        @Environment(\.dismiss) private var dismiss
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.navControl) private var navControl
        @Environment(\.analytics) private var analytics
        
        let onSiteRestaurants: [Property.Restaurant]
        let nearbyRestaurants: [Property.Restaurant]
        
        init(restaurants: [Property.Restaurant]) {
            onSiteRestaurants = restaurants.filter { $0.onProperty }.sorted { $0.name < $1.name}
            nearbyRestaurants = restaurants.filter { !$0.onProperty }.sorted { $0.name < $1.name}
        }
        
        var body: some View {
            LazyVStack(alignment: .leading, spacing: .space.large) {
                if (!onSiteRestaurants.isEmpty) {
                    Text(.HotelDetail.atThisHotel)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                    ForEach(onSiteRestaurants) { restaurant in
                        Button(action: {
                            navControl.navigateToDiningDetail(restaurant: restaurant)
                        }) {
                            DiningListCard(restaurant: restaurant)
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .padding(.bottom, .space.medium)
                        }
                        .buttonStyle(.plain)
                    }
                }
                if (!nearbyRestaurants.isEmpty) {
                    Text(.HotelDetail.nearby)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                    ForEach(nearbyRestaurants) { restaurant in
                        DiningListCard(restaurant: restaurant)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                }
                if (onSiteRestaurants.isEmpty && nearbyRestaurants.isEmpty) {
                    Text("No Restaurants Found")
                }
            }
            .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
            .scaffold(largeTitle: String(localized: .HotelDetail.dineAndDrink))
            .background(.theme.background.content)
        }
    }
}
