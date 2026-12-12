//
//  String+Extensions.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/5/25.
//

import Foundation

extension String {
    /// Converts a human-readable string to UPPER_SNAKE_CASE
    /// Example: "On Request" -> "ON_REQUEST"
    func toSnakeCase() -> String {
        self.uppercased()
            .replacingOccurrences(of: " ", with: "_")
    }
}