//
//  AnalyticsIdentifiers.swift
//  Common
//
//  Created by Alan Downs on 10/31/25.
//

import Foundation

/// Alias to string for additional context when defining analytics event data

public struct AnalyticsIdentifier: ExpressibleByStringLiteral, RawRepresentable, Equatable, Sendable, Hashable, Codable {
    public let rawValue: String
    
    public init(stringLiteral value: StringLiteralType) {
        self.rawValue = value
    }
    
    public init?(rawValue: String) {
        self.rawValue = rawValue
    }
}

public extension AnalyticsIdentifier {
    
    static let pageName: Self = "mhr.mobile.pageName"
}
