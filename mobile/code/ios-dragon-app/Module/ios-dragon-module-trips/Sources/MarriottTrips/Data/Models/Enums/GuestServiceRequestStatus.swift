//
//  ServiceRequestStatus.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/15/25.
//

import Foundation

enum GuestServiceRequestStatus: String, CaseIterable, Sendable, Codable {
    case closed = "CLOSED"
    case failed = "FAILED"
    case inProgress = "IN_PROGRESS"
    case open = "OPEN"
    
    init(code: String) throws {
        switch code.uppercased() {
        case "CLOSED": self = .closed
        case "FAILED": self = .failed
        case "IN_PROGRESS": self = .inProgress
        case "OPEN": self = .open
        default: throw ParseError.invalidEnumValue(code, type: "GuestServiceRequestStatus")
        }
    }
    
    init(from value: TripsUXLGraph.HotelOpsServiceRequestStatusType) {
        switch value {
        case .closed: self = .closed
        case .failed: self = .failed
        case .inProgress: self = .inProgress
        case .open: self = .open
        }
    }
    
    func toUXL() -> TripsUXLGraph.HotelOpsServiceRequestStatusType {
        switch self {
        case .closed: .closed
        case .failed: .failed
        case .inProgress: .inProgress
        case .open: .open
        }
    }
}
