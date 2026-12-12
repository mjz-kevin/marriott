//
//  MMKVendorLockDeviceState.swift
//  Marriott
//
//  Created by rwalker on 2/24/16.
//  Swifted by Rod Spears on 7/28/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation

public enum MMKVendorLockDeviceState: Int {
    case ready
    case failedToInitialize
    case requiresRegistration
    case successfullyRegistered
    case failedRegistration
    case requestingKeyCard
    case receivedKeyCard
    case failedToReceiveKeyCard
    case failedVerificationToReceiveKeyCard
    case presentingKeyCard
    case presentingKeyCardToLock
    case presentationOfKeyCardTerminated
    case keyCardReleasedLock
    case keyCardFailedToReleaseLock
    case failedToPresentKeyCard
    case hasNotEnabledLocationServices
    case hasNotEnabledBLE
    case successfullyUnregistered
    case failedUnregistration
}

public protocol MMKVendorLockDelegate: AnyObject {

    func vendorLockManager(_ lockManager: AnyObject, changedTo: MMKVendorLockDeviceState, _ info: [String: Any]?, _ error: NSError?)
}
