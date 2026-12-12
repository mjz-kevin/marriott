//
//  BaseFoundation.swift
//  Common
//
//  Created by mai092 on 2025/11/6.
//

import Foundation

public enum BaseFoundation { }

public extension BaseFoundation {
    // Use MRTVendorIdentifier here for compatibility with BaseFoundationObjC
    private static let MRTVendorIDKey = "MRTVendorIdentifierKey"
    static var deviceIdentifier: String {
        guard let identifier = UserDefaults.standard.string(forKey: Self.MRTVendorIDKey) else {
            let deviceUUID = UUID().uuidString
            UserDefaults.standard.set(deviceUUID, forKey: Self.MRTVendorIDKey)
            UserDefaults.standard.synchronize()
            return deviceUUID
        }
        return identifier
    }
}
