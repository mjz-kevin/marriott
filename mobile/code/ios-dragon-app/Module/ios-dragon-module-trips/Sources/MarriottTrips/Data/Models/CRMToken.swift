//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 4/24/25.
//

import Foundation

/// Customer Relationship Management (CRM) authentication token used for authenticating requests to CRM systems, particularly for guest service operations.
struct CRMToken: Sendable {
    let token: String
    let expiresIn: Int
}
