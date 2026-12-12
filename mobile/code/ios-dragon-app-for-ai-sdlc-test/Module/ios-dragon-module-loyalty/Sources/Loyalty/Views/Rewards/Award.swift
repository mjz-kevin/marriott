//
//  Award.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/19/25.
//
import Foundation
import Common
import CommonUI


enum AwardType: Codable {
    case freeNightAward
    case nightlyUpgrade
    
    var icon: Icon {
        switch self {
        case .freeNightAward:
            return .loyalty(type: .free_night_certificates)
        case .nightlyUpgrade:
            return .loyalty(type: .suite_night_awards)
        }
    }
}

struct Award: Identifiable {
    static let expiringSoonDayWindow = 90

    var id = UUID()
    
    var type: AwardType
    var name: String
    var expires: Date
    var count: Int
    
    var icon: Icon { type.icon }

    var isExpired: Bool {
        expires.startOfDay < Date().startOfDay
    }

    var isExpiringSoon: Bool {
        expires.isExpiringWithin(days: Self.expiringSoonDayWindow)
    }
}

extension Award: Samplable {
    static var sample: Award { .init(type: .freeNightAward, name: "Premier Free Night Award - 35K", expires: Date().addingTimeInterval(7200 * 24 * 7), count: 1)}
}
