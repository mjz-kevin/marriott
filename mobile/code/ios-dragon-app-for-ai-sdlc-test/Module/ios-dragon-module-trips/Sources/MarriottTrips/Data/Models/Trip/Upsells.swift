//
//  Upsells.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import Foundation
import Common
import CommonUI
import CommonData

struct Upsells {
    var options: [UpsellOption] = []
}


struct UpsellOption: Identifiable, Sendable {

    var id: String { productId }
    let productId: String
    var roomTypeCode: String?
    var type: String?
    var name: String?
    var description: String?
    var images: [MarriottImageSource] = []
    var averageNightlyRate: MonetaryAmount

    var nameAndDescription: String? {
        let joined = [name, description]
            .compactMap { $0 }
            .joined(separator: ", ")

        return joined.isEmpty ? nil : joined
    }
}

extension UpsellOption {

    init(from fragment: TripsUXLGraph.IOSChinaTripsOrderLineItemUpsellFragment) throws {
        guard let productIdValue = fragment.productId else {
            throw ParseError.missingValue("IOSChinaTripsOrderLineItemUpsellFragment.productId")
        }
        productId = productIdValue

        roomTypeCode = fragment.roomType?.roomTypeCode
        type = fragment.basicInformation?.type?.id
        name = fragment.basicInformation?.name
        description = fragment.basicInformation?.description

        images = fragment.roomType?.photoGallery?.asHotelRoomProductImageConnection?.edges?.compactMap {
            ($0?.node?.imageUrls?.fragments.iOSChinaTripsImageRenditionFragment).map(MarriottImageSource.init(from:))
        } ?? []

        guard let rateFragment = fragment.rates?.rateAmountsByMode?.averageNightlyRatePerUnit?.amount?.origin?.fragments.iOSChinaTripsMonetaryAmountFragment else {
            throw ParseError.missingValue("IOSChinaTripsOrderLineItemUpsellFragment.rates.rateAmountsByMode.averageNightlyRatePerUnit.amount.origin")
        }
        averageNightlyRate = try MonetaryAmount(from: rateFragment)
    }

}


extension Trip {

    var isEligibleForUpsells: Bool {
        let isBeforeArrival = [.future, .preArrival, .checkInEligible, .checkInModifiable].contains(phase)

        guard isBeforeArrival,
              reservation.isModifiable,
              !reservation.isRedemption,
              numberOfRooms == 1,
              reservation.reservationType != .group,
              !awards.hasActiveRequest else {
            return false
        }

        if let request = awards.request {
            let hasBlockingAwardStatus = request.status == .denied || request.status == .unknown
            guard !hasBlockingAwardStatus else {
                return false
            }
        }

        return true
    }

    var canRequestUpsells: Bool {
        isEligibleForUpsells && !upsells.options.isEmpty
    }

}
