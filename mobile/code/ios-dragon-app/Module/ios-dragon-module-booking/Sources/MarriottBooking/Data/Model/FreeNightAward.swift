//
//  FreeNightAward.swift
//  MarriottBooking
//
//  Created by mai092 on 2026/1/22.
//

import Foundation
import Common

struct FreeNightAwardDetail: GuestAwardProtocol {
    let id: String
    let name: String
    let expires: Date
    let certificateNumber: String
    let code: String
    let topOffPoints: Int

    init(id: String = UUID().uuidString,
                name: String,
                expires: Date,
                certificateNumber: String,
                code: String,
                topOffPoints: Int
    ) {
        self.id = id
        self.name = name
        self.expires = expires
        self.certificateNumber = certificateNumber
        self.code = code
        self.topOffPoints = topOffPoints
    }
}
