//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 3/3/25.
//

import Foundation

public extension PropertyData {
    /// Gregorian calendar with the local timezone for the property set
    var localizedCalendar: Calendar? {
        guard let timezone else { return nil }
        
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timezone
        
        return calendar
    }
    
    /// Timezone local to the property, based off parsing gmtOffset value
    var timezone: TimeZone? {
        // regex search for "-08:00" offset
//        let search = /(?<hour>^[+-]\d{2}):(?<minute>\d{2})/
//        guard let result = try? search.wholeMatch(in: gmtOffset),
//              let hours = Int(String(result.hour)),
//              let minutes = Int(String(result.minute)) else {
//            return nil
//        }
//        
//        let hoursInSeconds = hours * 60 * 60
//        let minutesInSeconds = minutes * 60
//        
//        return TimeZone(secondsFromGMT: hoursInSeconds + minutesInSeconds)
        guard let gmtOffset else { return nil }
        return TimeZone(identifier: "GMT\(gmtOffset)")
    }
}
