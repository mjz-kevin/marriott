//
//  ReservationDetailsScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 5/14/25.
//

import SwiftUI
import CommonUI
import Common

struct ReservationDetailsScreen: View {

    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.analytics) private var analytics

    var body: some View {
        ScrollView(showsIndicators: false) {
            ForEach(trip.reservationDetailsLayout.sections) { section in
                switch section {
                case .room:
                    DetailsInformationView()
//                        .sectionStyle(.boxShadow)
                case .payment:
                    PaymentInformationView()
//                        .sectionStyle(.boxShadow)
                case .modify:
                    CancelModifyInformationView()
//                        .sectionStyle(.boxShadow)
                case .additional:
                    AdditionalSection()
                }
            }
        }
//        .safeAreaPadding(.horizontal, .spaceRole.appMargin)
        .buttonStyle(.scale)
        .scaffold(largeTitle: Localizable.reservationDetailTitle.toString())
        .loadTask(id: trip.id) {
            try await dataStore.send(
                action: .updateTrip(
                    trip,
                    segments: .reservationDetailsScreen
                ),
                requestId: "ReservationDetailsScreen - fetch - \(trip.confirmationNumber)"
            )
        }
        .onAppear {
            analytics.track(event: TripsAnalytics.TripReservationDetailPage.screenViewed)
        }
    }
}

extension ReservationDetailsScreen {
    struct Localizable {

        static var points: LocalizedStringResource {
            return .init(
                "Points",
                defaultValue: "Points",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Points"
            )
        }

        static var reservationDetailTitle: LocalizedStringResource {
            return .init(
                "reservation_detail_title",
                defaultValue: "Reservation Details",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Title"
            )
        }
        
        static func confirmationNumber(_ number: String) -> LocalizedStringResource {
            return .init(
                "reservation_detail_confirmation_number",
                defaultValue: "Confirmation No. \(number)",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail Confirmation number"
            )
        }
        
        static var tripDurationNightsLabel: LocalizedStringResource {
            return .init(
                "reservation_detail_duration_nights_label",
                defaultValue: "Nights",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail duration nights label"
            )
        }
        
        static var roomDetailsButtonLabel: LocalizedStringResource {
            return .init(
                "reservation_detail_room_details_button",
                defaultValue: "Room Details",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail room details button label"
            )
        }
        
        static var nightlyAwardsUpgrade: LocalizedStringResource {
            return .init(
                "reservation_detail_nightly_awards_upgrade",
                defaultValue: "Request Nightly Upgrade Award(s)",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail request nightly awards upgrade"
            )
        }
        
        static var upgradeYourRoom: LocalizedStringResource {
            return .init(
                "reservation_detail_upgrade_room",
                defaultValue: "Upgrade Your Room",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Trip Detail update your room"
            )
        }

        static var customizeStayLabel: LocalizedStringResource {
            return .init(
                "reservation_detail_customize_stay_label",
                defaultValue: "Customize Your Stay",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Reservation Details customize your stay label"
            )
        }

        static var paymentInformationTitle: LocalizedStringResource {
            return .init(
                "payment_info_title",
                defaultValue: "Payment Information",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Payment Information Title"
            )
        }
        
        static var totalCostLabel: LocalizedStringResource {
            return .init(
                "payment_info_total_cost_label",
                defaultValue: "Total Cost",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Payment Information Total Cost label"
            )
        }
        
        static var summaryOfChargesLabel: LocalizedStringResource {
            return .init(
                "payment_info_summary_charges_label",
                defaultValue: "Summary of Charges",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Payment Information Summary of Charges label"
            )
        }
        
        static var totalChargeLabel: LocalizedStringResource {
            return .init(
                "totalChargeLabel",
                defaultValue: "Total Stay",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Summary of Charge total charge label"
            )
        }

        static var taxesAndFeesIncluded: LocalizedStringResource {
            return .init(
                "taxes_and_fees_included",
                defaultValue: "Included",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Label shown for taxes and fees when using points redemption"
            )
        }

        static var taxesAndFeesLabel: LocalizedStringResource {
            return .init(
                "taxes_and_fees_label",
                defaultValue: "Taxes & Fees",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Label for taxes and fees row in charge summary"
            )
        }

        static var businessCardLabel: LocalizedStringResource {
            return .init(
                "payment_info_business_card_label",
                defaultValue: "Business Card",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Payment Information Business Card label"
            )
        }
        
        static var cancelModifyTitle: LocalizedStringResource {
            return .init(
                "cancel_modify_title",
                defaultValue: "Cancellation and Modification Policy",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancellation and Modification Policy title"
            )
        }
        
        static var bookAnotherRoomLabel: LocalizedStringResource {
            return .init(
                "cancel_modify_book_another_room_label",
                defaultValue: "Book Another Room",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Book Another Room label"
            )
        }
        
        static var modifyDatesLabel: LocalizedStringResource {
            return .init(
                "cancel_modify_modify_dates_label",
                defaultValue: "Modify Dates",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Modify Dates label"
            )
        }
        
        static var cancelReservationLabel: LocalizedStringResource {
            return .init(
                "cancel_modify_cancel_reservation_label",
                defaultValue: "Cancel Reservation",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel Reservation label"
            )
        }
        
        static var rateDetailsLabel: LocalizedStringResource {
            return .init(
                "additional_info_rate_details_label",
                defaultValue: "Rate Details",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Additional Information Rate Details label"
            )
        }

        static var cancelMultiroomSomeRoomsLabel: LocalizedStringResource {
            return .init(
                "cancel_multiroom_some_rooms_label",
                defaultValue: "Cancel some rooms",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel some rooms label for multiroom reservations"
            )
        }

        static var cancelMultiroomAllRoomsLabel: LocalizedStringResource {
            return .init(
                "cancel_multiroom_all_rooms_label",
                defaultValue: "Cancel all rooms",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel all rooms label for multiroom reservations"
            )
        }

        static var cancelMultiroomWebTitle: LocalizedStringResource {
            return .init(
                "cancel_multiroom_web_title",
                defaultValue: "Cancel your multi-room reservation on Marriott.com",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title for multiroom cancellation web link alert"
            )
        }

        static var cancelMultiroomCancelButton: LocalizedStringResource {
            return .init(
                "cancel_multiroom_cancel_button",
                defaultValue: "Cancel",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel button for multiroom web link alert"
            )
        }

        static var cancelMultiroomContinueButton: LocalizedStringResource {
            return .init(
                "cancel_multiroom_continue_button",
                defaultValue: "Continue",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Continue button for multiroom web link alert"
            )
        }

        static var cancellationFeeAlertTitle: LocalizedStringResource {
            return .init(
                "cancellation_fee_alert_title",
                defaultValue: "Cancellation fee",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title for cancellation fee alert"
            )
        }

        static func cancellationFeeAlertMessage(_ fee: String) -> LocalizedStringResource {
            return .init(
                "cancellation_fee_alert_message",
                defaultValue: "Reservation cancellation will incur a fee of: \(fee)",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Message shown when cancellation will incur a fee"
            )
        }

        static var cancellationFeeDismissButton: LocalizedStringResource {
            return .init(
                "cancellation_fee_dismiss_button",
                defaultValue: "Dismiss",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Dismiss button in cancellation fee alert"
            )
        }

        static var cancellationFeeAcceptButton: LocalizedStringResource {
            return .init(
                "cancellation_fee_accept_button",
                defaultValue: "Accept",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Accept button in cancellation fee alert"
            )
        }

        static var cancelReservationConfirmationMessage: LocalizedStringResource {
            return .init(
                "cancel_reservation_confirmation_message",
                defaultValue: "Are you sure you want to cancel this reservation?",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Confirmation message when canceling reservation"
            )
        }

        static var cancelReservationErrorMessage: LocalizedStringResource {
            return .init(
                "cancel_reservation_error_message",
                defaultValue: "Unable to cancel the reservation.",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error message when unable to cancel reservation"
            )
        }

        static var cancelButton: LocalizedStringResource {
            return .init(
                "cancel_button",
                defaultValue: "Cancel",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel button label"
            )
        }

        static var noButton: LocalizedStringResource {
            return .init(
                "no_button",
                defaultValue: "No",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "No button label"
            )
        }

        static var yesButton: LocalizedStringResource {
            return .init(
                "yes_button",
                defaultValue: "Yes",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Yes button label"
            )
        }

    }
}

#Preview("Reservation Details Screen") {
    ReservationDetailsScreen()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.future)
        .hotelBrand(.sheraton)
}
