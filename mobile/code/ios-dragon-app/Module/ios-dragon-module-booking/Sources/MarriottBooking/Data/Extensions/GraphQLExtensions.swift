//
//  GraphQLExtensions.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/31.
//

public extension GraphQLNullable {
    init(optional: Wrapped?, defaultValue: Self = .none) {
        self = optional ?? defaultValue
    }
}
