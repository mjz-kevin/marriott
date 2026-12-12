//
//  LateCheckOutRequestStatus.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/14/25.
//

import Foundation
import Common

enum LateCheckOutRequestStatus: Equatable {
    case none
    case requested(lateCheckoutTime: LocalTime)
    case confirmed(lateCheckoutTime: LocalTime)

//    init(from: )
}
