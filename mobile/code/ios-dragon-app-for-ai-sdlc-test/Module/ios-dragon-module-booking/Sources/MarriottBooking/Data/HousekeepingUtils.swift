//
//  HousekeepingUtils.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 12/15/25.
//

import Foundation
import CommonData

struct HousekeepingUtils {

    /// Transforms add-ons for display by:
    /// 1. Transforming housekeeping add-on descriptions
    /// 2. Removing duplicate housekeeping add-ons per room
    /// 3. Injecting fake add-ons to show default selections
    static func adjustHousekeepingAddOnsForDisplay(
        addOns: [CommerceCart.RoomAddOn],
        housekeepingType: HousekeepingType?,
        numberOfRooms: Int,
        startDate: String,
        endDate: String,
        isACRS: Bool = false
    ) -> [CommerceCart.RoomAddOn] {
        guard let type = housekeepingType else { return addOns }

        var result: [CommerceCart.RoomAddOn] = []
        let grouped = Dictionary(grouping: addOns, by: { $0.ordinal ?? "1" })

        for roomNumber in 1...numberOfRooms {
            let roomAddOns = grouped[String(roomNumber)] ?? []
            var housekeepingFound = false

            for addOn in roomAddOns {
                if HousekeepingConstants.isHousekeepingAddOn(addOn.id) {
                    if housekeepingFound {
                        continue
                    }

                    let transformed = getHousekeepingAddOn(
                        type: type,
                        roomNumber: roomNumber,
                        isAccept: isHousekeepingAcceptAddOn(addOn.id) ?? type.defaultSelection,
                        startDate: startDate,
                        endDate: endDate,
                        isACRS: isACRS
                    )
                    result.append(transformed)
                    housekeepingFound = true
                } else {
                    result.append(addOn)
                }
            }

            if !housekeepingFound {
                let fakeAddOn = getHousekeepingAddOn(
                    type: type,
                    roomNumber: roomNumber,
                    isAccept: type.defaultSelection,
                    startDate: startDate,
                    endDate: endDate,
                    isACRS: isACRS
                )
                result.append(fakeAddOn)
            }
        }

        return result
    }

    private static func getHousekeepingAddOn(
        type: HousekeepingType,
        roomNumber: Int,
        isAccept: Bool,
        startDate: String,
        endDate: String,
        isACRS: Bool
    ) -> CommerceCart.RoomAddOn {
        let id: String
        if isACRS {
            id = isAccept ? type.dttOptInId : type.dttOptOutId
        } else {
            id = isAccept ? type.optInId : type.optOutId
        }

        let description = isAccept
        ? "Accept Housekeeping Service".localized
        : "Decline Housekeeping Service".localized

        return CommerceCart.RoomAddOn(
            id: id,
            description: description,
            statusCode: nil,
            ordinal: String(roomNumber)
        )
    }

    private static func isHousekeepingAcceptAddOn(_ id: String) -> Bool? {
        switch id {
        case HousekeepingConstants.planAOptInIdFake,
             HousekeepingConstants.planBOptInId,
             HousekeepingConstants.dttPlanBOptInId:
            return true
        case HousekeepingConstants.planAOptOutId,
             HousekeepingConstants.planBOptOutIdFake,
             HousekeepingConstants.dttPlanAOptOutId:
            return false
        default:
            return nil
        }
    }
}
