//
//  DiningListCard.swift
//  MarriottShop
//
//  Created by John Suarez on 8/11/25.
//

import CommonData
import CommonUI
import SwiftUI

extension SearchHotelDetail {
    struct DiningListCard: View {
        @Environment(\.openURL) var openURL

        var restaurant: Property.Restaurant
        var imageUri: String { restaurant.images.first?.url ?? "" }

        var body: some View {
            VStack(alignment: .leading, spacing: .zero) {
                if !imageUri.isEmpty {
                    restaurantImage
                }
                VStack {
                    HStack(alignment: .top, spacing: .space.medium) {
                        restaurantInformation
                    }
                }
            }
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
            AsyncImageView(marriottURL: imageUri, fit: .thumbnail)
                .frame(maxWidth: .infinity, maxHeight: 383)
                .scaledToFit()
                .clipped()
        }

        @ViewBuilder
        var restaurantInformation: some View {
            VStack(alignment: .leading, spacing: .space.small) {
                HStack(alignment: .center) {
                    VStack(alignment: .leading, spacing: .space.small) {
                        Text(restaurant.name)
                            .textStyle(.subtitleMedium)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        restaurantBadges
                    }
                    if (restaurant.onProperty && imageUri.isEmpty) {
                        Image.icon(.hospitality(type: .dining))
                            .padding(.leading, .space.medium)
                    }
                }
                .padding(.horizontal, .space.large)
                .padding(.top, .space.large)
                
                if !restaurant.onProperty {
                    Text(restaurant.desc)
                        .textStyle(.bodySmall)
                        .padding(.horizontal, .space.large)
                        .padding(.top, .space.small)
                    
                    let contactNumbers = restaurant.contactInformation?.numbers ?? []
                    let webUrl = restaurant.url ?? ""
                    
                    if (!contactNumbers.isEmpty || !webUrl.isEmpty) {
                        if var phone = contactNumbers.first?.phoneNumber {
                            HorizontalDivider().padding(.top, .space.large)
                            ListLink(
                                .HotelDetail.callRestaurant,
                                leadingIcon: .system(type: .phone)
                            ) {
                                var cleanPhone = phone.replacingOccurrences(of: " ", with: "")
                                cleanPhone = cleanPhone.replacingOccurrences(of: ";", with: "")
                                cleanPhone = cleanPhone.replacingOccurrences(of: "ext=", with: ";")
                                let phoneUrlString = "tel://\(cleanPhone)"
                                
                                if let phoneUrl = URL(string: phoneUrlString), UIApplication.shared.canOpenURL(phoneUrl){
                                    UIApplication.shared.open(phoneUrl)
                                }
                                else {
                                    print("Unable to open: \(phoneUrlString)")
                                    return
                                }
                            }
                            .padding(.horizontal, .space.large)
                            .padding(.vertical, .space.demiLarge)
                        }

                        if (!webUrl.isEmpty) {
                            HorizontalDivider()
                                .padding(.top, .space.large)
                            ListLink(
                                .HotelDetail.visitWebsite,
                                leadingIcon: .hospitality(type: .globe)
                            ) {
                                if let url = URL(string: webUrl) {
                                    openURL(url)
                                }
                            }
                            .padding(.horizontal, .space.large)
                            .padding(.vertical, .space.demiLarge)
                        }
                        Spacer().frame(height: .space.small)
                        
                        
                    } else {
                        Spacer().frame(height: .space.large)
                    }
                }
                else {
                    Spacer().frame(height: .space.demiLarge)
                }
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
