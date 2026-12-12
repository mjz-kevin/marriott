//
//  File.swift
//  UXL
//
//  Created by Sebastian Dombrowski on 8/19/25.
//

import Foundation

extension GraphQLNullable {
    static func from(_ optionalValue: Wrapped?) -> GraphQLNullable<Wrapped> {
        if let value = optionalValue {
            return .some(value)
        } else {
            return .none
        }
    }
}
