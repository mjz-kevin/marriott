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
        guard let phoneNumber = appConfig.phoneNumber(for: type, locale: locale),
              let url = PhoneNumberFormatter.telURL(phoneNumber) else { return }
        UIApplication.shared.open(url)
    }
    
    static func log(_ message: String, _ level: OSLogType = .debug) {
        logger.log(level: level, "\(message)")
    }
}
