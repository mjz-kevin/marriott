//
//  MbopInfoEnvironment.swift
//  CommonData
//
//  Created by Ethan on 2026/2/4.
//

import Foundation
import SwiftUI
import CommonData

@Observable
public final class MbopInfoEnvironment {
    public var mbopInfo: (title: String, clusterCode: String)? {
        if let offer, let clusterCode = offer.clusterCode {
            return (offer.title, clusterCode)
        }
        return nil
    }
    public var offer: Offer?
    
    public var isMBOPFlow: Bool { offer != nil }
    
    public init() {}
}


extension Offer {
    public func dateValidation(checkInDate: Date, checkOutDate: Date) -> String? {
        let calendar = Calendar.current
        let checkIn = calendar.startOfDay(for: checkInDate)
        let checkOut = calendar.startOfDay(for: checkOutDate)
        let stayStart = calendar.startOfDay(for: stayStartDate)
        let stayEnd = calendar.startOfDay(for: stayEndDate)

        if checkIn < stayStart ||
            checkOut > stayEnd ||
            (Date.daysBetweenDates(start: checkIn, end: checkOut) ?? 0) < minimumStay {
            
            let dateFormateString = "yyyy年MM月dd日"
            
            let stayStartDateString = stayStartDate.string(format: .general, dateFormat: dateFormateString)
            let stayEndDateString = stayEndDate.string(format: .general, dateFormat: dateFormateString)
            
            // TODO: Ethan Localization
            return "要预订此优惠，请在\(stayStartDateString)至\(stayEndDateString)之间至少选择\(minimumStay)晚。"
        }
        
        return nil
    }
}


public extension EnvironmentValues {
    
    @Entry var mbopInfoEnvironment: MbopInfoEnvironment = MbopInfoEnvironment()
}
