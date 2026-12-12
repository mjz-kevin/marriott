//
//  Extensions.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 7/28/25.
//
import CommonUI

extension GraphQLNullable {
    static func from(_ optionalValue: Wrapped?) -> GraphQLNullable<Wrapped> {
        if let value = optionalValue {
            return .some(value)
        } else {
            return .none
        }
    }
}
