//
//  HotelGroupEventDetail+GroupsReslinkEvent.swift
//  MarriottSearch
//

import Foundation
import UXL

typealias GroupBookingHotelDetail = ShopUXLGraph.IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord.HotelGroupEventDetail

extension GroupBookingHotelDetail {
    func toGroupsReslinkEventProperty() -> GroupsReslinkEvent.Property? {
        guard let propertyId = groupEventDetails?.groupBlock?.propertyId else {
            return nil
        }

        // ACRS properties use `groupBlockCode`; Marsha (and any other/unknown source) use `inventoryTypeCodes`.
        // Align with Android `DTTGroupReservationsBuilder.getGroupCodes`.
        let sourceCRS = groupEventDetails?.groupBlock?.sourceCRS?.uppercased()
        let bookingCodes: [String]
        if sourceCRS == "ACRS" {
            guard let groupBlockCode, !groupBlockCode.isEmpty else { return nil }
            bookingCodes = [groupBlockCode]
        } else {
            let codes = (inventoryTypeCodes ?? []).filter { !$0.isEmpty }
            guard !codes.isEmpty else { return nil }
            bookingCodes = codes
        }

        let contract = groupEventDetails?.groupBlock?.groupContract
        guard let rateAmount = contract?.lowestGroupsReslinkRate() else { return nil }

        let availableStart = GroupBookingDateParser.foundationDate(from: overriddenEventStartDate)
            ?? GroupBookingDateParser.foundationDate(from: contract?.timespans?.first?.start)
        let availableEnd = GroupBookingDateParser.foundationDate(from: overriddenEventEndDate)
            ?? GroupBookingDateParser.foundationDate(from: contract?.timespans?.first?.end)
        let bookingEnd = GroupBookingDateParser.foundationDate(from: contract?.releaseInventory.releaseInfo?.date)

        let blockId: String =
        if let groupBlockCode, !groupBlockCode.isEmpty {
            groupBlockCode
        } else {
            bookingCodes.joined(separator: "-")
        }

        return GroupsReslinkEvent.Property(
            propertyId: propertyId,
            blockId: blockId,
            name: "",
            bookingCodes: bookingCodes,
            availableStartDate: availableStart,
            availableEndDate: availableEnd,
            bookingEndDate: bookingEnd,
            startingRate: rateAmount,
            starRating: nil,
            reviewCount: nil,
            primaryImageURL: nil
        )
    }
}

private extension GroupBookingHotelDetail.GroupEventDetails.GroupBlock.GroupContract {
    func lowestGroupsReslinkRate() -> GroupsReslinkEvent.RateAmount? {
        var candidates: [GroupsReslinkEvent.RateAmount] = []
        for plan in pricePlans {
            guard let grid = plan.priceGridDetails else { continue }
            for rule in grid.amountRules {
                for inventoryType in rule.inventoryTypes {
                    guard let amountValue = inventoryType.amountValue,
                          let currency = amountValue.currencyCode,
                          let value = amountValue.value,
                          let decimals = amountValue.numberOfDecimals,
                          value > 0 else {
                        continue
                    }
                    candidates.append(
                        GroupsReslinkEvent.RateAmount(
                            currencyCode: currency,
                            amount: value,
                            decimalPlaces: decimals
                        )
                    )
                }
            }
        }

        return candidates.min { $0.decimalAmount < $1.decimalAmount }
    }
}
