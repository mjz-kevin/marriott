//
//  CheckInManifest.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/30/25.
//

import Foundation

struct CheckInManifest: Hashable {
    var arrivalTime: LocalTime
    var checkoutTime: LocalTime?
    var useMobileKey: Bool
    var housekeeping: Stay.HousekeepingInfo.Option
    var parking: Stay.ParkingInfo.Option
    var currency: Stay.CurrencyInfo.Option
//    var useLocalCurrency: Bool
    
    init(arrivalTime: LocalTime, checkoutTime: LocalTime?, useMobileKey: Bool, housekeeping: Stay.HousekeepingInfo.Option, parking: Stay.ParkingInfo.Option, currency: Stay.CurrencyInfo.Option) {
        self.arrivalTime = arrivalTime
        self.checkoutTime = checkoutTime
        self.useMobileKey = useMobileKey
        self.housekeeping = housekeeping
        self.parking = parking
//        self.useLocalCurrency = useLocalCurrency
        self.currency = currency
    }
    
    func hash(into hasher: inout Hasher) {
        hasher.combine(arrivalTime)
        hasher.combine(checkoutTime)
        hasher.combine(useMobileKey)
        hasher.combine(housekeeping)
        hasher.combine(parking.code)
//        hasher.combine(useLocalCurrency)
        hasher.combine(currency.code)
    }
}
