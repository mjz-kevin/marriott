//
//  GroupBookingContext+GroupsReslinkEvent.swift
//  MarriottSearch
//

import CommonData
import Foundation

extension GroupBookingContext {
    init(eventId: String, property: GroupsReslinkEvent.Property) {
        self.init(
            eventId: eventId,
            bookingCodes: property.bookingCodes,
            currencyCode: property.startingRate?.currencyCode,
            availableStartDate: property.availableStartDate,
            availableEndDate: property.availableEndDate,
            bookingEndDate: property.bookingEndDate
        )
    }
}
