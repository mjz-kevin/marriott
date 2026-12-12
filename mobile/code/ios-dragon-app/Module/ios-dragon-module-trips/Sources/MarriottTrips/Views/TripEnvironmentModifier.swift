//
//  TripEnvironmentModifier.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/21/25.
//

import SwiftUI
import CommonUI

extension View {
    
    func trip(_ trip: Trip) -> some View {
        modifier(TripEnvironmentViewModifier(trip: trip))
    }

    func tripsPreview(
        trip: Trip? = nil,
        locale: String = Locale.current.identifier,
        showLocaleControl: Bool = false
    ) -> some View {
        BonvoyNavigationStack {
            Group {
                if let trip {
                    self.trip(trip)
                } else {
                    self
                }
            }
        }
        .tripsNavigationDestinations()
        .environment(DataStore.mockStore())
        .environment(\.viewFetcher, ViewFetcher.mockFetcher)
        .previewLocale(locale, showControl: showLocaleControl)
    }
}

struct TripEnvironmentViewModifier: ViewModifier {
    
    @State var trip: Trip
    
    var hotelCalendar: Calendar {
        trip.property.data?.localizedCalendar ?? .current
    }
    
    var hotelTimeZone: TimeZone {
        trip.property.data?.timezone ?? .current
    }
    
    func body(content: Content) -> some View {
        content
            .environment(trip)
            .hotelBrand(from: trip.property.brand.id)
            .environment(\.calendar, hotelCalendar)
            .environment(\.timeZone, hotelTimeZone)
            // lastUpdatedAt is the only tracked property on Trip for performance reasons.
            // Using it as the id forces view recreation when trip data updates.
            // .id(trip.lastUpdatedAt)
    }
    
}
