//
//  HotelMessagesDisclosureGroup.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import SwiftUI
import CommonUI
import Common

struct HotelMessagesDisclosureGroup: View {

    @Environment(Trip.self) var trip
    @Environment(\.analytics) private var analytics
    @State private var isExpanded: Bool = false

    var messages: [String] {
        trip.property.messages.compactMap { $0.text }
    }

    var body: some View {
        DisclosureGroup(ReservationDetailsScreen.Localizable.hotelMessagesDisclosureGroupTitle, isExpanded: $isExpanded) {
            ForEach(messages, id: \.self) { message in
                Text(message)
            }
        }
        .lineSpacing(3)
        .textStyle(.bodySmall)
        .disclosureGroupStyle(.policy)
        .onChange(of: isExpanded) { _, newValue in
            if newValue {
                analytics.track(event: TripsAnalytics.TripReservationDetailPage.hotelMessagesExpand(trip))
            }
        }
    }

}

extension ReservationDetailsScreen.Localizable {
    
    static var hotelMessagesDisclosureGroupTitle: LocalizedStringResource {
        return .init(
            "reservation_details_hotel_messages_disclosure_group_title",
            defaultValue: "Hotel Messages",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Hotel messages disclosure group title"
        )
    }
    
}

#Preview {
    HotelMessagesDisclosureGroup()
        .previewLocale(Locale.current.identifier, showControl: true)
        .trip(TripBuilder.checkInEligible)
}




