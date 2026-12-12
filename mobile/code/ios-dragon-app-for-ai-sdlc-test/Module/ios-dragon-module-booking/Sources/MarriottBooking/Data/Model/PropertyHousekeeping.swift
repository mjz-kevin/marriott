//
//  PropertyHousekeeping.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 12/15/25.
//

import Foundation

public struct PropertyHousekeeping: Sendable {
    let details: [HousekeepingDetail]

    public struct HousekeepingDetail: Sendable {
        let key: String
        let value: String
        let lookupId: String
    }

    func getHousekeepingType() -> HousekeepingType? {
        let baseline = details.first { $0.lookupId == "2071" }?.value.lowercased()

        switch baseline {
        case "yes - housekeeping provided":
            let frequency = details.first { $0.lookupId == "2069" }?.value.lowercased()
            if frequency == "daily" {
                return .planADaily
            } else if frequency == "every other day" {
                return .planAEveryOtherDay
            }
            return nil

        case "yes - no scheduled service":
            return .planB

        default:
            return nil
        }
    }
}

public enum HousekeepingType: Sendable {
    case planADaily
    case planAEveryOtherDay
    case planB

    var frequency: String? {
        switch self {
        case .planADaily: return "Daily"
        case .planAEveryOtherDay: return "Every Other Day"
        case .planB: return nil
        }
    }

    var defaultSelection: Bool {
        switch self {
        case .planADaily, .planAEveryOtherDay: return true
        case .planB: return false
        }
    }

    var optInId: String {
        switch self {
        case .planADaily, .planAEveryOtherDay:
            return HousekeepingConstants.planAOptInIdFake
        case .planB:
            return HousekeepingConstants.planBOptInId
        }
    }

    var optOutId: String {
        switch self {
        case .planADaily, .planAEveryOtherDay:
            return HousekeepingConstants.planAOptOutId
        case .planB:
            return HousekeepingConstants.planBOptOutIdFake
        }
    }

    var dttOptInId: String {
        switch self {
        case .planADaily, .planAEveryOtherDay:
            return HousekeepingConstants.planAOptInIdFake
        case .planB:
            return HousekeepingConstants.dttPlanBOptInId
        }
    }

    var dttOptOutId: String {
        switch self {
        case .planADaily, .planAEveryOtherDay:
            return HousekeepingConstants.dttPlanAOptOutId
        case .planB:
            return HousekeepingConstants.planBOptOutIdFake
        }
    }
}

public struct HousekeepingConstants {
    static let housekeepingTypeCode = "HACKOR.50"

    static let planAOptOutId = "J8"
    static let dttPlanAOptOutId = "HD"
    static let planBOptInId = "J9"
    static let dttPlanBOptInId = "HA"

    static let planAOptInIdFake = "PLAN_A_OPT_IN_ID_FAKE"
    static let planBOptOutIdFake = "PLAN_B_OPT_OUT_ID_FAKE"

    static let allHousekeepingIds: Set<String> = [
        planAOptInIdFake,
        planAOptOutId,
        dttPlanAOptOutId,
        planBOptInId,
        planBOptOutIdFake,
        dttPlanBOptInId
    ]

    static func isHousekeepingAddOn(_ id: String) -> Bool {
        allHousekeepingIds.contains(id)
    }
}
