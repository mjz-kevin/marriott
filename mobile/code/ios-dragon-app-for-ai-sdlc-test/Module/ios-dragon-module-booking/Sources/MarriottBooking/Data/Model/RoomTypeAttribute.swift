//
//  RoomTypeAttribute.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/8/8.
//

import Foundation

struct RoomTypeAttribute: Sendable, Hashable, Identifiable {
    var id: String
    var description: String?
    var category: RoomTypeCategory?
}

struct RoomTypeCategory: Sendable, Hashable {
    var code: String?
    var description: String?
}

extension BookingUXLGraph.IOSChinaHotelRoomFragment.RoomAttribute.Attribute {
    var toRoomTypeAttribute: RoomTypeAttribute {
        .init(id: id ?? UUID().uuidString,
              description: description,
              category: .init(code: category?.code,
                              description: category?.description))
    }
}
