//
//  AnalyticsTrackerKey.swift
//  Common
//
//  Created by Alan Downs on 10/28/25.
//


import SwiftUI

public extension EnvironmentValues {
    @Entry var analytics: AnalyticsProvider = AnalyticsLoggingService()
}
