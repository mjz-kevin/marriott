//
//  RoomUpgrade.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/9/12.
//
struct RoomUpgrade: Sendable, Hashable {
    let imageURL: String // TODO: APP-22358 - imageURL should be nullable
    let description: String
    let rate: RatePrice
    let originalRate: RatePrice
    let roomType: String
    let roomTypeName: String
    let productId: String
    let propertyCode: String
    let propertyName: String
    let rateName: String
    let grandTotalRate: RatePrice
    let totalTaxesFeesRate: RatePrice
    let subTotalRate: RatePrice
    let isMembersOnly: Bool
    let freeCancellationUntil: String?
    let isERS: Bool
    let actualRoomsAvailable: Int?
    let numberAvailable: Int

    var rateDifference: Double {
        rate.amount - originalRate.amount
    }
}

extension RoomUpgrade {
    func toRoom() -> Room {
        Room(id: productId,
             type: roomType,
             description: description,
             name: roomTypeName,
             rates: [
                .init(id: productId,
                      name: rateName,
                      description: "",
                      payment: .cash(.init(pricePerRoomNight: rate, totalPricePerRoomNight: totalTaxesFeesRate)),
                      freeCancellationUntil: freeCancellationUntil?.toSwiftDate,
                      category: "",
                      clusterCode: "",
                      ratePlanCode: nil,
                      isMememberOnly: isMembersOnly
                     )
             ])
    }
}

extension RoomUpgrade {
    static var mock: Self {
        RoomUpgrade(imageURL: "", description: "", rate: .default, originalRate: .default, roomType: "", roomTypeName: "", productId: "", propertyCode: "", propertyName: "", rateName: "", grandTotalRate: .default, totalTaxesFeesRate: .default, subTotalRate: .default, isMembersOnly: false, freeCancellationUntil: "", isERS: false, actualRoomsAvailable: 1, numberAvailable: 1)
    }
}
