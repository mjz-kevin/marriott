//
//  ReservationDetailsAdditionalSection.swift
//  MarriottTrips
//
//  Created by Alan Downs on 3/4/25.
//

import SwiftUI
import CommonUI


extension ReservationDetailsScreen {
    
    struct AdditionalSection: View {
        @Environment(DataStore.self) private var dataStore: DataStore
        @Environment(Trip.self) private var trip: Trip
        
        var body: some View {
//            GroupBox {
                VStack(spacing: .space.xLarge) {
                    ForEach(trip.reservationDetailsLayout.additionalSectionItems) { item in
                        switch item {
                        case .additionalRateDetails:
                            RateDetailsDisclosureGroup()
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("rateDescription")
                        case .hotelMessages:
                            HotelMessagesDisclosureGroup()
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("hotelMessages")
                        case .preferencesAndAccessibility:
                            PreferencesAccessibilityDisclosureGroup()
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("preferencesAccessibility")
                        case .additionalCharges:
                            AdditionalChargesDisclosureGroup()
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("additionalCharges")
                        }
                    }
                }
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.vertical, .space.demiXLarge)
            }
//        }
    }
    
}

#Preview("Additional Information") {
    ReservationDetailsScreen.AdditionalSection()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.inStay)
        .hotelBrand(.sheraton)
}
