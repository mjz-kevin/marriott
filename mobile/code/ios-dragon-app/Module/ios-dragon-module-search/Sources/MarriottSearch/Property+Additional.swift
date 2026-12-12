//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/19.
//  

import CommonData

extension Property.Address {
    func fullAddress() -> String {
        [String?](
            arrayLiteral: line1,
            city,
            stateProvince?.desc,
            postalCode
        )
        .compactMap(\.self)
        .filter { !$0.isEmpty }
        .joined(separator: ", ")
    }
}

extension Property.Contact {
    var phoneNumber: String? {
        numbers.first(where: {$0.code == "phone"})?.phoneNumber
    }
}
