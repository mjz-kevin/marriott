//
//  Logger.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/10/25.
//

import OSLog

public extension Logger {
    private static let subsystem = #bundle.bundleIdentifier ?? "com.marriott.marriottmobilekey"
    
    static let mobileKey = Logger(subsystem: subsystem, category: "MobileKey")
    
}

