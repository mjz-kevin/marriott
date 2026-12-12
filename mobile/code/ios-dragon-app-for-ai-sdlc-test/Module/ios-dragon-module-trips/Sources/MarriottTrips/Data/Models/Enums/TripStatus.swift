//
//  TripStatus.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/30/25.
//

import UXL

extension Trip {
    enum CheckInStatus {
        case none
        case eligible
        case checkedInMobile
        case checkedInHouse
    }
    
    enum CheckOutStatus {
        case none
        case eligible
        case checkedOut
    }
    
//    enum TripStatus: Comparable {
//        /// `ACTIVE` `nil` _
//        //    case future
//        /// `ACTIVE` `PRE_ARRIVAL` `NONE`
//        case preArrival
//        /// `ACTIVE` `PRE_ARRIVAL` `CHECK_IN_ELIGIBLE`
//        case checkInEligible
//        /// `ACTIVE` `PRE_ARRIVAL` `CHECK_IN_MODIFIABLE`
//        case checkedInMobile
//        /// `ACTIVE` `CHECKED_IN_HOUSE` `NONE`
//        case inStay
//        /// `ACTIVE` `CHECKED_IN_HOUSE` `CHECK_OUT_ELIGIBLE`
//        case checkOutEligible
//        /// `ACTIVE` `CHECKED_OUT` `NONE`
//        case checkedOut
//        /// `FULFILLED` _ _
//        case fulfilled
//        /// `CANCELLED` _ _
//        case cancelled
//        case unknown
//        
//    }
}
