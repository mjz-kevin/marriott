//
//  Tracking.swift
//  Common
//
//  Created by Ethan on 2026/4/29.
//

public struct Tracking: Codable, Sendable {
    
    public let analyticsName: String?
    public let analyticsCategory: String?
    public let metaTags: String?
    
    public init(analyticsName: String?, analyticsCategory: String?, metaTags: String?) {
        self.analyticsName = analyticsName
        self.analyticsCategory = analyticsCategory
        self.metaTags = metaTags
    }
}
