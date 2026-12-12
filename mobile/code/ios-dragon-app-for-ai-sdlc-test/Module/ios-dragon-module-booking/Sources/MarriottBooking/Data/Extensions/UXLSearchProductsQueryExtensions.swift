//
//  UXLDataExtensions.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/11.
//

import Foundation

typealias AsHotelRoom = BookingUXLGraph.IOSChinaProductSearchByPropertyConnectionFragment.Edge.Node.AsHotelRoom

fileprivate enum HotelRoomRate: String {
    case cash = "HotelRoomRateModesCash"
    case points = "HotelRoomRateModesPoints"
    case cashAndPoints = "HotelRoomRateModesCashAndPoints"
    case pointsPlusCashUpgrade = "HotelRoomRateModesPointsPlusCashUpgrade"
}

extension BookingUXLGraph.IOSChinaSearchProductsByPropertyQuery.Data {
    func mapToRooms() -> [Room] {
        guard let edges = commerce.product.searchProductsByProperty?.asProductSearchByPropertyConnection?.edges else {
            print("product search service does not return room list")
            return []
        }
        
        let asHotelRooms: [AsHotelRoom] = edges.compactMap {
            guard let hotelRoom = $0?.node?.asHotelRoom else { return nil}
            return hotelRoom
        }
        
        let group = Dictionary(grouping: asHotelRooms) {
            $0.basicInformation?.type
        }
        
        let rooms: [Room] = group.compactMap {
            let roomType = $0.key
            let hotelRooms: [AsHotelRoom] = $0.value
                .filter { room in
                    // Exclude rooms with inventory less than requested quantity.
                    // The check is only applicable when both `roomsAvailable` and `roomsRequested` are not null.
                    guard let roomsAvailable = room.basicInformation?.roomsAvailable,
                          let roomsRequested = room.basicInformation?.roomsRequested else {
                        return true
                    }

                    return roomsAvailable >= roomsRequested
                }
            
            guard let roomType else {
                return nil
            }
            
            return hotelRooms.mapToRoom(roomType: roomType)
        }
        
        return rooms
    }
}

extension BookingUXLGraph.IOSChinaGetRoomUpgradeQuery.Data.Order.Item {
    func mapToRoomUpgrade() -> [RoomUpgrade] {

        guard let edges = upsellConnection?.edges else { return [] }

        return edges.map { edge in
            let rates = edge?.node?.rates
            let averageNightlyAmountFields = rates?.rateAmountsByMode?.averageNightlyRatePerUnit?.amount?.fragments.iOSChinaAmountFieldsFragment.toRatePrice()
            let originRate = product?.asHotelRoom?.rates?.rateAmountsByMode?.averageNightlyRatePerUnit?.amount?.fragments.iOSChinaAmountFieldsFragment.toRatePrice()
            let grandTotal: RatePrice? = edge?.node?.totalPricing?.rateAmountsByMode?.grandTotal?.amount?.fragments.iOSChinaAmountFieldsFragment.toRatePrice()
            let totalTaxesFees: RatePrice? = edge?.node?.totalPricing?.rateAmountsByMode?.totalTaxesPerQuantity?.amount?.fragments.iOSChinaAmountFieldsFragment.toRatePrice()
            let subTotal: RatePrice? = edge?.node?.totalPricing?.rateAmountsByMode?.subTotalPerQuantity?.amount?.fragments.iOSChinaAmountFieldsFragment.toRatePrice()
            let propertyBasicInfo = property?.asHotel?.basicInformation
            let edgeBasicInfo = edge?.node?.basicInformation
            let productBasicInfo = product?.asHotelRoom?.basicInformation
            let description = edgeBasicInfo?.description
            let productId = edge?.node?.productId
            let imageURL = edge?.node?.roomType?.photoGallery?.asHotelRoomProductImageConnection?.edges?.first??.node?.imageUrls?.classicHorizontal

            return RoomUpgrade(imageURL: imageURL ?? "",
                               description: description ?? "",
                               rate: averageNightlyAmountFields ?? .default,
                               originalRate: originRate ?? .default,
                               roomType: edgeBasicInfo?.type?.id ?? "",
                               roomTypeName: edgeBasicInfo?.name ?? "",
                               productId: productId ?? "",
                               propertyCode: property?.asHotel?.id ?? "",
                               propertyName: propertyBasicInfo?.asHotelBasicInformation?.name ?? "",
                               rateName: rates?.rateName ?? "",
                               grandTotalRate: grandTotal ?? .default,
                               totalTaxesFeesRate: totalTaxesFees ?? .default,
                               subTotalRate: subTotal ?? .default,
                               isMembersOnly: edgeBasicInfo?.membersOnly ?? false,
                               freeCancellationUntil: edgeBasicInfo?.freeCancellationUntil,
                               isERS: edgeBasicInfo?.oldRates == false,
                               actualRoomsAvailable: productBasicInfo?.actualRoomsAvailable,
                               numberAvailable: productBasicInfo?.roomsAvailable ?? 0
            )
        }
    }
}

extension BookingUXLGraph.IOSChinaAmountFieldsFragment {
    func toRatePrice() -> RatePrice {
        RatePrice(
            amount: Utils.formatToDecimalPlaces(
                origin?.amount?.toInt(),
                origin?.decimalPoint
            ),
            currency: origin?.currency ?? ""
)
    }
}

extension [AsHotelRoom] {
    fileprivate static func roomDescription(name: String?, description: String?) -> String {
        guard let name, !name.isEmpty else { return description ?? "" }
        guard let description, !description.isEmpty else { return name }
        return "\(name), \(description)"
    }

    func mapToRoom(roomType: String) -> Room? {
        guard let firstRoom = self.first else {
            return nil
        }
        
        let roomDescription = Self.roomDescription(
            name: firstRoom.basicInformation?.name,
            description: firstRoom.basicInformation?.description
        )

        return Room(
            id: firstRoom.id,
            type: roomType,
            description: firstRoom.basicInformation?.description,
            name: firstRoom.basicInformation?.name,
            rates: self.compactMap { $0.toRate() }.removeDuplicateRates(roomDescription: roomDescription),
            // the room attributes are used to display the room type filter
            roomAttributes: firstRoom.roomAttributes?.first??.attributes?.compactMap { $0?.toRoomTypeAttribute } ?? []
        )
    }
}

extension AsHotelRoom {
    func toRate() -> Rate? {
        // Extract basic information and rate details
        guard let basicInfo = self.basicInformation, let rateType = self.rates?.rateModes?.__typename else {
            return nil
        }
        
        let roomsRequested = totalPricing?.quantity ?? 1
        let pricePerRoom = totalPricing?.rateModes?.subtotalPlusMandatoryFeesPerQuantity?.amount?
            .fragments.iOSChinaDttMonetaryAmountFragment
            .toRatePrice()
        let totalPricePerRoom = totalPricing?.rateModes?.grandTotal?.amount?
            .fragments.iOSChinaDttMonetaryAmountFragment
            .toRatePrice()
            .divided(roomsRequested: roomsRequested)
        let totalPriceForStay = totalPricing?.rateModes?.grandTotal?.amount?
            .fragments.iOSChinaDttMonetaryAmountFragment
            .toRatePrice()
        let pointsPerStay = totalPricing?.rateModes?.pointsPerQuantity?
            .fragments.iOSChinaRateAmountPointsFragment
            .toRatePoints()
            .times(roomsRequested: totalPricing?.quantity ?? 1)
        var mode: Rate.Payment? = nil
        
        switch rateType {
        case HotelRoomRate.cash.rawValue:
            // check if any required values are missing
            guard let pricePerRoom, let totalPricePerRoom else {
                return nil
            }
            mode = .cash(
                Rate.Payment.Cash(
                    pricePerRoomNight: pricePerRoom
                        .toNightlyPrice(lengthOfStay: basicInfo.lengthOfStay ?? 1),
                    totalPricePerRoomNight: totalPricePerRoom
                        .toNightlyPrice(lengthOfStay: basicInfo.lengthOfStay ?? 1),
                    subtotalPlusMandatoryFeesForStay: pricePerRoom.times(roomsRequested: roomsRequested),
                    totalPriceForStay: totalPriceForStay
                )
            )
        case HotelRoomRate.points.rawValue:
            // check if any required values are missing
            guard let pointsPerStay else {
                return nil
            }
            
            mode = .points(
                Rate.Payment.Points(
                    pointsPerStay: pointsPerStay
                )
            )
        case HotelRoomRate.cashAndPoints.rawValue, HotelRoomRate.pointsPlusCashUpgrade.rawValue:
            // check if any required values are missing
            guard let pricePerRoom, let totalPricePerRoom, let pointsPerStay else {
                return nil
            }
            
            mode = .mixed(
                Rate.Payment.Mixed(
                    pricePerRoomNight: pricePerRoom
                        .times(roomsRequested: totalPricing?.quantity ?? 1),
                    totalPricePerRoomNight: totalPricePerRoom
                        .times(roomsRequested: totalPricing?.quantity ?? 1),
                    pointsPerStay: pointsPerStay
                )
            )
        default:
            break
        }
        
        guard let mode else { return nil }

        let category = availabilityAttributes?.productRateCategory?.typeCode
        let clusterCode = availabilityAttributes?.productRateCategory?.value
        let details: [Rate.Detail] = rateDetails?.compactMap({ detail in
            detail?.toRateDetail()
        }) ?? []
        let ratePlanCode = basicInfo.ratePlan?.compactMap({ $0?.ratePlanCode }).first(where: { !($0.isEmpty) })

        return Rate(
            id: self.id,
            name: self.rates?.name ?? "",
            description: self.rates?.description,
            payment: mode,
            freeCancellationUntil: basicInfo.freeCancellationUntil?.date,
            category: category ?? "",
            clusterCode: clusterCode,
            ratePlanCode: ratePlanCode,
            isMememberOnly: basicInfo.isMembersOnly ?? false,
            details: details,
            qualifiedRateRestriction: basicInfo.ratePlan?.first??.qualifiedRateRestriction?.toQualifiedRateRestriction(),
            sourceOfRate: basicInfo.sourceOfRate?.value?.toRateSourceOfRate()
        )
    }
}

fileprivate extension BookingUXLGraph.IOSChinaHotelRoomRateFragment.RateModes {
    func getPricePerNight() -> RatePrice? {
        self.asHotelRoomRateModesCash?.averageNightlyRatePerUnit?.amount?.fragments.iOSChinaDttMonetaryAmountFragment
            .toRatePrice() ??
        self.asHotelRoomRateModesPointsPlusCashUpgrade?.pointsPlusCashUpgradePerUnit?.amount?
            .fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice() ??
        self.asHotelRoomRateModesCashAndPoints?.cashAndPointsPerUnit?.amount?
            .fragments.iOSChinaDttMonetaryAmountFragment.toRatePrice()
    }
}

fileprivate extension BookingUXLGraph.CommerceProductRateSource {
    func toRateSourceOfRate() -> Rate.SourceOfRate? {
        switch self {
        case .acrs: .acrs
        case .dsp: .dsp
        case .marsha: .marsha
        }
    }
}

fileprivate extension BookingUXLGraph.IOSChinaHotelRoomBasicInformationFragment.RatePlan.QualifiedRateRestriction {
    func toQualifiedRateRestriction() -> Rate.QualifiedRateRestriction? {
        guard let restrictedRateType,
                let type = Rate.QualifiedRateRestriction.RestrictedType(rawValue: restrictedRateType.rawValue)
        else { return nil }
        
        return Rate.QualifiedRateRestriction(
            guestAltCustIdPresentedInd: guestAltCustIdPresentedInd ?? false,
            guestAuthorizedInd: guestAuthorizedInd ?? false,
            rateRestrictedInd: rateRestrictedInd ?? false,
            restrictedRateType: type,
            rrvServiceAvailableInd: rrvServiceAvailableInd ?? false
        )
    }
}

extension BookingUXLGraph.IOSChinaDttMonetaryAmountFragment {
    func toRatePrice() -> RatePrice {
        .init(
            amount: Utils.formatToDecimalPlaces(amount.toInt(), decimalPoint),
            currency: self.currency
        )
    }
}

extension BookingUXLGraph.IOSChinaRateAmountPointsFragment {
    func toRatePoints() -> RatePoints {
        .init(freeNights: self.freeNightsPoints, points: self.points ?? 0)
    }
}

extension BookingUXLGraph.IOSChinaRateAmountCashAndPointsFragment {
    func toRatePoints() -> RatePoints {
        .init(freeNights: self.freeNightsPoints, points: self.points ?? 0)
    }
}

fileprivate extension RatePrice {
    func toNightlyPrice(lengthOfStay: Int) -> RatePrice {
        .init(amount: amount / Double(lengthOfStay), currency: currency)
    }
}

fileprivate extension RatePrice {
    func times(roomsRequested: Int) -> RatePrice {
        .init(amount: amount * Double(roomsRequested), currency: currency)
    }
    
    func divided(roomsRequested: Int) -> RatePrice {
        .init(amount: amount / Double(roomsRequested), currency: currency)
    }
}

fileprivate extension RatePoints {
    func times(roomsRequested: Int) -> RatePoints {
        .init(freeNights: freeNights, points: points * roomsRequested)
    }
}

fileprivate extension BookingUXLGraph.IOSChinaHotelRoomFragment.RateDetail {
    func toRateDetail() -> Rate.Detail {
        .init(
            startDate: startDate ?? "",
            isFreeNight: isFreeNight ?? false,
            marketCode: marketCode,
            ratePlanTypeCode: ratePlanType?.code
        )
    }
}

fileprivate struct Utils {
    static func formatToDecimalPlaces(_ originalValue: Int?, _ places: Int?) -> Double {
        guard let value = originalValue, let decimalPoint = places else { return -1.0 } // refer to Convert.ERROR_VALUE in Android repo
        let factor = pow(10.0, Double(decimalPoint))
        return Double(value) / factor
    }
}

fileprivate extension String? {
    func toInt() -> Int? {
        guard let self else {
            return nil
        }
        
        return Int(self)
    }
}
