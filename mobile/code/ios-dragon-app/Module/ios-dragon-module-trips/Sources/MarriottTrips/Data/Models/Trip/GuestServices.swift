//
//  Services.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/15/25.
//

import Foundation

struct GuestServices {
    /// Whether service requests are enabled for this property/stay
    var isEnabled: Bool = false
    /// All available guest services at the property
    var options: [GuestServiceOption] = []
    /// Guest service requests made during the stay
    var requests: [GuestServiceRequest] = []
    /// Whether chat is enabled for the property
    var isChatEnabled: Bool = false
    /// Case management vendor name (e.g., "Salesforce")
    var cmsVendor: String?
}

struct GuestServiceOption: Identifiable, Hashable, Sendable {
    var id: GuestServiceCode { service.code }
    
    /// Service code and description
    let service: Lookup<GuestServiceCode> // CodeDescriptor
    /// Category code and description
    let category: Lookup<GuestServiceCategoryCode>? // CodeDescriptor
    /// Indicator if due date is allowed
    let isDueDateAllowed: Bool
    /// Whether the service request will be visible to the guest
//    let isGuestVisible: Bool
    /// Indicator if guest service request note/comment is required
    let isRequestNoteRequired: Bool
    /// Minimum count of service request
    let minCount: Int
    /// Maximum count of service request
    let maxCount: Int

}

/// Represents a guest service request made during a stay
struct GuestServiceRequest: Identifiable, Hashable, Sendable, Codable {
    /// Unique identifier for the request
    let id: String
    /// Service code and description
    let service: Lookup<GuestServiceCode>
    /// Category code and description
    let category: Lookup<GuestServiceCategoryCode>?
    /// Current status of the request
    let status: Lookup<GuestServiceRequestStatus>
    /// Status description
//    let statusDescription: String?
    /// Quantity requested
    let quantity: Int?
    /// When the request was issued
    let issuedAt: Date?
    /// When the request is due
    let dueDate: Date?
}
