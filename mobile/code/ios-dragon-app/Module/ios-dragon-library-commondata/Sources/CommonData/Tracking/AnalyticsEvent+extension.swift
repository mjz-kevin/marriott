//
//  AnalyticsEvent+extension.swift
//  CommonData
//
//  Created by Ethan on 2026/1/14.
//

import Common
import CommonData

public enum DynamicContentType {
    case load, click
}

public extension AnalyticsEvent {
    
    func dynamicContent(lane: String, tracking: Tracking?, position: Int, type: DynamicContentType) -> [AnalyticsIdentifier: any Codable] {
        [AnalyticsIdentifier.AAnalyticsDynamiccontent: [lane,
                                                        "type=\(tracking?.analyticsCategory ?? "")",
                                                        "msg=\(tracking?.analyticsName ?? "")",
                                                        "tag=\(tracking?.metaTags ?? "")", "pn=\(position)"].joined(separator: ",")].also {
                switch type {
                case .load:
                    $0[.AAnalyticsMboxMsgLoad] = "1"
                case .click:
                    $0[.AAnalyticsMboxMsgClick] = "1"
                }
            }
    }
}
