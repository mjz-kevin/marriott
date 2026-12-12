//
//  TripDetailsHotelSection.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/21/25.
//

import AEPAnalytics
import Common
import CommonUI
import SwiftUI

struct TripDetailsHotelSection: View {
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    @Environment(\.appConfig) var appConfig
    @Environment(\.viewFetcher) var viewFetcher
    @Environment(DataStore.self) private var dataStore

    var body: some View {
        GroupBox {
            VStack(alignment: .leading, spacing: .space.xLarge) {
                ForEach(trip.detailsLayout.hotelSectionItems, id: \.self) { item in
                    switch item {
                    case .dining:
                        restaurantsScrollView
                    case .activities:
                        activitiesSection
                    case .linkList:
                        hotelInfoList
                    }
                }
            }
        }
        .groupBoxStyle(.boxShadow)
    }

    @ViewBuilder private var restaurantsScrollView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            HStack {
                Text(TripDetailsScreen.Localizable.diningLabel)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("diningLabel")
                Spacer()
                Button {
                    navControl.push(ExternalDestination.diningListView(property: trip.property))
                } label: {
                    HStack(spacing: .space.small) {
                        Text(TripDetailsScreen.Localizable.viewAllLabel)
                            .textStyle(.buttonSmall)
                            .accessibilityIdentifier("viewAllLabel")
                        Image.icon(.system(type: .arrow_forward), size: .small)
                            .accessibilityIdentifier("viewAllChevron")
                    }
                    .foregroundStyle(.theme.text.default)
                }
                .trackInteractionAnalytics(for: .onTap, {
                    TripsAnalytics.TripsDetailPage.DiningViewAll(trip)
                })
                .buttonStyle(.scale)
                .accessibilityIdentifier("viewAllButton")
            }
            
//            viewFetcher.diningCarouselView(for: trip.property)
            
//            ScrollView(.horizontal, showsIndicators: false) {
//                HStack(alignment: .top, spacing: .space.large) {
//                    ForEach(Array(trip.property.restaurants.enumerated()), id: \.element.id) { index, restaurant in
//                        Button {
//                            
//                        } label: {
//                            RestaurantCardView(
//                                restaurant: restaurant,
//                                fallbackImage: Image("Placeholder/restaurant_\((index % 3) + 1)", bundle: .module)
//                            )
//                        }
//                    }
//                }
//            }
            
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(alignment: .top, spacing: .space.large) {
                    ForEach(Array(trip.property.restaurants.enumerated()), id: \.element.id) { index, restaurant in
                        Button {
                            navControl.push(ExternalDestination.restaurantDetailsView(restaurant: restaurant.data, property: trip.property))
                        } label: {
                            RestaurantCardView(
                                restaurant: restaurant,
                                fallbackImage: Image("Placeholder/restaurant_\((index % 3) + 1)", bundle: .module)
                            )
                            
                        }
                        .trackInteractionAnalytics(for: .onTap, {
                            TripsAnalytics.TripsDetailPage.DiningOption(trip)
                        })
                        .accessibilityIdentifier("restaurantButton")
                    }
                }
            }
            .accessibilityIdentifier("diningCarouselView")
        }
    }

    @ViewBuilder private var activitiesSection: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            Text(TripDetailsScreen.Localizable.whileYoureHereLabel)
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("whileYoureHereLabel")

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(alignment: .top, spacing: 19) {
                    ForEach(trip.detailsLayout.availableActivities) { activity in
                        switch activity {
                        case .spa:
                            Button {
//                                Task {
//                                    if let propertyId = trip.property.id,
//                                       let propertyData = try? await dataStore.propertyStore?.propertyInfo(propertyId: propertyId) {
                                        navControl.push(ExternalDestination.spaView(property: trip.property))
//                                    }
//                                }
                            } label: {
                                ActivityCardView(
                                    title: Text(TripDetailsScreen.Localizable.spaLabel),
                                    imageSource: nil,
                                    fallbackImage: Image("Placeholder/spa", bundle: .module)
                                )
                            }
                            .trackInteractionAnalytics(for: .onTap, {
                                TripsAnalytics.TripsDetailPage.wyhTile("Spa", true, trip)
                            })
                            .accessibilityIdentifier("\(activity)ActivityButton")
                        case .golf:
                            Button {
//                                Task {
//                                    if let propertyId = trip.property.id,
//                                       let propertyData = try? await dataStore.propertyStore?.propertyInfo(propertyId: propertyId) {
//                                        navControl.push(ExternalDestination.golfView(property: propertyData))
//                                    }
//                                }
                                navControl.push(ExternalDestination.golfView(property: trip.property))
                            } label: {
                                ActivityCardView(
                                    title: Text(TripDetailsScreen.Localizable.golfLabel),
                                    imageSource: nil,
                                    fallbackImage: Image("Placeholder/golf", bundle: .module)
                                )
                            }
                            .trackInteractionAnalytics(for: .onTap, {
                                TripsAnalytics.TripsDetailPage.wyhTile("Golf", true, trip)
                            })
                            .accessibilityIdentifier("\(activity)ActivityButton")
                        case .fitness:
                            Button {
//                                Task {
//                                    if let propertyId = trip.property.id,
//                                       let propertyData = try? await dataStore.propertyStore?.propertyInfo(propertyId: propertyId) {
//                                        navControl.push(ExternalDestination.fitnessView(property: propertyData))
//                                    }
//                                }
                                navControl.push(ExternalDestination.fitnessView(property: trip.property))
                            } label: {
                                ActivityCardView(
                                    title: Text(TripDetailsScreen.Localizable.fitnessLabel),
                                    imageSource: nil,
                                    fallbackImage: Image("Placeholder/fitness", bundle: .module)
                                )
                            }
                            .trackInteractionAnalytics(for: .onTap, {
                                TripsAnalytics.TripsDetailPage.wyhTile("Fitness", true, trip)
                            })
                            .accessibilityIdentifier("\(activity)ActivityButton")
                        case .attractions:
                            Button {
//                                Task {
//                                    if let propertyId = trip.property.id,
//                                       let propertyData = try? await dataStore.propertyStore?.propertyInfo(propertyId: propertyId) {
//                                        navControl.push(ExternalDestination.attractionsView(property: propertyData))
//                                    }
//                                }
                                navControl.push(ExternalDestination.attractionsView(property: trip.property))
                            } label: {
                                ActivityCardView(
                                    title: Text(TripDetailsScreen.Localizable.attractionsLabel),
                                    imageSource: nil,
                                    fallbackImage: Image("Placeholder/attractions", bundle: .module)
                                )
                            }
                            .trackInteractionAnalytics(for: .onTap, {
                                TripsAnalytics.TripsDetailPage.wyhTile("Attractions", true, trip)
                            })
                            .accessibilityIdentifier("\(activity)ActivityButton")
                        }
                    }
                }
            }
        }
    }

    @ViewBuilder
    private var hotelInfoList: some View {
        ListStack {
            ForEach(trip.detailsLayout.hotelLinkListItems) { item in
                switch item {
                case .hotelDetails:
                    TripsLinkListItem(icon: .hospitality(type: .city), text: TripDetailsScreen.Localizable.hotelDetailsLabel) {
//                        Task {
//                            if let propertyId = trip.property.id,
//                               let propertyData = try? await dataStore.propertyStore?.propertyInfo(propertyId: propertyId) {
//                                navControl.push(ExternalDestination.hotelDetailsView(property: propertyData))
//                            }
//                        }
                        navControl.push(ExternalDestination.hotelDetailsView(property: trip.property))
                    }
                    .trackInteractionAnalytics(for: .onTap, {
                        TripsAnalytics.TripsDetailPage.wyhLink("Hotel Details", trip)
                    })
                    .accessibilityIdentifier("\(item)InfoButton")
                case .parkingAndTransit:
                    TripsLinkListItem(icon: .hospitality(type: .shuttle), text: TripDetailsScreen.Localizable.parkingAndTransitLabel) {
//                        Task {
//                            if let propertyId = trip.property.id,
//                               let propertyData = try? await dataStore.propertyStore?.propertyInfo(propertyId: propertyId) {
//                                navControl.push(ExternalDestination.parkingAndTransitView(property: propertyData))
//                            }
//                        }
                        navControl.push(ExternalDestination.parkingAndTransitView(property: trip.property))
                    }
                    .trackInteractionAnalytics(for: .onTap, {
                        TripsAnalytics.TripsDetailPage.wyhLink("Parking & Transit", trip)
                    })
                    .accessibilityIdentifier("\(item)InfoButton")
                case .planYourStay:
                    TripsLinkListItem(icon: .system(type: .information), text: TripDetailsScreen.Localizable.planYourStayLabel) {
                        let isRitzCarlton = trip.property.brand.code == "RC"
                        let whatToExpectLinkType: AppLinkName = isRitzCarlton ? .ritzWhatToExpectUrl : .whatToExpectUrl

                        if let propertyId = trip.property.id,
                           let link = appConfig.link(for: whatToExpectLinkType),
                           let linkURL = URL(string: "\(link)/\(propertyId)") {
                            navControl.push(TripsDestination.webView(url: linkURL))
                        }
                    }
                    .trackInteractionAnalytics(for: .onTap, {
                        TripsAnalytics.TripsDetailPage.wyhLink("Plan Your Stay", trip)
                    })
                    .accessibilityIdentifier("\(item)InfoButton")
                }
            }
        }
        .listStackStyle(.separatedList)
    }
    
    struct RestaurantCardView: View {
        let restaurant: Property.Restaurant
        let fallbackImage: Image

        var body: some View {
            VStack(alignment: .leading, spacing: .spaceRole.cardMarginDefault) {
                AsyncImageView(
                    source: restaurant.primaryImage,
                    failure: { error in
                        fallbackImage
                            .resizable()
                            .aspectRatio(contentMode: .fill)
                    }
                )
                .frame(width: 147, height: 184)
                .cornerRadius(14)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("restaurantImage")

                Text(restaurant.name)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .lineLimit(2)
                    .frame(width: 147, alignment: .leading)
                    .accessibilityIdentifier("restaurantName")
            }
        }
    }

    struct ActivityCardView: View {
        let title: Text
        let imageSource: MarriottImageSource?
        let fallbackImage: Image

        var body: some View {
            VStack(alignment: .leading, spacing: .spaceRole.cardMarginDefault) {
                AsyncImageView(
                    source: imageSource,
                    failure: { error in
                        fallbackImage
                            .resizable()
                            .aspectRatio(contentMode: .fill)
                    }
                )
                    .frame(width: 91, height: 96)
                    .cornerRadius(14)
                    .accessibilityIdentifier("activityImage")

                title
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .lineLimit(2)
                    .frame(width: 91, alignment: .leading)
                    .accessibilityIdentifier("activityTitle")
            }
        }
    }
}

#Preview {
    ScrollView {
        TripDetailsHotelSection()
            .previewLocale(Locale.current.identifier, showControl: true)
            .environment(DataStore.mockStore())
            .trip(TripBuilder.future)
            .buttonStyle(.scale)
    }
}
