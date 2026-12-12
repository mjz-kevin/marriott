//
//  RoomDetailModel.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/7/10.
//

import Foundation

struct RoomDetailModel: Sendable, Hashable {
    let id: String = UUID().uuidString
    let title: String
    let descriptions: [String]
}
