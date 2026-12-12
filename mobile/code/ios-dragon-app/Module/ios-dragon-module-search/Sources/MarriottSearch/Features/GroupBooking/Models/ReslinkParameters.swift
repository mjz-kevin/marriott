//
//  ReslinkParameters.swift
//  MarriottSearch
//
//  Created by layne on 2026/9/16.
//

import Foundation
import Common

struct ReslinkParameters: Equatable, Sendable {
    enum ReslinkType: String, Equatable, Sendable {
        case group = "GRP"
        case corporate = "CORP"

        init?(rawValue: String?) {
            guard let rawValue else { return nil }
            switch rawValue.uppercased() {
            case Self.group.rawValue:
                self = .group
            case Self.corporate.rawValue:
                self = .corporate
            default:
                return nil
            }
        }
    }

    let eventId: String
    let reslinkType: ReslinkType

    init(eventId: String, reslinkType: ReslinkType) {
        self.eventId = eventId
        self.reslinkType = reslinkType
    }

    // eg.: marriottcn://mobile?app=resvlink&id=1768891904119&key=GRP
    init?(with url: URL) {
        let query = url.lowercasedQueryParameters
        guard query["app"] == "resvlink",
              let eventId = query["id"],
              let reslinkType = ReslinkType(rawValue: query["key"])
        else { return nil }

        self.eventId = eventId
        self.reslinkType = reslinkType
    }
}
