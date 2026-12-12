//
//  ServiceRequestInput.swift
//  MarriottTrips
//
//  Created by Paul Kim on 7/8/25.
//

import Foundation
import UXL

struct ServiceRequestInput: Sendable, Hashable {
    let service: GuestServiceOption
    let quantity: Int?
    let requestNote: String?
    let maxWaitTime: Int?
    let dueDate: Date?
    
    func toHotelOpsCreateServiceRequestInput() -> TripsUXLGraph.HotelOpsCreateServiceRequestInput {
        // Map service code to GraphQL enum
        let graphQLServiceCode = service.service.code.toHotelOpsStayServiceCategoryType()
        
        // Create service input - only send serviceCode, not categoryCode (matches global app)
        let serviceInput = TripsUXLGraph.HotelOpsCreateStayServiceInput(
            categoryCode: .none,
            serviceCode: .some(.case(graphQLServiceCode))
        )
        
        // Create service request input matching global app pattern
        return TripsUXLGraph.HotelOpsCreateServiceRequestInput(
            quantity: .some(Int32(quantity ?? 0)),  // Global app defaults to 0 if nil
            service: .some(serviceInput),
            issueDate: .none,  // Global app doesn't send this
            dueDate: dueDate.map { .some($0.toUXL()) } ?? .none,
            maxWaitTime: .some(Int32(maxWaitTime ?? 0)),  // Global app defaults to 0 if nil
            requestNote: requestNote.map { .some($0) } ?? .none,
            status: .none  // Global app doesn't send this
        )
    }
    
}
