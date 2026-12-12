//
//  ParseError.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/26/25.
//

import Foundation

/// Generic error for parsing/initialization failures
public enum ParseError: Error, Equatable {
    /// Invalid enum raw value
    case invalidEnumValue(String, type: String)
    /// Invalid format for parsing
    case invalidFormat(String, expectedFormat: String)
    /// Invalid value that doesn't match expected constraints
    case invalidValue(String)
    /// Required value is missing
    case missingValue(String)
}
