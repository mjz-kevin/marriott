//
//  RoomDetailService.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/7/10.
//

import UXL

final class RoomDetailService: Sendable {
    private let uxl: GraphQLProvider

    init(uxl: GraphQLProvider) {
        self.uxl = uxl
    }

    func fetchRoomDetails(propertyId: String, roomId: String) async throws -> [RoomDetailModel] {
        try Task.checkCancellation()
        let query = BookingUXLGraph.IOSChinaProductByIdRoomDetailsQuery(productId: roomId)
        let response = try await uxl.fetch(query: query,
                                           cachePolicy: .cacheFirst
                                       )

        return mapToRoomDetail(data: response.data)
    }

    private func mapToRoomDetail(data: BookingUXLGraph.IOSChinaProductByIdRoomDetailsQuery.Data?) -> [RoomDetailModel] {
        guard let descriptions = data?.commerce.product.productById?.asHotelRoom?.descriptions, let descriptionDetails = descriptions.details else { return [] }
        
        return descriptionDetails.compactMap { detail in
            if let title = detail?.type?.description, let detailList = detail?.descriptions {
                let uniqueDetails = Array(Set(detailList.compactMap{ $0 }))
                let roomDetail = RoomDetailModel(title: title, descriptions: uniqueDetails)
                return roomDetail
            } else {
                return nil
            }
        }
    }
}
