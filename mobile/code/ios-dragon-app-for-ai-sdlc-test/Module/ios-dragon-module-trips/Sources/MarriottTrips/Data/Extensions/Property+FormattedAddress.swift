//
//  Property+FormattedAddress.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import Foundation

extension Property {

    // TODO: Consider locale-specific address formatting requirements
    // TODO: Consider adding property name for better map search results
    // TODO: Consider using lat/long coordinates if available
    /// Returns a formatted address string suitable for display or Maps URL
    var formattedAddress: String {
        let components = [
            address.line1,
            address.line2,
            address.city,
            address.stateProvince?.description,
            address.postalCode,
            address.country?.description
        ].compactMap { $0 }
        
        return components.joined(separator: ", ")
    }
}
