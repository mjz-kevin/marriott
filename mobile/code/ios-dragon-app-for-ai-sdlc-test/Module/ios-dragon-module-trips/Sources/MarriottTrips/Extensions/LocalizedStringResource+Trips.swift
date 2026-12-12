//
//  LocalizedStringResource+Trips.swift
//  MarriottTrips
//

import SwiftUI

extension LocalizedStringResource {
    static var modifyReservationAlertTitle: LocalizedStringResource {
        .init(
            "modify_reservation_alert_title",
            defaultValue: "修改您的预订？",
            table: "Trips Shared",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Modify Reservation alert title"
        )
    }

    static var modifyReservationAlertMessage: LocalizedStringResource {
        .init(
            "modify_reservation_alert_message",
            defaultValue: "修改您的预订可能会影响客房价格和空余情况",
            table: "Trips Shared",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Modify Reservation alert message"
        )
    }

    static var modifyReservationAlertCancel: LocalizedStringResource {
        .init(
            "modify_reservation_alert_cancel",
            defaultValue: "返回",
            table: "Trips Shared",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Modify Reservation alert cancel button"
        )
    }

    static var modifyReservationAlertContinue: LocalizedStringResource {
        .init(
            "modify_reservation_alert_continue",
            defaultValue: "继续",
            table: "Trips Shared",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Modify Reservation alert continue button"
        )
    }
}
