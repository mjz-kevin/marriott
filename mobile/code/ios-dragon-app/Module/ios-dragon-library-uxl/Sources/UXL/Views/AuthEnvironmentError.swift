//
//  AuthEnvironmentError.swift
//  UXL
//
//  Created by Claude on 1/7/25.
//

import Foundation

enum AuthEnvironmentError: Error, CustomStringConvertible, Sendable {
    case alreadyInstalled(firstCaller: StaticString, secondCaller: StaticString)

    var description: String {
        switch self {
        case let .alreadyInstalled(first, second):
            "authEnvironment() installed more than once. First: \(first), Second: \(second)"
        }
    }
}