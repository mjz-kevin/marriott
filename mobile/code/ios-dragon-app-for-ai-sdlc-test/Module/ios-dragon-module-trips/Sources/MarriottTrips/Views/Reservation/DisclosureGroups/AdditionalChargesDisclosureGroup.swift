//
//  AdditionalChargesDisclosureGroup.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import SwiftUI
import CommonUI
import Common

struct AdditionalChargesDisclosureGroup: View {
    @Environment(Trip.self) var trip
    @Environment(\.analytics) private var analytics
    @State private var isExpanded: Bool = false

    var transportationCharges: [String] {
        let layout = trip.reservationDetailsLayout
        let hacCodes = layout.transportationCodesToDisplay.map { $0.rawValue }

        // Filter transportation items by HAC codes and extract names
        return trip.property.transportation
            .filter { item in
                guard let attribute = item.attribute else { return false }
                return hacCodes.contains(attribute)
            }
            .compactMap { $0.name }
            .filter { !$0.isEmpty }
    }
    
    var transportationChargesLabel: String? {
        guard !transportationCharges.isEmpty else { return nil }
        return transportationCharges.joined(separator: "\n")
    }

    var petPolicyText: LocalizedStringResource? {
        let policy = trip.property.petPolicy
        guard policy.isAllowed else { return nil }

        let numberAllowed = policy.numberAllowed ?? 1

        if let fee = policy.nonRefundableFee, fee > 0,
           let currency = trip.property.currency {
            let amount = Decimal(fee)
            let formatted = amount.formatted(.currency(code: currency))
            let feeRate = [formatted, trip.property.petPolicy.nonRefundableFeeType]
                .compactMap { $0 }
                .joined(separator: " ")
                .lowercased()
            return ReservationDetailsScreen.Localizable.maxNumberOfPetsWithFeeLabel(numberAllowed, fee: feeRate)
        } else {
            return ReservationDetailsScreen.Localizable.maxNumberOfPetsLabel(numberAllowed)
        }
    }

    var body: some View {
        DisclosureGroup(ReservationDetailsScreen.Localizable.additionalChargesDisclosureGroupTitle, isExpanded: $isExpanded) {
            if let transportationChargesLabel {
                Text(transportationChargesLabel)
            }

            if let petPolicyText {
                Text(petPolicyText)
            }

            Text(ReservationDetailsScreen.Localizable.additionalFeesNotice)
        }
        .lineSpacing(3)
        .textStyle(.bodySmall)
        .disclosureGroupStyle(.policy)
        .onChange(of: isExpanded) { _, newValue in
            if newValue {
                analytics.track(event: TripsAnalytics.TripReservationDetailPage.additionalChargesExpand(trip))
            }
        }
    }
}

extension ReservationDetailsScreen.Localizable {

    static var additionalChargesDisclosureGroupTitle: LocalizedStringResource {
        return .init(
            "reservation_details_additional_charges_disclosure_group_title",
            defaultValue: "Additional Charges",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Additional charges disclosure group title"
        )
    }

    static var additionalFeesNotice: LocalizedStringResource {
        return .init(
            "reservation_details_additional_fees_notice",
            defaultValue: "Changes in taxes or fees implemented after booking will affect the total room price.",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Notice about tax and fee changes affecting total price"
        )
    }
    
    static func maxNumberOfPetsLabel(_ count: Int) -> LocalizedStringResource {
        return .init(
            "reservation_details_max_pets",
            defaultValue: "Maximum ^[\(count) pet](inflect: true) per room.",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Maximum number of pets allowed per room"
        )
    }

    static func maxNumberOfPetsWithFeeLabel(_ count: Int, fee: String) -> LocalizedStringResource {
        return .init(
            "reservation_details_max_pets_with_fee",
            defaultValue: "Maximum ^[\(count) pet](inflect: true) per room for an additional \(fee).",
            table: "Reservation Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Maximum number of pets allowed per room with fee"
        )
    }
    
}

#Preview {
    AdditionalChargesDisclosureGroup()
        .previewLocale(Locale.current.identifier, showControl: true)
        .trip(TripBuilder.checkInEligible)
        .padding(.horizontal)
}
