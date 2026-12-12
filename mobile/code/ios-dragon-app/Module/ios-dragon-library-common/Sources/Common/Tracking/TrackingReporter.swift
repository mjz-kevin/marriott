//
//  TrackingReporter.swift
//  Common
//
//  Created by Tao on 2026/6/1.
//  

import Foundation
import SwiftUI
import QTCommon
import AppTrackingTransparency

public enum TrackingAttributesKey {
    public static let pageName = "page_name"
    public static let eventCode = "event_code"
    
    public static let memberTier = "member_tier"
    public static let altCustomerId = "altcustomer_id"
    
    public static let qtUserId = "qt_user_id"
    public static let memberLevel = "member_level"
    
    public static let campaignCode = "campaign_code"
    public static let campaignName = "campaign_name"
    
    static let utm_source = "utm_source"
    static let utm_medium = "utm_medium"
    static let utm_campaign = "utm_campaign"
    static let utm_term = "utm_term"
    static let utm_content = "utm_content"
}

public protocol TrackingProvider: Sendable {
    func track(_ event: String, pageName: String?, attributes: TrackingAttributes, file: String, function: String, line: UInt)

    func enterPage(_ pageName: String, file: String, function: String, line: UInt)

    func exitPage(_ pageName: String, attributes: TrackingAttributes, file: String, function: String, line: UInt)
    
    func configGlobalAttributes(_ attributes: TrackingAttributes)
    
    func clearGlobalAttributes(_ keys: [AnyHashable])
    
    func profileSignIn(_ altCustomerId: String, attributes: TrackingAttributes, file: String, function: String, line: UInt)
    
    func profileSignOff(file: String, function: String, line: UInt)
    
    func extracGlobalAttributes(from params: TrackingAttributes)

    func setLatitude(_ latitude: Double, longitude: Double)
}
