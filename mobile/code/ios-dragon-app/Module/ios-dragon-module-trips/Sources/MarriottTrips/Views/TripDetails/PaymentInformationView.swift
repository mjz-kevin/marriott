//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 3/4/25.
//

import SwiftUI
import CommonUI
import Common

struct PaymentInformationView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) var navControl
    @Environment(\.analytics) private var analytics
    
    @State private var showSummaryOfCharges: Bool = false
    
    var grandTotal: MonetaryAmount? {
        trip.pricing.grandTotal
    }
    
    var cardNumber: String? {
        guard let lastFour = trip.paymentMethod.creditCard.lastFourDigits else { return nil }
        return "**** \(lastFour)"
    }
    
    var body: some View {
        GroupBox(ReservationDetailsScreen.Localizable.paymentInformationTitle) {
            if trip.reservationDetailsLayout.isFliggy {
                Text(.fliggyOrderTips)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
            } else {
                HStack {
                    Text(ReservationDetailsScreen.Localizable.totalCostLabel)
                        .accessibilityIdentifier("totalText")
                    Spacer()

                    VStack {
                        HStack(spacing: 0) {
                            TotalSummaryChargeView()
                        }
                    }
                }
                .textStyle(.subtitleMedium)

                VStack(space: .demiXLarge) {
                    ListStack {
                        Button {
                            analytics.track(event: TripsAnalytics.TripReservationDetailPage.chargeSummary(trip))
                            showSummaryOfCharges = true
                        } label: {
                            ListLink(ReservationDetailsScreen.Localizable.summaryOfChargesLabel, leadingIcon: .system(type: .list_view_alt_)) {}
                                .allowsHitTesting(false)
                                .padding(.vertical, 16)
                                .contentShape(Rectangle())
                        }
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("chargeSummary")
                        if trip.isPointsOnlyRedemption == false {
                            Button {
                                if trip.isModifiable {
                                    analytics.track(event: TripsAnalytics.TripReservationDetailPage.paymentInfo(trip))
                                    navControl.push(TripDestination.cardDetails)
                                }
                            } label: {
                                ListItemSmall(ReservationDetailsScreen.Localizable.businessCardLabel, leadingIcon: .system(type: .key_station), isClickable: trip.isModifiable) {
                                    Text(cardNumber ?? "")
                                        .textStyle(.bodySmall)
                                        .foregroundStyle(.theme.text.alternate)
                                } onTap: {}
                                .allowsHitTesting(false)
                                .padding(.vertical, 16)
                                .contentShape(Rectangle())
                            }
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("payment")
                        }
                    }
                }
            }
        }
//        .sectionPadding(.bottom, 32)
        .groupBoxStyle(.boxShadow)
        .sheetAdaptable(isPresented: $showSummaryOfCharges) {
            ChargeSummary()
        }
    }
}

extension LocalizedStringResource {
    static var fliggyOrderTips: LocalizedStringResource {
        .init(
            "trip_reservation_detail_payment_info_tips",
            defaultValue: "当前订单来自飞猪平台，无法在此进行修改或取消，请至飞猪平台进行操作。订单详情及细则以飞猪平台展示为准。",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "trip_reservation_detail_payment_info_tips"
        )
    }
}

#Preview("Payment Information") {
    PaymentInformationView()
        .groupBoxStyle(.boxShadow)
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.inStay)
}
