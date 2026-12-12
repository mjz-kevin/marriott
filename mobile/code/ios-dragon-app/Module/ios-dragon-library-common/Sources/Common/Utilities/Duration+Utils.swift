//
//  Duration+Utils.swift
//  Common
//
//  Created by Paul Kim on 10/24/25.
//

import Foundation

extension Duration {

    /// Creates a duration representing the specified number of minutes.
    /// - Parameter value: The number of minutes
    /// - Returns: A duration of the specified number of minutes
    public static func minutes(_ value: Int) -> Duration {
        .seconds(value * 60)
    }

    /// Creates a duration representing the specified number of hours.
    /// - Parameter value: The number of hours
    /// - Returns: A duration of the specified number of hours
    public static func hours(_ value: Int) -> Duration {
        .seconds(value * 3600)
    }
}
