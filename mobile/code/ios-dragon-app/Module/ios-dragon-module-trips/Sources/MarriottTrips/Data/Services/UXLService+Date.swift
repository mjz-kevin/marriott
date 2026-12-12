//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 9/19/25.
//

import Foundation

extension Date {
    // converts date to uxl graphql datetime format
    func toUxlDateTime() -> TripsUXLGraph.DateTime {
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime]
        return formatter.string(from: self)
    }
}
