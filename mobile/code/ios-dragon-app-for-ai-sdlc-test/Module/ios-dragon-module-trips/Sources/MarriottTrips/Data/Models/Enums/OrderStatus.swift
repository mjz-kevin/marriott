//
//  OrderStatus.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/14/25.
//

import UXL

enum OrderStatus {
    case active
    case cancelled
    case fulfilled
    case inProgress
    case failed
    case unknown
}

extension OrderStatus: GraphQLEnumMappable {
    typealias Source = TripsUXLGraph.CommerceOrderStatus

    init(from source: Source) {
        switch source {
        case .active: self = .active
        case .cancelled: self = .cancelled
        case .fulfilled: self = .fulfilled
        case .inProgress: self = .inProgress
        case .failed: self = .failed
        }
    }
}
