//
//  Award.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/5/25.
//

import Foundation
import Common
import CommonUI
import CommonData

extension Trip {

    var awardRequestDeadline: Date {
        Awards.awardRequestDeadline(
            arrivalDate: arrivalDate.asDate(in: property.timeZone ?? .current),
            propertyTimeZone: property.timeZone ?? .current
        )
    }

    /// 是否已过 NUA 截止时间（入住前一天下午2点，基于酒店时区）
    var isPastAwardRequestDeadline: Bool {
        Awards.isPastAwardRequestDeadline(
            arrivalDate: arrivalDate.asDate(in: property.timeZone ?? .current),
            propertyTimeZone: property.timeZone ?? .current
        )
    }

    /// 是否可以创建新的升级请求
    var canRequestAwardUpgrades: Bool {
        awards.canRequestAwardUpgrades(numberOfRooms: numberOfRooms)
    }

    var showAwardUpgradeEntry: Bool {
        guard !reservation.isPlatformManaged else { return false }
        return canRequestAwardUpgrades
    }

    /// 当 NUA 状态为 pending/requested 时，是否可以修改或取消
    /// 如果已过截止时间，则不能修改或取消
    var canModifyOrCancelAwardRequest: Bool {
        guard awards.canEditRequest else { return false }
        return !isPastAwardRequestDeadline
    }
}
