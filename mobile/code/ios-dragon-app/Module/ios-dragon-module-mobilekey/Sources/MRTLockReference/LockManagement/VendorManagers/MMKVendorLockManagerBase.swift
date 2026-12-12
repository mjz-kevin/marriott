//
//  MMKVendorLockManagerBase.swift
//  MRTLockApp
//
//  Created by Adam Jones on 2/26/15.
//  Swifted by Rod Spears on 7/28/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation

public extension Optional where Wrapped == Date {
    static func < (lhs: Self, rhs: Self) -> Bool {
        guard let lhs, let rhs else { return false }
        return lhs < rhs
    }

    static func == (lhs: Self, rhs: Self) -> Bool {
        if lhs == nil && rhs == nil { return true }
        guard let lhs, let rhs else { return false }
        return lhs == rhs
    }
}

public extension NSError
{
    class func vendorError(_ domain: NSErrorDomain, code: Int, userInfo: [String: Any]? = nil) -> NSError {
        NSError(domain: domain as String, code: code, userInfo: userInfo)
    }
    class func operationError(_ vendorType: MRTLockVendorType, errorCode: Int, additionalData: [String: Any]? = nil) -> NSError {

        var userInfo: [String: Any] = [
            NSDebugDescriptionErrorKey: MMKKeyConstants.errorDescription(errorCode),
            "Vendor": MRTKeyConstants.string(from: vendorType) ?? "?"
        ]
        if let additionalData {
            userInfo.merge(additionalData) { (first, _) in first }
        }
        return NSError(domain: MMKLockErrorOperationalDomain as String, code: errorCode, userInfo: userInfo)
    }
}

/**
 * The base class for all vendor lock managers.  This class defines that interface that all vendor lock managers should
 * implement, as defined by the @see MMKVendorLockManagerProtocol.
 *
 * @see MMKVendorLockManagerProtocol for a description of properties and methods of this base class.
 */
@objcMembers
class MMKVendorLockManagerBase: NSObject, MHRVendorLockManagerProtocol
{
    var hasStarted: Bool = false
    var vendorLockType: MRTLockVendorType = .none
    weak var vendorLockDelegate: MHRVendorLockDelegate!
    var openDoorFailureCode: MHROpenDoorFailureCode = .failed

    private let mpgIssuedDateKey = "MPG Issued Date"
    private let latestKeyIssuedDateKey = "Latest Key Issued Date"

    private var mobileKeysArray: [MHRKey] = []

    // Protocol Vars
    var deviceId: String = ""
    var handshakeToken: String = ""
    var hostConfirmationCode: String = ""
    var hostPropertyCode: String = ""
    var timestampIssued: Date?
    var openingDevice: MHROpeningDevice = .phone


    // The `mobileKeysArray` is the actual data array. This is simply a convenience
    // `array`. Never use it in this base class.
    var mobileKeys: [MHRKey] {
        set {
            mobileKeysArray = newValue
            archiveKeys()
        }
        get {
            return retrieveMobileKeys()
        }
    }

    var openDoorFailure: MMKOpenDoorFailureCode = .unknown

    private var timerStack: [MRTLockVendorRequestTimer] = []

    init(vendorLockType: MRTLockVendorType) {
        self.vendorLockType = vendorLockType
    }

    func sdkVersion() -> String {
        fatalError("Not implemented")
    }

    // MARK: - Unlock Attempts & Failure Tracking

    /*********************************************************************************************
     *********************************************************************************************
     ***
     *** Unlock Attempts:
     *** getUnlockAttemptFailureWithIncrement - incremement unlock attempts for the current reservation
     *** resetUnlockAttempts - reset the unlock failure counter
     ***
     *** For the unsuccessful unlocks that are deemed potentially malicious, we need to incremement
     *** a counter for the reservation.  This will lock any future unlock attempts for the device
     *** and reservation.  This should be expanded in the future to stop someone from using different
     *** devices to repeatedly attempt unlocking but that will have to be coordinated with MCP.
     ***
     *********************************************************************************************
     ********************************************************************************************/
    func getUnlockAttemptFailures(withIncrement shouldIncrement: Bool) -> Int {
        0 // default implementation
    }

    func resetUnlockAttempts() {
        // default implementation
    }

    // MMKVendorLockManangerProtocol required methods
    func start() {
        fatalError("Not implemented")
    }

    func stop() {
        fatalError("Not implemented")
    }

    func populateMobileKeys(completion: ((Bool) -> Void)!) {
        fatalError("Not implemented")
    }

    func deactivateAndRemoveKeys() {
        mobileKeysArray.removeAll()
    }

    func openDoor(withReservationNumber confirmationNumber: String!,
                  issuedDate: Date!,
                  openingDevice: MHROpeningDevice,
                  withCompletionBlock completionBlock: MHRVendorOpenDoorCompletionHandler!) {
        fatalError("Not implemented")
    }

    func stopOpenDoor() {
        fatalError("Not implemented")
    }

    func unregisterDevice() {
        fatalError("Not implemented")
    }

    func canRequestMobileKeys() -> Bool {
        return false
    }

    func translateFromVendorError(vendorCode: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode {
        fatalError("Not implemented")
    }

    func deviceRegisteredId() -> String? {
        fatalError("Not implemented")
    }

    func isEndpointSetupComplete() -> Bool {
        fatalError("Not implemented")
    }

    func keyMetadata() -> [Any] {
        [] // default implementation
    }

    func deactivateKeys() {
        // default implementation
    }

    func logKeys(_ keys: [MHRKey]!, description: String!) {
        // default. subclass should override if required.
        MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "Description: %@", description)

        for key in keys
        {
            MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "Available Key: %@", key.name)
        }
    }

    // MARK: - Accessors

    private func archiveKeys()
    {
        MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "Attempting to archive %ld keys to disk...", mobileKeysArray.count)
        
        if mobileKeysArray.isEmpty {
            MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "No keys to archive", mobileKeysArray.count)
            return
        }

        logMobileKey(mobileKeysArray)

        // archive the array of keys
        do
        {
            let data = try NSKeyedArchiver.archivedData(withRootObject: mobileKeysArray as NSArray, requiringSecureCoding: false)
            UserDefaults.standard.set(data, forKey: userDefaultStorage())
            UserDefaults.standard.synchronize()
        } catch {
            MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), error, "Error archiving keys")
        }
    }

    func retrieveMobileKeys() -> [MHRKey]
    {
        guard mobileKeysArray.isEmpty else {
            return mobileKeysArray
        }

        MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "Requesting keys from disk archive...")
        guard let data = UserDefaults.standard.object(forKey: userDefaultStorage()) as? Data else
        {
            MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "No key data found.")
            return []
        }

        do
        {
            let unarchiver = try NSKeyedUnarchiver(forReadingFrom: data)
            unarchiver.requiresSecureCoding = false
            let keysArray = try unarchiver.decodeTopLevelObject(of: NSArray.self, forKey: NSKeyedArchiveRootObjectKey)
            if keysArray != nil
            {
                var array: [MHRKey] = []
                // swiftlint:disable:next force_unwrapping
                for case let key as MHRKey in keysArray! {
                    array.append(key)
                }
                logMobileKey(array)
                mobileKeysArray = array
                return array
            }
            else {
                let error = NSError.operationError(self.vendorLockType, errorCode: 99, additionalData: [NSLocalizedFailureReasonErrorKey: "No keys unarchived"])
                MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), error, "Error unarchiving keys")
            }
        } catch {
            MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), error, "Error unarchiving keys")
        }
        
        return []
    }

    func logMobileKey(_ keys: [MHRKey])
    {
        if keys.isEmpty {
            MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "No keys found for vendor")
            return
        }

        var dictCounts: [String: Int] = [:]
        for key in keys {
            let count = dictCounts[key.name] ?? 0
            dictCounts[key.name] = count + 1
         }

        var accum = ""
        for (name, value) in dictCounts {
            let nameStr = String(format: "%lu for conf# %@", value, name)
            accum += (accum.isEmpty ? "" : ",") + "\(nameStr)"
         }
        accum += "."

        MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "Total keys found %lu. %@", keys.count, accum)
    }

    func userDefaultStorage() -> String! {
        "Not implemented"
    }

    func mostRecentKeyMatching(confirmationNumber: String?, issuedDate: Date?) -> Result<MHRKey, NSError>
    {
        let mostRecentKeys: [MHRKey] = mostRecentKeysMatching(confirmationNumber: confirmationNumber)
        if mostRecentKeys.isEmpty
        {
            var confirmationDictionary = [String: Any]()
            if let confirmationNumber {
                confirmationDictionary = ["Confirmation Number": confirmationNumber]
            } else {
                MRTMKDebugMessageHub.log(MMKLockVendorType(vendorLockType), nil, "No confirmation number for download verification")
            }
            let code = MMKErrorCodex.asInt(.downloadVerificationConfirmationNumberFailed)
            let opError = NSError.operationError(vendorLockType,
                                                 errorCode: code,
                                                 additionalData: confirmationDictionary)
            return .failure(opError)
        }

        // All mostRecentKeys have the same timeIssued
        guard let firstKey = mostRecentKeys.first,
              let keyTimeIssued = firstKey.timeIssued,
              let issuedDate,
              keyTimeIssued == issuedDate else
        {
            var dateDictionary = [String: Any]()
            if let issuedDate {
                dateDictionary[mpgIssuedDateKey] = issuedDate
            }
            if let firstKey = mostRecentKeys.first, let timeIssued = firstKey.timeIssued {
                dateDictionary[latestKeyIssuedDateKey] = timeIssued
            }
            let code = MMKErrorCodex.asInt(.downloadVerificationTimestampFailed)
            let opError = NSError.operationError(vendorLockType,
                                                 errorCode: code,
                                                 additionalData: dateDictionary)
            return .failure(opError)
        }
        return .success(firstKey)
    }

    func mostRecentKeysMatching(confirmationNumber: String?) -> [MHRKey]
    {
        guard let confirmationNumber else { return [] }

        let keysMatchingConfirmationNumber = allKeysMatching(confirmationNumber: confirmationNumber)
        guard keysMatchingConfirmationNumber.isEmpty == false else {
            return []
        }

        let latestIssueKey = keysMatchingConfirmationNumber.max { $0.timeIssued < $1.timeIssued }
        guard let latestIssueKey, latestIssueKey.timeIssued != nil else {
            return []
        }
        return keysMatchingConfirmationNumber.filter { $0.timeIssued == latestIssueKey.timeIssued }
    }

    func allKeysMatching(confirmationNumber: String?) -> [MHRKey]
    {
        guard let confirmationNumber else { return [] }
        
        if mobileKeysArray.isEmpty {
            _ = retrieveMobileKeys() // Well, this returns an array and also sets the mobileKeysArray.. so..
        }
        
        return mobileKeysArray.filter { $0.name.hasPrefix(confirmationNumber) }
    }

    func wrap(vendorError: NSError) -> NSError
    {
        let errorCode = translateFromVendorError(vendorCode: vendorError.code)
        return NSError.vendorError(MMKLockErrorVendorDomain as NSString,
                                   code: errorCode.rawValue,
                                   userInfo: [
                                    NSDebugDescriptionErrorKey: MMKKeyConstants.errorDescription(errorCode),
                                    NSUnderlyingErrorKey: vendorError
                                   ])
    }

    func wrap(vendorError: NSError, additionalData: [String: Any]) -> Error
    {
        let error = wrap(vendorError: vendorError)
        let userInfo = error.userInfo as? NSMutableDictionary
        userInfo?.addEntries(from: additionalData)
        return NSError.vendorError(error.domain as NSString,
                                   code: error.code,
                                   userInfo: userInfo as? [String: Any]) as Error
    }

    // MARK: - Device Registration

    func registerDevice(_ deviceId: Any!, passingUserInfo userInfo: [AnyHashable: Any]! = [:]) {
        // default implementation
    }

    // MARK: - Device Verification

    func keyIssuedTimestamp(forConfirmationNumber confirmationNumber: String!) -> Date!
    {
        return allKeysMatching(confirmationNumber: confirmationNumber).first?.timeIssued
    }

    func keyExpirationTimestamp(forConfirmationNumber confirmationNumber: String!) -> Date!
    {
        return allKeysMatching(confirmationNumber: confirmationNumber).first?.timeExpiration
    }

    /// This will only return true on success never false
    func verifyKey(withReservationNumber confirmationNumber: String!, issuedDate: Date!) throws
    {
        let result = mostRecentKeyMatching(confirmationNumber: confirmationNumber, issuedDate: issuedDate)
        switch result {
        case .success:
            return
        case .failure(let error):
            throw error
        }
    }

    // MARK: - Stop Watch methods
    func trackLock(_ request: MRTKeyLockVendorRequest)
    {
        let execTimer = MRTLockVendorRequestTimer()
        execTimer.request = request
        execTimer.start()
        self.timerStack.append(execTimer)
    }

    func finalizeLock(_ request: MRTKeyLockVendorRequest) -> MRTLockVendorRequestTimer?
    {
        // Find first timer matching request
        let index = timerStack.firstIndex { $0.request == request }
        guard let index else { return nil }
        let timer = timerStack[index]
        timerStack[index].stop()
        timerStack.remove(at: index)
        return timer
    }
}

// Move elsewhere possibly?
extension MRTMKDebugMessageHub
{
    public static func log(file: StaticString = #file,
                           function: StaticString = #function,
                           line: UInt = #line,
                           _ vendor: MMKLockVendorType,
                           _ error: Error?,
                           _ frmt: String,
                           _ args: CVarArg...
                        )
    {
        // All args have to be descendents of NSObjects if given
        // Notification -> NSNotification
        // Date -> NSDate
        // ...
        
        let nonNSObject = args.first(where: { arg in
            ((arg as? NSObject) == nil) // Arg is *not* an NSObject
        })
        
        var adjustedError: NSError? = error as? NSError
        if let error,
            !(error as NSError).responds(to: NSSelectorFromString("domain"))
            || !(error as NSError).responds(to: NSSelectorFromString("code"))
        {
            adjustedError = NSError(domain: MMKLockErrorVendorDomain as String,
                                    code: -10_000,
                                    userInfo: [NSDebugDescriptionErrorKey: "This is a weird error that's not actually an NSError; Actual type: \(type(of: error))"]
                                    )
        }
        
        guard nonNSObject == nil, // Guard that we have all NSObjects here
              let vendorType = MRTLockVendorType(rawValue: vendor.rawValue)
        else {
            return
        }
        
        let location = "\(file):\(function):\(line)"
        let formattedStr = String(format: "[Swift] \(frmt)", args)
        Self.saveAndLog(vendorType, error: adjustedError, location: location, message: formattedStr)
    }
}
