//
//  ReseverationConfimation+Tracking.swift
//  MarriottBooking
//
//  Created by Ethan on 2026/8/11.
//

import Common
import CommonData
import Foundation

extension ReserverationConfirmationView {
    enum ReservationConfirmationTracking {
        static let pageName = "Reservation_Confirmation"
        static let screenViewEventCode = "Reservation_Confirmation"
        static let doneClickEventCode = "reservation_confirmation_done_click"
    }

    func trackQTReservationConfirmationScreenView() {
        tracker.track(
            event: ReservationConfirmationTracking.screenViewEventCode,
            pageName: ReservationConfirmationTracking.pageName,
            attributes: makeScreenViewTrackingAttributes()
        )
    }

    func trackQTReservationConfirmationDoneClick() {
        tracker.track(
            event: ReservationConfirmationTracking.doneClickEventCode,
            pageName: ReservationConfirmationTracking.pageName,
            attributes: makeDoneClickTrackingAttributes()
        )
    }
}

private extension ReserverationConfirmationView {
    func makeScreenViewTrackingAttributes() -> TrackingAttributes {
        let cart = dataStore.cart
        let roomsAndGuests = searchCriteria.roomsAndGuests
        let redeemedFNACount = trackingRedeemedFNACount(
            cart: cart,
            redeemedFNAs: bookingState.redeemedFNAs
        )

        return TrackingAttributes().also {
            $0["order_id"] = dataStore.order?.items?.first?.confirmationId
            $0["hotel_name"] = bookingState.currentProperty?.name
            $0["marsha_code"] = bookingState.currentProperty?.id
            $0["room_type"] = bookingState.currentRoom?.displayedDescription
            $0["checkin_time"] = trackingCheckInDate()
            $0["booking_time"] = Date()
            $0["advance_booking_window"] = advanceBookingWindowDays(
                bookingDate: Date(),
                checkInDate: searchCriteria.checkInDate,
                propertyTimeZone: bookingState.currentProperty?.timezone
            )
            $0["staylength"] = stayLength(
                checkInDate: searchCriteria.checkInDate,
                checkOutDate: searchCriteria.checkOutDate
            )
            $0["roomcount"] = roomsAndGuests.roomsCount
            $0["adults"] = roomsAndGuests.adultsCount
            $0["children"] = roomsAndGuests.childrenCount
            $0["pet"] = roomsAndGuests.hasPets ? 1 : 0
            $0["payment_type"] = resolvePaymentType(
                cart: cart,
                redeemedFNACount: redeemedFNACount
            )
            $0["revenue"] = trackingRevenueAmount(from: cart)
            $0["currency_code"] = bookingState.currentProperty?.currency
            $0["taxes"] = trackingDecimalAmount(from: cart?.taxes?.amount)
            $0["fees"] = trackingDecimalAmount(from: cart?.fees?.amount)
            $0["rate_code"] = bookingState.currentRate?.ratePlanCode
            $0["cluster_code"] = trackingClusterCode()
            $0["login_status"] = isSignedIn ? 0 : 1
            $0["point_amount"] = cart?.totalAmount.totalPointsUsed?.toInt()
            $0["fna_amount"] = trackingFNAPointsAmount(from: cart)
            $0["fna_number"] = redeemedFNACount > 0 ? redeemedFNACount : nil
        }
    }

    func makeDoneClickTrackingAttributes() -> TrackingAttributes {
        TrackingAttributes().also {
            $0["button_type"] = "button"
            $0["button_name"] = "done"
        }
    }

    func stayLength(checkInDate: Date?, checkOutDate: Date?) -> Int? {
        safeLet(checkInDate, checkOutDate) { checkInDate, checkOutDate in
            guard let lengthOfStay = calendar.dateComponents(
                [.day],
                from: calendar.startOfDay(for: checkInDate),
                to: calendar.startOfDay(for: checkOutDate)
            ).day, lengthOfStay > 0 else {
                return nil
            }
            return lengthOfStay
        }
    }

    func trackingCheckInDate() -> Date? {
        guard let checkInDate = searchCriteria.checkInDate else { return nil }

        let components = calendar.dateComponents([.year, .month, .day], from: checkInDate)
        var utcCalendar = Calendar(identifier: .gregorian)
        utcCalendar.timeZone = TimeZone.utc
        return utcCalendar.date(from: components)
    }

    func trackingClusterCode() -> String? {
        if let clusterCode = bookingState.currentRate?.clusterCode, !clusterCode.isEmpty {
            return clusterCode
        }

        switch bookingState.currentRate?.categoryCode {
        case .standard, .standardrates:
            return "Standard"
        default:
            return nil
        }
    }

    func trackingRevenueAmount(from cart: CommerceCart?) -> NSDecimalNumber? {
        cart.flatMap { cart in
            trackingDecimalAmount(from: cart.totalAmount.totalCash)
        }
    }

    func trackingDecimalAmount(from amount: Double?) -> NSDecimalNumber? {
        guard let amount, amount > 0 else { return nil }
        return amount.asTrackingDecimalAmount()
    }

    func advanceBookingWindowDays(
        bookingDate: Date,
        checkInDate: Date?,
        propertyTimeZone: TimeZone?
    ) -> Int? {
        safeLet(checkInDate, propertyTimeZone) { checkInDate, propertyTimeZone in
            var hotelCalendar = Calendar(identifier: .gregorian)
            hotelCalendar.timeZone = propertyTimeZone

            let checkInComponents = calendar.dateComponents([.year, .month, .day], from: checkInDate)
            let bookingComponents = hotelCalendar.dateComponents([.year, .month, .day], from: bookingDate)

            return safeLet(
                hotelCalendar.date(from: checkInComponents),
                hotelCalendar.date(from: bookingComponents)
            ) { checkInDay, bookingDay in
                hotelCalendar.dateComponents([.day], from: bookingDay, to: checkInDay).day
            }
        }
    }

    func resolvePaymentType(cart: CommerceCart?, redeemedFNACount: Int) -> String? {
        cart.map { cart in
            let hasFNA = redeemedFNACount > 0 || cart.rateDetailsPerItem.contains(where: \.isFNA)
            let hasCash = cart.totalAmount.totalCash > 0
            let hasPoints = (cart.totalAmount.totalPointsUsed?.toInt() ?? 0) > 0

            switch (hasFNA, hasPoints, hasCash) {
            case (true, true, _):
                return "Points and FNA"
            case (true, false, _):
                return "FNA"
            case (false, true, true):
                return "Cash and Points"
            case (false, true, false):
                return "Points"
            default:
                return "Cash"
            }
        }
    }

    func trackingRedeemedFNACount(
        cart: CommerceCart?,
        redeemedFNAs: [FreeNightAwardDetail]
    ) -> Int {
        if !redeemedFNAs.isEmpty {
            return redeemedFNAs.count
        }

        return cart?.rateDetailsPerItem.filter(\.isFNA).count ?? 0
    }

    func trackingFNAPointsAmount(from cart: CommerceCart?) -> Int? {
        guard let cart else { return nil }

        let total = cart.rateDetailsPerItem
            .filter(\.isFNA)
            .reduce(0) { total, detail in
                total + fnaPointsValue(for: detail)
            }

        return total > 0 ? total : nil
    }

    func fnaPointsValue(for detail: CommerceCart.ItemGroup.Item.RateDetail) -> Int {
        if let discount = detail.discount {
            return discount
        }

        if let freeNightsPoints = detail.freeNightsPoints, freeNightsPoints > 0 {
            return freeNightsPoints
        }

        if let points = detail.amount.points,
           let topOff = detail.fnaTopOffPoints,
           points > topOff {
            return points - topOff
        }

        return detail.amount.points ?? 0
    }
}
