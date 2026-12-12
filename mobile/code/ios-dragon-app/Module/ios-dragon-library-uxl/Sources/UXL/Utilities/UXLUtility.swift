//
//  UXLUtility.swift
//  UXL
//
//  Created by iwang632 on 2025/11/4.
//

import Common
import Foundation
import UIKit
import os

struct UXLUtility {
    private static let logger: Logger = Logger(subsystem: "uxl", category: "framework")
    
    @MainActor
    static func call(with appConfig: AppConfiguration, type: AppPhoneNumberType, locale: String?) {
        if let phoneNumber: String = appConfig.phoneNumber(for: type, locale: locale) {
            UIApplication.openPhone(phoneNumber)
        }
    }
    
    static func log(_ message: String, _ level: OSLogType = .debug) {
        logger.log(level: level, "\(message)")
    }
}
