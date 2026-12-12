//
//  MRTVendorLockManagerVing.swift
//  MRTLock
//
//  Created by Kuba Szulaczkowski on 7/31/23.
//  Copyright © 2023 Marriott. All rights reserved.
//

import Foundation
import SeosMobileKeysSDK

private enum VingConstants {
    static let MRTLockFrameworkApplicationId = "AAH-MAR"
    static let keyIssuedDateFormat = "yyyy-MM-dd'T'HH:mm:ss"
}

private enum VingLockServiceCode: Int {
    case starwood = 5 // Development & Production
    case marriottDevelopment = 1
    case marriottProduction = 11
}

/// `MobileKeysManager` -> delegates to `LockVendorManager` -> delegates to `KeyManager` -> delegates to `KeyController`
/// startup
/// setup endpoint
/// populate keys
/// scan for locks
/// unregisters device
@objcMembers
final class MMKVendorLockManagerVing: MMKVendorLockManagerBase, MobileKeysManagerDelegate {
    
    private var mobileKeysApi: MobileKeysManager!
    private var openDoorCompletionHandler: MMKVendorOpenDoorCompletionHandler?

    private var apiVersion = ""
    private var isStartingUp = false
    private var isVendorScanning = false

    private var failedStartupCount = 0

    private var lockServiceCodes: [Int] {
        [
            VingLockServiceCode.marriottDevelopment.rawValue,
            VingLockServiceCode.starwood.rawValue,
            VingLockServiceCode.marriottProduction.rawValue
        ]
    }
    
    convenience init() {
        self.init(vendorLockType: .ving)
    }
    
    /// Sets the vendor lock type to `ving`, initializes `mobileKeysAPI`
    override init(vendorLockType: MRTLockVendorType)
    {
        super.init(vendorLockType: vendorLockType)
        mobileKeysApi = initializedMobileKeysManager()
        let types: [NSNumber] = [NSNumber(value: MobileKeysOpeningType.proximity.rawValue), NSNumber(value: MobileKeysOpeningType.seamless.rawValue)]
        mobileKeysApi.setSupportedOpeningTypes(types)
        _ = VingMKCredentialStorage() // deletes legacy credentials
    }

    // MARK: - MRTVendorLockManagerProtocol
    
    /// called by `KeyManager`
    override func start() {
        // from the vendor - @warning This method will throw an exception if called more than once
        // so check the isStartingUp flag
        if !isStartingUp {
            mobileKeysApi.startup() // calls `mobileKeysDidStartup` or `mobileKeysDidFail(toStartup:)`
            isStartingUp = true
        }
    }
    
    override func stop() {
        stopOpenDoor()
        hasStarted = false
    }
    
    /// called by `KeyManager`
    override func stopOpenDoor() {
        if mobileKeysApi.isScanning() { // checks whether SDK is scanning
            mobileKeysApi.stopReaderScan() // stop scanning
        }
        isVendorScanning = false
    }
    
    /// called by `KeyManager`
    /// calls SDK methods `isEndpointSetup` and `updateEndpoint`
    /// calls helper method `mobileKeysDidFailToPopulate`
    override func populateMobileKeys(completion: @escaping (_ finishEarly: Bool) -> Void) {
        do {
            try mobileKeysApi.isEndpointSetup() // checks if device is ready to download keys
            mobileKeysApi.updateEndpoint() // downloads new or updated keys
            // calls `didUpdate` or `didFailToUpdate`
        } catch {
            mobileKeysDidFailToPopulate(vendorError: error)
        }
        DispatchQueue.main.async { completion(false) }
    }
    
    /// `KeyManager` calls this
    /// scans for locks, reports either `presentingKey` or `failedToPresent` lock state to `KeyManager`
    /// calls helper method `startScanning`
    override func openDoor(withReservationNumber: String!, issuedDate: Date!, openingDevice: MHROpeningDevice = .phone, withCompletionBlock completionBlock: @escaping MHRVendorOpenDoorCompletionHandler) {
        isVendorScanning = true
        openDoorCompletionHandler = completionBlock
        
        var vendorError: Error?
        var wrappedError: NSError?
        let proximityOpeningType = NSNumber(value: MobileKeysOpeningType.proximity.rawValue)
        let seamlessOpeningType = NSNumber(value: MobileKeysOpeningType.seamless.rawValue)
        
        startScanning(openingTypes: [proximityOpeningType, seamlessOpeningType], scanMode: .optimizePowerConsumption, error: &vendorError)
        
        if let vendorError {
            wrappedError = wrap(vendorError: vendorError as NSError)
        }
        
        if let vendorLockDelegate {
            let nextState: MHRVendorLockState = wrappedError == nil ? .MHRVendorLockStateDevicePresentingKeyCard : .MHRVendorLockStateDeviceFailedToPresentKeyCard
            
            vendorLockDelegate.vendorLockManager(self, changedTo: nextState, withInfo: nil, error: wrappedError)
        }
    }
    
    override func deviceRegisteredId() -> String?
    {
        do {
            return try MRTKeyManager.deviceUUID()
        }
        catch {
            MRTMKDebugMessageHub.log(.ving, error as NSError, "Issue obtaining the device ID")
        }
        
        return nil
    }
    
    /// calls SDK method `setupEndpoint`
    override func registerDevice(_ deviceId: Any!, passingUserInfo userInfo: [AnyHashable: Any]!)
    {
        let userInfo = userInfo ?? [:]
        guard let deviceId
        else {
            let error = NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "deviceId is nil"])
            MRTMKDebugMessageHub.log(.ving, error, "nil argument(s) for Ving registerDevice")
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedRegistration, withInfo: nil, error: error as NSError)
            return
        }
        
        super.registerDevice(deviceId, passingUserInfo: userInfo)
        
        if isStartingUp
        {
            var error: NSError?
            if let keyManager = MRTKeyManager.shared() {
                error = keyManager.operationError(.ving, errorCode: MRTDigitalKeyOperationErrorCode.errorCodeRegistrationFailedVendorSetup.rawValue) as NSError
            }
            
            mobileKeysDidFail(toSetupEndpoint: error ?? NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "Endpoint setup error"]))
        }
        else {
            // register the end point.
            mobileKeysApi.setupEndpoint(handshakeToken) // enables device to store keys
            // either calls `mobileKeysDidSetupEndpoint` or `mobileKeysDidFailtoSetupEndpoint`
        }
    }
    
    /// calls SDK methods `isEndpointSetup` and `unregisterEndpoint`
    override func unregisterDevice() {
        do {
            try mobileKeysApi.isEndpointSetup() // checks if device is ready to download keys
            mobileKeysApi.unregisterEndpoint() // calls `mobileKeysDidTerminateEndpoint`if successful
            MRTMKDebugMessageHub.log(.ving, nil, "Device successfully unregistered")
        } catch {
            if let vendorLockDelegate {
                let wrappedError = wrap(vendorError: error as NSError)
                vendorLockDelegate.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedUnregistration, withInfo: nil, error: wrappedError)
            }
        }
    }
    
    /// Called by `KeyManager`
    override func sdkVersion() -> String {
        apiVersion
    }
    
    /// Called by `KeyManager`
    override func isEndpointSetupComplete() -> Bool {
        do {
            try mobileKeysApi.isEndpointSetup() // checks if device is ready to download keys
        } catch {
            return false
        }
        
        do {
            _ = try MRTKeyManager.deviceUUID()
            return true
        } catch {
            MRTMKDebugMessageHub.log(.ving, error, "Error obtaining the key device Id")
            return false
        }
    }
    
    // MARK: - MobileKeysManagerDelegate
    
    func mobileKeysDidStartup() {
        isStartingUp = false
        hasStarted = true
        
        // apiVersion needs to be called on main thread
        DispatchQueue.main.async { [weak self] in
            guard let self else {
                return
            }
            apiVersion = mobileKeysApi.apiVersion()
        }
        
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceReady, withInfo: nil, error: nil)
    }
    
    func mobileKeysDidFail(toStartup error: Error)
    {
        failedStartupCount += 1
        isStartingUp = false
        
        let adjustedNSError = isActualError(error) ? (error as NSError) : nil
        vendorLockDelegate?.vendorLockManager(self,
                                              changedTo: .MHRVendorLockStateDeviceFailedToInitialize,
                                              withInfo: nil,
                                              error: adjustedNSError != nil ? wrap(vendorError: error as NSError) : nil)

        // Only unregister once, call the start once but on the second failure just report the error and exit
        if adjustedNSError?.code == MobileKeysErrorCode.corruptedStorage.rawValue
        {
            if failedStartupCount <= 1 {
                unregisterDevice()
                start()
            } else {
                MRTReportErrorOnce(error)
            }
        }
    }
    
    func mobileKeysDidSetupEndpoint() {
        
        MRTMKDebugMessageHub.log(.ving, nil, "Endpoint was setup")
        
        var vendorError: NSError?
        var wrappedError: NSError?
        
        _ = mobileKeysApi.endpointInfo(&vendorError)
        
        if let vendorError {
            wrappedError = wrap(vendorError: vendorError)
        }
        
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceSuccessfullyRegistered, withInfo: nil, error: wrappedError)
    }
    
    func mobileKeysDidFail(toSetupEndpoint error: Error)
    {
        // Check that this is an error at all
        let adjustedNSError = isActualError(error) ? (error as NSError) : nil
        
        if var adjustedNSError {
            // Wrap the actual error for logging
            let wrappedError = wrap(vendorError: adjustedNSError)
            
            MRTMKDebugMessageHub.log(.ving, wrappedError, "Endpoint setup failed")
            
            // We need the unwrapped error (raw error) from the vendor to check here
            if adjustedNSError.code == MobileKeysErrorCode.invalidInvitationCode.rawValue ||
                adjustedNSError.code == MobileKeysErrorCode.deviceSetupFailed.rawValue
            {
                // MobileKeysErrorCodeDeviceSetupFailed (703) or
                // MobileKeysErrorCodeInvalidInvitationCode (901)
                
                // Report quick before getting too far
                MRTReportErrorOnce(adjustedNSError)
                
                MRTMKDebugMessageHub.log(.ving, adjustedNSError, "Invalid invitation code; Attempt unregistering device as Ving thinks it is")
                mobileKeysApi.unregisterEndpoint()
            }
            
            // Now, let the error be wrapped again for the vendorLockManager delegation
            adjustedNSError = wrappedError
        }
        
        // Call with or without an error
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedRegistration, withInfo: nil, error: adjustedNSError)
    }
    
    /// calls `listMobileKeys` from API
    /// calls helper method `processAPIKeys`
    func mobileKeysDidUpdateEndpoint() {
        MRTMKDebugMessageHub.log(.ving, nil, "Endpoint was updated")
        
        var vendorError: NSError?
        var wrappedError: NSError?
        var keyFound = false
        
        let apiKeys = mobileKeysApi.listMobileKeys(&vendorError) // returns SDK Mobile Keys
        if let vendorError {
            wrappedError = wrap(vendorError: vendorError)
        } else {
            mobileKeys = processAPIKeys(apiKeys)
            keyFound = mobileKeys.compactMap {
                $0.vendorKeyObject as? NSString
            }
            .filter {
                !$0.isEqual(to: "")
            }
            .contains {
                guard let confirmationCode = hostConfirmationCode as String? else { return false }
                    return ($0 as String).hasPrefix(confirmationCode)
            }
        }
        
        if let vendorLockDelegate {
            let state = keyFound ? MHRVendorLockState.MHRVendorLockStateDeviceReceivedKeyCard : .MHRVendorLockStateDeviceFailedToReceiveKeyCard
            vendorLockDelegate.vendorLockManager(self, changedTo: state, withInfo: nil, error: wrappedError)
        }
    }
    
    func mobileKeysDidFail(toUpdateEndpoint error: Error)
    {
        let wrappedError = wrap(vendorError: error as NSError)
        MRTMKDebugMessageHub.log(.ving, wrappedError, "Endpoint update failed")
        if let vendorLockDelegate {
            vendorLockDelegate.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: wrappedError)
        }
    }

    func mobileKeysDidTerminateEndpoint() {
        MRTMKDebugMessageHub.log(.ving, nil, "Endpoint terminated")
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceSuccessfullyUnregistered, withInfo: nil, error: nil)
    }
    
    func mobileKeysDidConnect(to reader: MobileKeysReader, openingType type: MobileKeysOpeningType)
    {
        MRTMKDebugMessageHub.log(.ving, nil, "Connected to reader: %@-%@", reader.name ?? "Unknown reader", reader.uuid ?? "")
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDevicePresentingKeyCardToLock, withInfo: nil, error: nil)
    }
    
    func mobileKeysDidFailToConnect(to reader: MobileKeysReader, openingType type: MobileKeysOpeningType, openingStatus status: MobileKeysOpeningStatusType)
    {
        MRTMKDebugMessageHub.log(.ving, nil, "Failed to connect to reader: %@-%@, opening status: %@", reader.name ?? "Unknown reader", reader.uuid ?? "", String(describing: status))
        if let vendorLockDelegate {
            let error = MRTKeyManager.shared()?.operationError(.ving, errorCode: MRTDigitalKeyOperationErrorCode.errorCodeUnlockRequestNoLockConnection.rawValue)
            vendorLockDelegate.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToPresentKeyCard, withInfo: nil, error: error as NSError?)
        }
    }
    
    func mobileKeysDidDisconnect(from reader: MobileKeysReader, openingType type: MobileKeysOpeningType, openingResult result: MobileKeysOpeningResult)
    {
        MRTMKDebugMessageHub.log(.ving, nil, "Finalized/Disconnected from the BLE Reader: %@-%@", reader.name ?? "Unknown reader", reader.uuid ?? "")
        
        var hasFeedback = false
        var didUnlock = false
        
        guard let payload = result.statusPayload
        else
        {
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceKeyCardReleasedLock, withInfo: nil, error: nil)
            let errorCode = MMKErrorCodex.MMKDigitalKeyOperationErrorCode.unlockRequestNoFeedback
            var error: NSError?
            if let keyManager = MRTKeyManager.shared() {
                error = keyManager.operationError(.ving, errorCode: errorCode.rawValue) as NSError
            }
            let lockInfo = information(for: reader, payload: NSData())
            openDoorCompletionHandler?(false, error, lockInfo)
            
            return
        }
        
        let data = payload as NSData
        
        if data.hasContent {
            hasFeedback = true
            didUnlock = data.didUnlock()
        }
        
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceKeyCardReleasedLock, withInfo: nil, error: nil)
        
        let lockInfo = information(for: reader, payload: data)
        if didUnlock {
            openDoorCompletionHandler?(true, nil, lockInfo)
        }
        else
        {
            let errorCode = hasFeedback ? translate(from: data.didNotUnlockReason().rawValue) : MMKErrorCodex.MMKDigitalKeyOperationErrorCode.unlockRequestNoFeedback
            
            var error: NSError?
            if let keyManager = MRTKeyManager.shared() {
                error = keyManager.operationError(.ving, errorCode: errorCode.rawValue) as NSError
            }
            openDoorCompletionHandler?(false, error, lockInfo)
        }
    }
    
    func mobileKeysShouldAttempt(toOpen reader: MobileKeysReader, openingType type: MobileKeysOpeningType) -> Bool
    {
        // reader.name, amongst other properties, is an implicitly unwrapped optional
        // with no declared nullability in it's ObjC header.
        // Remember to double check usage of like properties.
        MRTMKDebugMessageHub.log(.ving, nil, "Attempting open on BLE Reader: %@-%@", reader.name ?? "Unknown reader", reader.uuid ?? "")
        // Only attempt to open while scanning is active.
        guard (vendorLockDelegate != nil) && isVendorScanning else {
            return false
        }
        
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDevicePresentingKeyCard, withInfo: nil, error: nil)
        
        return true
    }
    
    // MARK: - Helper Methods
    
    /// called by `mobileKeysDidUpdateEndpoint`
    private func processAPIKeys(_ apiKeys: [MobileKeysKey]) -> [MHRKey]
    {
        var filteredKeys = [MHRKey]()
        if !apiKeys.isEmpty
        {
            for key in apiKeys
            {
                let separator = "#"
                
                let numberComponents = key.cardNumber.components(separatedBy: separator)
                if !numberComponents.isEmpty {
                    let dateString = numberComponents[0]
                    // During re-arch2.0 change this to use the formatting in Onity class
                    let keyIssued = MRTKeyManager.shared()?.date(fromVendorUTCString: dateString, withFormat: VingConstants.keyIssuedDateFormat)
                    
                    let labelComponents = key.label.components(separatedBy: separator)
                    var confirmation = ""
                    if !labelComponents.isEmpty {
                        confirmation = labelComponents[0]
                    }
                    
                    filteredKeys.append(MHRKey(vendorKeyObject: confirmation as NSString, keyName: confirmation, keyIssued: keyIssued, keyExpiration: key.endDate))
                }
            }
        }
        return filteredKeys
    }
    
    /// called by `populateMobileKeys`
    private func mobileKeysDidFailToPopulate(vendorError: Error?)
    {
        var wrappedError: NSError?
        if let vendorError = vendorError as? NSError
        {
            wrappedError = wrap(vendorError: vendorError)
            MRTMKDebugMessageHub.log(.ving, wrappedError, "Did fail to populate")
        }
        
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: wrappedError)
    }
    
    /// called by `mobileKeysDidDisconnect`
    private func information(for lock: MobileKeysReader, payload: NSData) -> [String: Any] {
        var lockInfo = [String: Any]()
        lockInfo[MRTLockSerialNumberKey] = lock.uuid ?? "Not available"
        lockInfo[MRTLockNameKey] = lock.name ?? "Not available"
        
        if payload.length > 0 {
            lockInfo[MRTLockNameKey] = payload.doorId()
            lockInfo[MRTLockBatteryStatusKey] = batteryStatusDescription(for: payload.readerBatteryStatus())
            lockInfo[MRTLockFirmwareVersionKey] = payload.firmwareVersionBLE()
        }
        return lockInfo
    }
    
    private func batteryStatusDescription(for batteryStatus: ReaderBatteryStatus) -> String {
        switch batteryStatus {
            case .good: return "Good"
            case .warning: return "Warning"
            case .critical: return "Critical"
            case .invalid: return "Invalid"
            @unknown default: return "Unavailable"
        }
    }
    
    /// called by `init`
    private func initializedMobileKeysManager() -> MobileKeysManager {
        let version = String(format: "%@-%@ (%@)", VingConstants.MRTLockFrameworkApplicationId, Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "",
                             Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "")
        let config = [MobileKeysOptionApplicationId: VingConstants.MRTLockFrameworkApplicationId, MobileKeysOptionVersion: version]
        return MobileKeysManager(delegate: self, options: config)
    }
    
    /// called by `openDoor`
    /// calls SDK methods `startReaderScan`,  `isScanning`, and `stopReaderScan`
    /// probably results in calls to ``mobileKeysDidConnect(to:openingType:)``, ``mobileKeysDidFailToConnect(to:openingType:openingStatus:)``, ``mobileKeysDidDisconnect(from:openingType:openingResult:)``, or ``mobileKeysShouldAttempt(toOpen:openingType:)``
    @discardableResult
    private func startScanning(openingTypes: [Any], scanMode: MobileKeysScanMode, error vendorError: inout Error?) -> Bool {
        if mobileKeysApi.isScanning() {
            mobileKeysApi.stopReaderScan()
        }
     
        var localVendorError: NSError?
        var wrappedError: NSError?
        do {
           try mobileKeysApi.startReaderScan(in: scanMode, supportedOpeningTypes: openingTypes, lockServiceCodes: lockServiceCodes)
        }
        catch {
            localVendorError = error as NSError
        }

        // reports BLE disabled
        if let localVendorError {
            
            // Notify delegate
            if localVendorError.code == MobileKeysErrorCode.bluetoothLENotAvailable.rawValue {
                
                // Couldn't start scan due to BLE being off or not available
                if let vendorLockDelegate {
                    wrappedError = wrap(vendorError: localVendorError)
                    vendorLockDelegate.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceHasNotEnabledBLE, withInfo: nil, error: wrappedError)
                }
            }
        }
        
        if vendorError != nil && wrappedError != nil {
            // This is an inout returned error
            vendorError = wrappedError
        }
        
        return localVendorError != nil
    }
    
    override func translateFromVendorError(vendorCode: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode
    {
        return translate(from: vendorCode)
    }
    
    /// Translates Ving-specific errors to general key errors
    private func translate(from vendorError: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode {
        switch vendorError {
            case MobileKeysErrorCode.serverUnreachable.rawValue:
                return .failedServerTimeout
            
            case MobileKeysErrorCode.invalidInvitationCode.rawValue:
                return .registrationInvalidCode
            
            case MobileKeysErrorCode.deviceSetupFailed.rawValue,
                MobileKeysErrorCode.deviceNotEligible.rawValue,
                MobileKeysErrorCode.endpointNotSetup.rawValue:
                return .registrationFailedVendorSetup
            
            case DidNotUnlockReason.keyHasExpired.rawValue,
                DidNotUnlockReason.keyIsCancelled.rawValue:
                return .unlockRequestKeyExpired
            
            case DidNotUnlockReason.keyIsOverridden.rawValue, DidNotUnlockReason.keyIsNotValidYet.rawValue:
                return .unlockRequestInvalidKey
                
            case DidNotUnlockReason.keyHasNoAccessToThisRoom.rawValue,
                DidNotUnlockReason.keyHasNoAccessToThisFacility.rawValue:
                return .unlockRequestIncorrectLock
            
            case DidNotUnlockReason.keyNotValidAtThisTimeOfDay.rawValue:
                return .unlockRequestLockHasRestrictedHours
            
            case DidNotUnlockReason.keyBlockedBecauseOfDeadbolt.rawValue,
                DidNotUnlockReason.keyBlockedBecauseOfRoomPrivacySetting.rawValue:
                return .unlockRequestBoltLatched
            
            case DidNotUnlockReason.keyBlockedBecauseOfDoorBatteryLevel.rawValue:
                return .unlockRequestLowBattery
            
            case MobileKeysErrorCode.internal.rawValue:
                return .genericUnknown
            
            case MobileKeysErrorCode.sdkBusy.rawValue:
                return .sdkBusy
            
            case MobileKeysErrorCode.sdkIncompatible.rawValue,
                MobileKeysErrorCode.openingTypeNotPermitted.rawValue,
                MobileKeysErrorCode.bluetoothLENotAvailable.rawValue:
                return .generic
            
            default:
                return .genericUnknown
        }
    }
    
    // This is needed because sometimes we need to look at the vendor's error codes
    // before they're wrapped. Ving is returning "Errors" that are not *actually* errors.
    // Note: it's a obfuscated class of "wFjohPl" with only a single property "pointerValue"
    private func isActualError(_ possibleError: Any) -> Bool
    {
        guard let error = possibleError as? NSError else {
            return false
        }
        
        return error.responds(to: NSSelectorFromString("domain")) &&
        error.responds(to: NSSelectorFromString("code"))
    }
    
    override func wrap(vendorError: NSError) -> NSError {
        guard isActualError(vendorError)
        else {
            let unknownError = NSError(domain: MMKLockErrorVendorDomain as String,
                                       code: -1,
                                       userInfo: [MMKLockErrorKey: "This is a weird error that's not actually an NSError; Actual type: \(type(of: vendorError))"]
            )
            return super.wrap(vendorError: unknownError)
        }
        
        return super.wrap(vendorError: vendorError)
    }
}
