//
//  CancelModifyPolicyDisclosureGroup.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import SwiftUI
import CommonUI
import Common

struct CancelModifyPolicyDisclosureGroup: View {

    @Environment(Trip.self) var trip
    @Environment(\.analytics) private var analytics
    @State private var isExpanded: Bool = false
    
    var body: some View {
        if let policyText = trip.room.termsAndConditions.policyText {
            DisclosureGroup(ReservationDetailsScreen.Localizable.cancelModifyPolicyDisclosureGroupTitle, isExpanded: $isExpanded) {
                Text(policyText)
                Text(ReservationDetailsScreen.Localizable.modificationPolicyText)
            }
            .lineSpacing(3)
            .textStyle(.bodySmall)
            .disclosureGroupStyle(.policy(lineLimit: 4))
            .onChange(of: isExpanded) { _, newValue in
                if newValue {
                    analytics.track(event: TripsAnalytics.TripReservationDetailPage.cancelModifyPolicyExpand(trip))
                }
            }
        }
    }
    
}

extension ReservationDetailsScreen.Localizable {
    
    static var cancelModifyPolicyDisclosureGroupTitle: LocalizedStringResource {
        return .init(
            "reservation_details_rate_details_disclosure_group_title",
            defaultValue: "Cancellation and Modification Policy",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Cancellation and modification policy disclosure group title"
        )
    }

    static var modificationPolicyText: LocalizedStringResource {
        return .init(
            "reservation_details_modification_policy_text",
            defaultValue: "Any change in the length or dates of a reservation may result in a rate change.",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Text explaining that modifying reservation dates or length may affect the rate"
        )
    }

}

#Preview {
    ScrollView {
        CancelModifyPolicyDisclosureGroup()
            .previewLocale(Locale.current.identifier, showControl: true)
            .trip(TripBuilder.checkInEligible)
    }
}
