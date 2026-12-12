//
//  DataStoreError.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/31/25.
//

// MARK: - DataStoreError

enum DataStoreError: Error, CustomStringConvertible, @unchecked Sendable {
    case needsImplementation
    case requiresGuestData(context: DataStoreContext?, error: Error? = nil)
    case invalidReservationSearch(context: DataStoreContext?, error: Error? = nil)
    case missingModuleConfiguration
    case tripNotFoundForNewBooking(confirmationNumber: String, context: DataStoreContext?, error: Error? = nil)
    case tripNotFound(tripId: String, context: DataStoreContext?)
    case messageServiceRequestFailed
    case missingPropertyId(context: DataStoreContext?)
    case missingProductId(context: DataStoreContext?)
    case invalidUrl

    var description: String {
        switch self {
        case .needsImplementation:
            return "Needs implementation"
        case .requiresGuestData(context: let context, error: let error):
            return "Requires GuestData Error \(context?.action.description ?? "Unknown") \(error?.localizedDescription ?? "Unknown")"
        case .invalidReservationSearch(context: let context, error: let error):
            return "Unable to find reservation Error \(context?.action.description ?? "Unknown") \(error?.localizedDescription ?? "Unknown")"
        case .missingModuleConfiguration:
            return "Missing Module Configuration"
        case .tripNotFoundForNewBooking(let confirmationNumber, let context, let error):
            return "Trip data for new booking not found for \(confirmationNumber). Error \(context?.action.description ?? "Unknown") \(error?.localizedDescription ?? "Unknown")"
        case .tripNotFound(let tripId, let context):
            return "Trip not found for ID \(tripId) during \(context?.action.description ?? "Unknown")"
        case .messageServiceRequestFailed:
            return "Message Service Request Failed, unable to get serviceRequestId"
        case .missingPropertyId(context: let context):
            return "Missing property ID for \(context?.action.description ?? "Unknown")"
        case .missingProductId(context: let context):
            return "Missing product ID for \(context?.action.description ?? "Unknown")"
        case .invalidUrl:
            return "Invalid URL"
        }
    }
}
