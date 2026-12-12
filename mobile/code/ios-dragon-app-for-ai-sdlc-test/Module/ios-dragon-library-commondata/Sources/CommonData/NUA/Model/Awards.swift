//
//  Awards.swift
//  CommonData
//
//  Created by mhou516 on 2026/1/28.
//

import Common
import CommonUI
import Foundation

public struct Awards {

    public var isEligible: Bool
    public var tokensRequired: Int?
    public var request: AwardRequest?
    public var options: [AwardOption]

    public init(isEligible: Bool = false, tokensRequired: Int? = nil, request: AwardRequest? = nil, options: [AwardOption] = []) {
        self.isEligible = isEligible
        self.tokensRequired = tokensRequired
        self.request = request
        self.options = options
    }
}

public struct AwardRequest: Equatable {

    public var type: String
    public var status: AwardRequestStatus
    public var requestDate: Date?
    public var options: [AwardOption]

    public init(type: String, status: AwardRequestStatus, requestDate: Date? = nil, options: [AwardOption]) {
        self.type = type
        self.status = status
        self.requestDate = requestDate
        self.options = options
    }
}

public struct RoomTypeDetail: Equatable, Hashable {
    public var title: String
    public var descriptions: [String]

    public init(title: String, descriptions: [String]) {
        self.title = title
        self.descriptions = descriptions
    }
}

public struct AwardOption: Identifiable, Equatable, Hashable {

    public func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }

    public var id: String
    public var name: String?
    public var description: String?
    public var categoryCode: String?
    public var roomTypeCode: String?
    public var images: [MarriottImageSource]
    public var roomTypeDetails: [RoomTypeDetail]

    public init(id: String, name: String? = nil, description: String? = nil, categoryCode: String? = nil, roomTypeCode: String? = nil, images: [MarriottImageSource], roomTypeDetails: [RoomTypeDetail] = []) {
        self.id = id
        self.name = name
        self.description = description
        self.categoryCode = categoryCode
        self.roomTypeCode = roomTypeCode
        self.images = images
        self.roomTypeDetails = roomTypeDetails
    }
}

public enum AwardRequestStatus: String {
    case requested = "requested"     // Request submitted, awaiting processing
    case pending = "pending"          // Being processed
    case guaranteed = "guaranteed"    // Upgrade confirmed (called "guaranteed" in global)
    case denied = "denied"            // Request denied
    case cancelled = "cancelled"      // Request cancelled by user
    case removed = "removed"          // Request removed by system
    case unknown

    public init(code: String) {
        self = AwardRequestStatus(rawValue: code.lowercased()) ?? .unknown
    }
}


extension Awards {

    public var hasActiveRequest: Bool {
        guard let request else { return false }
        switch request.status {
        case .requested, .pending, .guaranteed:
            return true
        default:
            return false
        }
    }

    /// 是否可以创建新的升级请求
    public func canRequestAwardUpgrades(numberOfRooms: Int?) -> Bool {
        guard isEligible else { return false }
        guard numberOfRooms == 1 else { return false }
        guard !hasActiveRequest else { return false }
        guard !options.isEmpty else { return false }
        return true
    }

    /// 是否可以编辑现有请求（status 为 requested 或 pending 时可以编辑）
    public var canEditRequest: Bool {
        guard let request else { return false }
        switch request.status {
        case .requested, .pending:
            return true
        default:
            return false
        }
    }

    /// NUA 截止时间：入住前一天下午2点（基于酒店时区）
    private static let nuaCutoffHour = 14

    public static func awardRequestDeadline(
        arrivalDate: Date,
        propertyTimeZone: TimeZone
    ) -> Date {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = propertyTimeZone
        guard let dayBefore = calendar.date(byAdding: .day, value: -1, to: arrivalDate),
              let startOfDay = calendar.dateInterval(of: .day, for: dayBefore)?.start,
              let deadline = calendar.date(byAdding: .hour, value: nuaCutoffHour, to: startOfDay) else {
            return .now
        }
        return deadline
    }

    /// 判断是否已过 NUA 截止时间
    public static func isPastAwardRequestDeadline(
        arrivalDate: Date,
        propertyTimeZone: TimeZone
    ) -> Bool {
        Date.now >= awardRequestDeadline(arrivalDate: arrivalDate, propertyTimeZone: propertyTimeZone)
    }
}
