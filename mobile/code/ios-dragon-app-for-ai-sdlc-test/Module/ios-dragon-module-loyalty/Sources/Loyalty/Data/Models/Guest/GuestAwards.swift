//
//  File.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 5/19/25.
//

import Foundation
import Common

struct GuestAward: GuestAwardProtocol {
    var id: String = UUID().uuidString
    var type: AwardType
    var name: String
    var expires: Date
    var count: Int
    var certificateNumber: String?
    var code: String? //FNA only

    var isExpired: Bool {
        expires.startOfDay < Date().startOfDay
    }
}
