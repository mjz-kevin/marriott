//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 6/13/25.
//

import Foundation

struct DeviceRegistrationToken: Sendable {
    let vendor: DigitalKeyVendorType
    let token: String
}
