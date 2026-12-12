//
//  MMKCredentialStorage.swift
//  Marriott
//
//  Created by Stephen Cartwright on 7/31/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation

// swiftlint:disable private_over_fileprivate

// Going forward, we are deleting all UserDefaults usage w.r.t the device ID concerning the MK.
// All usage of device ID goes through the MRTKeyManager, but there may be
// users who still have credentials stored this way. If so, remove all.
fileprivate struct MMKCredentialStorage
{
    let legacyKey: String
    let currentKey: String
    
    // swiftlint:disable unneeded_synthesized_initializer
    init(legacyKey: String, currentKey: String)
    {
        self.legacyKey = legacyKey
        self.currentKey = currentKey
    }
    // swiftlint:enable unneeded_synthesized_initializer

    private func isDeviceLegacyRegistered() -> Bool {
        UserDefaults.standard.bool(forKey: legacyKey)
    }
    
    private func isDeviceRegistered() -> Bool {
        UserDefaults.standard.bool(forKey: currentKey)
    }
    
    private func hasLegacyKey() -> Bool {
        return checkLegacyKey() != nil
    }
    
    private func hasCurrentKey() -> Bool {
        return checkCurrentKey() != nil
    }

    private func removeLegacyKey() -> Bool {
        UserDefaults.standard.removeObject(forKey: legacyKey)
        return !isDeviceLegacyRegistered()
    }
    
    private func removeCurrentKey() -> Bool {
        UserDefaults.standard.removeObject(forKey: currentKey)
        return !isDeviceRegistered()
    }
    
    private func checkLegacyKey() -> Any?
    {
        UserDefaults.standard.object(forKey: legacyKey)
    }
    
    private func checkCurrentKey() -> Any?
    {
        UserDefaults.standard.object(forKey: currentKey)
    }
    
    // Remove all legacy keys & current keys
    func sync() -> Bool
    {
        var success = true
        
        if hasLegacyKey() {
            success = success && removeLegacyKey()
        }
        if hasCurrentKey() {
            success = success && removeCurrentKey()
        }
        
        return success
    }
}

struct OnityMKCredentialStorage
{
    static let onityRegisteredLegacyKey = "OnityRegistered"
    static let onityRegisteredId = "OnityRegisteredId"
    
    private let storage = MMKCredentialStorage(legacyKey: Self.onityRegisteredLegacyKey,
                                               currentKey: Self.onityRegisteredId)
    
    init() {
        let success = storage.sync()
        MRTMKDebugMessageHub.log(.onity, nil, "Onity user default credentials have \(success ? "" : "not") been removed.")
    }
}

struct VingMKCredentialStorage
{
    static let vingRegisteredLegacyKey = "VingRegistered"
    static let vingRegisteredId = "VingRegisteredId"
    
    private let storage = MMKCredentialStorage(legacyKey: Self.vingRegisteredLegacyKey,
                                               currentKey: Self.vingRegisteredId)
    
    init() {
        let success = storage.sync()
        MRTMKDebugMessageHub.log(.ving, nil, "Ving user default credentials have \(success ? "" : "not") been removed.")
    }
}

struct SaflokMKCredentialStorage
{
    static let saflokRegisteredLegacyKey = "KabaRegisteredId"
    static let saflokRegisteredId = "SaflokRegisteredId"
    
    private let storage = MMKCredentialStorage(legacyKey: Self.saflokRegisteredLegacyKey,
                                               currentKey: Self.saflokRegisteredId)
    
    init() {
        let success = storage.sync()
        MRTMKDebugMessageHub.log(.saflok, nil, "Saflok user default credentials have \(success ? "" : "not") been removed.")
    }
}
