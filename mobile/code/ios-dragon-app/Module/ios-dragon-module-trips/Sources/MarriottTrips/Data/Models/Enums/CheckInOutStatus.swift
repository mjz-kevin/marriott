//
//  CheckInOutStatus.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/14/25.
//

import Foundation

enum CheckInStatus: Comparable {
    case none
    case eligible
    case checkedInMobile
    case checkedInHouse
}

enum CheckOutStatus: Comparable {
    case none
    case eligible
    case checkedOut
}
