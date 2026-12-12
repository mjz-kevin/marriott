//
//  MboxParameter.swift
//  MBoxes
//
//  Created by Ethan on 2025/9/2.
//

public extension Mbox {
    
    enum Parameter: String, Sendable {
        
        // Regular segment Tested
        case country
        case region
        
        // Regular segment prepare to test
        case city
        
        // Customer segment Tested
        case memberLevel = "mrt.memberLevel"
        
        // Customer segment prepare to test
        case memberPointsRange = "mrt.memberPointsRange"
        case memberPointsBalance = "mrt.memberPointsBalance"
        case memberNightsNextLevel = "mrt.memberNightsNextLevel"
        case memberRegisteredPromo = "mrt.memberRegisteredPromo"
        case memberLifetimeStays = "mrt.memberLifetimeStays"
        case daysSinceJoining = "mrt.daysSinceJoining"
        case memberCity = "mrt.memberCity"
        case memberCountry = "mrt.memberCountry"
        case memberStateProvince = "mrt.memberStateProvince"
        
        // Customer segment prepare to confirm
        case brandCode = "mrt.brandCode"
        case propertycity = "mrt.propertycity"
        case propertycode = "mrt.propertycode"
        case propertycountry = "mrt.propertycountry"
        case tripstatus = "mrt.tripstatus"
        case daystocheckin = "mrt.daystocheckin"
        case startDate = "mrt.startDate"
        case endDate = "mrt.endDate"
        case startdayofweek = "mrt.startdayofweek"
        case recentlyviewedpropertyCode = "mrt.recentlyviewedproperty-code"
        case recentlyviewedbrandcode = "mrt.recentlyviewedbrandcode"
        
        
        
        case appID = "a.AppID" // Marriott-DEV 10.90.0 (2000)
        case crashEvent = "a.CrashEvent" // only Global iOS is sending "CrashEvent" only
        case dayOfWeek = "a.DayOfWeek"
        case daysSinceFirstUse = "a.DaysSinceFirstUse"
        case daysSinceLastUse = "a.DaysSinceLastUse"
        case deviceName = "a.DeviceName"
        case hourOfDay = "a.HourOfDay"
        case ignoredSessionLength = "a.ignoredSessionLength"
        case launches = "a.Launches"
        case launchEvent = "a.LaunchEvent"
        case locale = "a.locale"
        case osVersion = "a.OSVersion"
        case resolution = "a.Resolution"
        case runMode = "a.RunMode"
        case mboxHost = "mboxHost"
        case appLocale = "mrt.appLocale"
        case iosAppVersion = "mrt.iosAppVersion"
        case isSMB = "mrt.isSMB"
        case memberLevelCode = "mrt.memberLevelCode"
        case previousappid = "previousappid"
        case previousosversion = "previousosversion"
        case systemlocale = "systemlocale"
        
        /// Only for Cobrand
        case altcustID
        case rpcCode
        case offerCode
        case currencyCode
        case ecid = "ECID"
    }
}
