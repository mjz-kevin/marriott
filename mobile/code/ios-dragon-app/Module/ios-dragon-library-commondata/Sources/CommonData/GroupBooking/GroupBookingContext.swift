//
//  GroupBookingContext.swift
//  CommonData
//

import Foundation
import SwiftUI

/// Group booking session payload for RLM (after a property is selected).
/// Does not include `propertyId`; pass that separately when opening RLM.
public struct GroupBookingContext: Sendable, Hashable, Equatable {
    public let eventId: String
    public let bookingCodes: [String]
    /// Display currency from Reslink starting rate; keeps RLM aligned with the landing page.
    public let currencyCode: String?
    public let availableStartDate: Date?
    public let availableEndDate: Date?
    public let bookingEndDate: Date?

    public init(
        eventId: String,
        bookingCodes: [String],
        currencyCode: String? = nil,
        availableStartDate: Date?,
        availableEndDate: Date?,
        bookingEndDate: Date?
    ) {
        self.eventId = eventId
        self.bookingCodes = bookingCodes
        self.currencyCode = currencyCode
        self.availableStartDate = availableStartDate
        self.availableEndDate = availableEndDate
        self.bookingEndDate = bookingEndDate
    }
}

public extension Optional where Wrapped == GroupBookingContext {
    /// Active group RLM when context is present and codes are non-empty.
    var isActiveGroupBooking: Bool {
        guard let context = self, !context.bookingCodes.isEmpty else { return false }
        return true
    }

    var bookingCodes: [String] {
        self?.bookingCodes ?? []
    }
}

public extension EnvironmentValues {
    @Entry var groupBookingEnvironment: GroupBookingContext? = nil
}
