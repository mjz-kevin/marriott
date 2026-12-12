//
//  AnalyticsLoggingService.swift
//  Common
//
//  Created by Alan Downs on 10/28/25.
//

import Foundation

/// Default analytics service implementation; logs the event data.
public class AnalyticsLoggingService: AnalyticsProvider {
    
    public init() {}
    
    public func track(event: AnalyticsEvent) {
        
        switch event.type {
        case .state:
            print("analytics logging: type - screen tracked")
        case .action:
            print("analytics logging: type - event tracked")
        @unknown default:
            break
        }
        
        if let propertyData = event.properties {
            print("properties: \n \(propertyData.description)")
        }
    }
}
