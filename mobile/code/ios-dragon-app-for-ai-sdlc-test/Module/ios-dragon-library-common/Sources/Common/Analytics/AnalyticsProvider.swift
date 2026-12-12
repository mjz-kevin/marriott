//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/28/25.
//

import Foundation

/// Analytics service interface
public protocol AnalyticsProvider {
    func track(event: AnalyticsEvent)
}
