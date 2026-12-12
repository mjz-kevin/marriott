//
//  UXLRequestContext.swift
//  UXL
//
//  Created by Nobel on 2025/9/3.
//

import Foundation
import Apollo

public extension TaskLocal where Value == Locale {
    @TaskLocal
    static var requestLocale: Locale = Locale.currentAppLocale
}

public func optionalLocaleOperation<T>(_ locale: Locale? = nil, operation: () async throws -> T) async rethrows -> T {
    if let locale {
        let response = try await TaskLocal.$requestLocale.withValue(locale) {
            return try await operation()
        }
        return response
    } else {
       return try await operation()
    }
}
