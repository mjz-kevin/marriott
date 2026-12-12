//
//  MMKKey.swift
//  MRTLock
//
//  Created by Kuba Szulaczkowski on 7/28/23.
//  Copyright © 2023 Marriott. All rights reserved.
//

import Foundation

public final class MMKKey: NSSecureCoding {
    public static var supportsSecureCoding = true

    var vendorKeyObject: AnyObject
    var name: String
    var issued: Date?
    var expiration: Date?

    public enum CodingKeys: String {
        case vendorKeyObject
        case name
        case issued
        case expiration
    }

    init(vendorKeyObject: AnyObject, name: String, issued: Date? = nil, expiration: Date? = nil) {
        self.vendorKeyObject = vendorKeyObject
        self.name = name
        self.issued = issued
        self.expiration = expiration
    }

    // MARK: - NSSecureCoding

    public func encode(with coder: NSCoder) {
        coder.encode(vendorKeyObject, forKey: CodingKeys.vendorKeyObject.rawValue)
        coder.encode(name as NSString, forKey: CodingKeys.name.rawValue)
        coder.encode(issued, forKey: CodingKeys.issued.rawValue)
        coder.encode(expiration, forKey: CodingKeys.expiration.rawValue)
    }

    public required init?(coder: NSCoder) {
        vendorKeyObject = coder.decodeObject(of: [MobileKeysKey.self, TRDevice.self, LegicMobileSdk.NeonFile.self, NSString.self], forKey: CodingKeys.vendorKeyObject.rawValue) as AnyObject
        guard let decodedName = coder.decodeObject(of: [NSString.self], forKey: CodingKeys.name.rawValue) as? String else {
            return nil
        }
        name = decodedName
        issued = coder.decodeObject(of: [NSDate.self], forKey: CodingKeys.issued.rawValue) as? Date
        expiration = coder.decodeObject(of: [NSDate.self], forKey: CodingKeys.expiration.rawValue) as? Date
    }
}
