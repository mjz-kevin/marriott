//
//  MMKVendorLockManagerSaflok.swift
//  Marriott
//
//  Created by Byron Becker on 10/24/19.
//  Swifted by Rod Spears on 8/1/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation
import CoreBluetooth
import LegicMobileSdk
import AppEnvironment

enum SaflokConstants {
    static let SaflokAppIdString = "10007"
    static let SaflokTechUser = "WalletMarriottTechUser"
    static let SaflokAppId: UInt = 10_007
    static let RegistrationSystemTokenKey = "MHRLockVendorSystemTokenConstant"
    static let MetaDataKeyCheckoutDateKey = "CheckoutDateUTC"
    static let MetaDataKeyReservationNumberKey = "ReservationNumber"
    static let MetaDataKeyTimeStampKey = "TimeStampUTC"
    static let MaxDownloadRegistrationAttempts: UInt = 3
    static let MinPhoneRSSI: Int = -65
    static let MinWatchRSSI: Int = -85
}

// swiftlint:disable inclusive_language
enum MMKDigitalKeySaflokErrorCode: Int
{
    case keyShutdown = 117
    case expirationInvalidValues = 120
    case lockLevelNonOperating = 122
    case keyNotMastered = 123
    case noPassNumber = 127
    case keyDateEarlierThanLock = 128
    case keyTimeEarlierThanLock = 129
    case sequenceNumberInvalid = 130
    case sequenceNumberUsed = 131
    case keyDateTimeEarlierThanLock = 132
    case keySequenceNumberOlderThanLock = 133
    case keyLimitedSequence = 134
    case doorDeadBolted = 137
    case keyExpired = 141
    case keyInhibited = 149
    case lockNotOperational = 148
    case electronicLockout = 152
    case lockDeadBolted = 154
    case lowBatteryNoSpecialFunction = 157
    case lowBatterySpecialFunction = 158
    case lowBatteryHassleNoSpecialFunction = 161
    case lowBatteryHassleSpecialFunction = 162
    case mainFunctionInvalid = 165
    case registrationOutOfSync = 49_001
}

@objcMembers
final class MMKVendorLockManagerSaflok: MMKVendorLockManagerBase,
                                        LegicMobileSdk.BackendEventDelegate,
                                        LegicMobileSdk.LcMessageEventDelegate,
                                        LegicMobileSdk.NeonFileEventDelegate,
                                        LegicMobileSdk.ReaderEventDelegate,
                                        LegicMobileSdk.SdkEventDelegate
{
    private var currentManager: LegicMobileSdkManager?
    private let credentialStorage = SaflokMKCredentialStorage()
    private var activeKey: LegicMobileSdk.NeonFile?

    private var openDoorCompletionHandler: MMKVendorOpenDoorCompletionHandler?
    private var registrationToken: String?
    private var downloadRegistrationCount: UInt = 0
    private var isReaderConnected = false
    private var minOpeningRssi = SaflokConstants.MinPhoneRSSI
    private var deviceRegisteredID: String? = {
        return try? MRTKeyManager.deviceUUID()
    }()

    class func getSdkManager() -> Result<LegicMobileSdkManager, Error> {
        do {
            let instance = try LegicMobileSdkManagerFactory.getInstance()
            return .success(instance)
        } catch {
            return .failure(error)
        }
    }

    // MARK: - Starting/Stopping SDK
    
    convenience init() {
        self.init(vendorLockType: .kaba)
    }
    
    override init(vendorLockType: MRTLockVendorType) {
        super.init(vendorLockType: vendorLockType)
    }

    func registerDelegates() -> Result<Bool, Error> {
        guard let currentManager else {
            return .failure(NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "LegicMobileSdkManager is nil"]))
        }
        var errStr = "backend"
        do {
            try currentManager.registerForBackendEvents(delegate: self)

            errStr = "lcMessageEvents"
            try currentManager.registerForLcMessageEvents(delegate: self)

            errStr = "reader"
            try currentManager.registerForReaderEvents(delegate: self)

            errStr = "neonfile"
            try currentManager.registerForNeonFileEvents(delegate: self)

            errStr = "SDK"
            try currentManager.registerForSdkEvents(delegate: self)
        } catch {
            MRTMKDebugMessageHub.log(.saflok, error, "Could not register %@ delegate", errStr)
            return .failure(error)
        }
        return .success(true)
    }

    override func sdkVersion() -> String
    {
        return currentManager?.getVersion() ?? "Saflok SDK version unknown"
    }

    override func start()
    {
        if currentManager == nil {
            let result = MMKVendorLockManagerSaflok.getSdkManager()
            switch result {
            case .success(let manager):
                currentManager = manager
            case .failure(let error):
                MRTReportError(error, "Obtaining SDK manager failed.")
                MRTMKDebugMessageHub.log(.saflok, error, "Obtaining SDK manager failed")
                return
            }
        }
        var result = startSDKifNotStarted()
        switch result {
        case .success:
            break
        case .failure(let error):
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToInitialize, withInfo: nil, error: error as NSError)
            return
        }

        result = setLcProjectAdressingModeIfNotSet()
        switch result {
        case .success:
            break
        case .failure(let error):
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToInitialize, withInfo: nil, error: error as NSError)
            return
        }

        result = registerDelegates()
        switch result {
        case .success:
            break
        case .failure(let error):
            let vendorError: NSError?
            if let legicError = error as? LegicMobileSdk.SdkError
            {
                vendorError = wrapVendorError(from: legicError.getStatus())
            } else {
                vendorError = error as NSError
            }
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToInitialize, withInfo: nil, error: vendorError)
            return
        }

        hasStarted = true
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceReady, withInfo: nil, error: nil)

        do {
            if let isRegistered = try currentManager?.isRegisteredToBackend(), isRegistered
            {
                // Yes, Registered here
                try currentManager?.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
            }
        } catch {
            MRTReportError(error, "Saflok issue activating RF interface.")
            MRTMKDebugMessageHub.log(.saflok, error, "Issue activating RF interface")
        }

        // REQUIRED to populate self.mobileKeys (see NOTE in createKeyFromSaflokFile)
        retrieveDeployedKeys()
    }

    override func stop()
    {
        currentManager?.unregisterAnyEvents(delegate: self)
        hasStarted = false
    }
    
    override func unregisterDevice() {
        // Subclass override
    }

    // MARK: - Registration

    override func registerDevice(_ deviceId: Any!, passingUserInfo userInfo: [AnyHashable: Any]! = [:])
    {
        // NOTE: Thanks to a framework defect - ignore the fact device could
        // already be registered, just register again.
        // "getIsRegistered" can, untrustingly, return true if LEGIC's "Trusted Service"
        // decides a certain instance of the SDK isn't registered anymore.
        guard let currentManager else {
            MRTMKDebugMessageHub.log(.saflok, nil, "currentManager is nil")
            let error = NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "LegicMobileSdkManager is nil"])
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedRegistration, withInfo: nil, error: error as NSError)
            return
        }

        var interfaces: [RfInterface] = []
        do {
            if try currentManager.isRfInterfaceHardwareSupported(rfInterface: .BLE_CENTRAL) {
                
                interfaces.append(.BLE_CENTRAL)
            }

        } catch {
            MRTMKDebugMessageHub.log(.saflok, error, "Checking bluetooth support failed")
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedRegistration, withInfo: nil, error: error as NSError)
        }


        if let regToken = userInfo[SaflokConstants.RegistrationSystemTokenKey] as? String
        {
            registrationToken = regToken
        } else {
            MRTMKDebugMessageHub.log(.saflok, nil, "Registration ID from MPG is invalid")
            let error = NSError.operationError(.kaba, errorCode: MMKErrorCodex.asInt(.registrationFailedVendorSetup), additionalData: nil)
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedRegistration, withInfo: nil, error: error)
        }

        let publicRegistrationId: String = String(format: "%@-%@", SaflokConstants.SaflokAppIdString, deviceId as? String ?? "")
        currentManager.initiateRegistrationWithBackend(publicRegistrationId: publicRegistrationId, method: .NONE)
    }

    // MARK: - LegicMobileSdk.BackendEventDelegate
    
    /// Callback gets invoked after initiateRegistration call from the SDK.
    /// Used to finalize registration with the vendor.
    /// - Parameters:
    ///   - sdkStatus: Legic Status
    func backendRegistrationInitializedEvent(sdkStatus: LegicMobileSdk.SdkStatus)
    {
        guard let currentManager, let registrationToken, sdkStatus.isSuccess() else
        {
            let error = wrapVendorError(from: sdkStatus)
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedRegistration, withInfo: nil, error: error)
            return
        }
        currentManager.registerWithBackendRegistrationCode(registrationCode: registrationToken)
    }

    /// Callback gets invoked after registerWithBackend call from the SDK.
    /// - Parameters:
    ///   - sdkStatus: Legic Status
    func backendRegistrationFinishedEvent(sdkStatus: LegicMobileSdk.SdkStatus)
    {
        guard sdkStatus.isSuccess() else {
            let error = wrapVendorError(from: sdkStatus)
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedRegistration, withInfo: nil, error: error)
            return
        }
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceSuccessfullyRegistered, withInfo: nil, error: nil)
        do {
            try currentManager?.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
        } catch {
            MRTMKDebugMessageHub.log(.saflok, error, "Activating RF interface failed")
        }
    }

    override func deviceRegisteredId() -> String? {
        // Key used in older version of SAFLOK, helps remedy upgrade issues.
        return deviceRegisteredID
    }

    override func isEndpointSetupComplete() -> Bool
    {
        guard let currentManager else {
            MRTMKDebugMessageHub.log(.saflok, nil, "currentManager is nil")
            return false
        }
        guard let deviceRegisteredId = deviceRegisteredId() else {
            return false
        }
        
        var isVendorRegistered = false
        do {
            isVendorRegistered = try currentManager.isRegisteredToBackend()
        } catch {
            MRTReportError(error, "Saflok: Error checking device registration status")
            MRTMKDebugMessageHub.log(.saflok, error, "Saflok error checking device registration status")
            return false
        }
        // NOTE: This should be isRegistered, but we need this method to return YES in order to fix
        // a framework defect related to device registration in an upgrade scenario.
        if !isVendorRegistered {
            MRTMKDebugMessageHub.log(.saflok, nil, "Saflok: SDK isn't registered with the vendor")
            return false
        }

        var deviceId: String?
        do {
            deviceId = try MRTKeyManager.deviceUUID()
            guard let deviceId else {
                let error = NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "Device ID is nil"])
                MRTReportError(error, "Saflok: Error obtaining the key device ID")
                MRTMKDebugMessageHub.log(.saflok, nil, "Saflok SDK isn't registered with the vendor, Device ID is nil")
                return false
            }
            return isVendorRegistered && deviceRegisteredId.isEqual(deviceId)
        } catch {
            MRTMKDebugMessageHub.log(.saflok, nil, "Saflok SDK isn't registered with the vendor, Device ID is nil")
            return false
        }
    }

    func storeRegisteredDeviceID()
    {
        // Unused; will remove
    }

    // MARK: - Download
    override func populateMobileKeys(completion: ((Bool) -> Void)!)
    {
        currentManager?.synchronizeWithBackend()
        DispatchQueue.main.async {
            completion(false)
        }
    }

    func backendNeonFileChangedEvent(file: LegicMobileSdk.NeonFile)
    {
        // Currently unused, since the MRTKeyManager will populate mobile keys
        // and trigger a vendor sync (key download) when needed.
    }

    func fetchKeysAfterVendorSync()
    {
        var foundKeyForRequestedReservation: Bool = false
        let deployedKeys: [LegicMobileSdk.NeonFile]
        do {
            deployedKeys = try currentManager?.getAllNeonFilesWithState(fileState: .DEPLOYED) ?? []
        } catch {
            MRTMKDebugMessageHub.log(.saflok, error, "Retrieving deployed keys from SDK database failed")
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: error as NSError)
            return
        }

        if deployedKeys.isEmpty {
            let errorCode = MMKErrorCodex.asInt(.downloadFailedNoKeyFound)
            let error = NSError.operationError(.kaba, errorCode: errorCode, additionalData: ["Download failure reason": "No DEPLOYED keys found"])
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: error)
            return
        }

        var tempKeys: [MHRKey] = []
        for file: LegicMobileSdk.NeonFile in deployedKeys {
            if let key = createKey(from: file)
            {
                tempKeys.append(key)
                if key.name.hasPrefix(hostConfirmationCode)
                {
                    activeKey = file
                    foundKeyForRequestedReservation = true
                }
            }
        }
        mobileKeys = tempKeys

        if foundKeyForRequestedReservation == false
        {
            let errorMessage = String(format: "Key with confirmation number %@ was not found.", hostConfirmationCode)
            let errorCode = MMKErrorCodex.asInt(.downloadVerificationConfirmationNumberFailed)
            let error = NSError.operationError(.kaba, errorCode: errorCode, additionalData: ["Download failure reason": errorMessage])
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: error)
            return
        }
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceReceivedKeyCard, withInfo: nil, error: nil)
    }

    // MARK: - LegicMobileSdk.SynchronizeEventDelegate

    func backendSynchronizeStartEvent()
    {
        MRTMKDebugMessageHub.log(.saflok, nil, "Synchronize (Key Download) has started")
    }

    /// Callback gets invoked after synchronizeWithBackend call from the SDK.
    /// Used to download available mobile keys from the vendor.
    /// - Parameters:
    ///   - sdkStatus: Legic Status
    func backendSynchronizeDoneEvent(sdkStatus: LegicMobileSdk.SdkStatus)
    {
        if sdkStatus.isSuccess() {
            fetchKeysAfterVendorSync()
            return
        }

        guard let currentManager else {
            MRTMKDebugMessageHub.log(.saflok, nil, "currentManager is nil")
            return
        }

        var isVendorRegistered = false
        do {
            isVendorRegistered = try currentManager.isRegisteredToBackend()
        } catch {
            // ignore error, isVendorRegistered will still be false
        }

        let error = wrapVendorError(from: sdkStatus)
        if (isVendorRegistered == false && downloadRegistrationCount < SaflokConstants.MaxDownloadRegistrationAttempts) ||
            sdkStatus.getReason().getErrorCode() == MMKDigitalKeySaflokErrorCode.registrationOutOfSync.rawValue {
            downloadRegistrationCount += 1
            // Send wrapped error from SDK and not the error passed in to the getIsRegistered method.
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedVerificationToReceiveKeyCard, withInfo: nil, error: error)
            return
        }

        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: error)
    }

    override func mostRecentKeyMatching(confirmationNumber: String?, issuedDate: Date?) -> Result<MHRKey, NSError>
    {
        guard let confirmationNumber else {
            let errorCode = MMKErrorCodex.asInt(.downloadVerificationConfirmationNumberFailed)
            let error = NSError.operationError(.kaba, errorCode: errorCode, additionalData: ["Confirmation Number": "Unknown"])
            MRTMKDebugMessageHub.log(.saflok, error, "No matching keys found with confirmation number: Unknown")
            return .failure(error)
        }

        let mostRecentKeys = mostRecentKeysMatching(confirmationNumber: confirmationNumber)
        if mostRecentKeys.isEmpty
        {
            let errorCode = MMKErrorCodex.asInt(.downloadVerificationConfirmationNumberFailed)
            let error = NSError.operationError(.kaba, errorCode: errorCode, additionalData: ["Confirmation Number": confirmationNumber])
            MRTMKDebugMessageHub.log(.saflok, error, "No matching keys found with confirmation number %@", confirmationNumber)
            return .failure(error)
        }

        // Verify that a key reissue hasn't taken place.
        var verifiedKey: MHRKey?
        var keyLatestIssueDate: Date?

        let mpgTimestamp = issuedDate // Renaming for clarity.
        for key in mostRecentKeys
        {
            let keyVendorDate = key.timeIssued
            if keyLatestIssueDate == nil
            {
                keyLatestIssueDate = keyVendorDate
            }
            // MK1.0: mpgTimestamp will be earlier than keyVendorDate.
            // MK2.0: mpgTimestamp should be equal.
            // If MPG timestamp is not later than the key timestamp...
            guard let keyVendorDate, let mpgTimestamp else { continue }

            if mpgTimestamp.compare(keyVendorDate) != .orderedDescending
            {
                // If time between key issued timestamp is less than a minute, it's the same key. (MK1.0 workaround) And
                // If the key's timestamp is not earlier than the latest issue, verify this key.
                if let keyLatestIssueDate,
                   keyVendorDate.timeIntervalSince(mpgTimestamp) < 60,
                   keyVendorDate.compare(keyLatestIssueDate) != .orderedDescending
                {
                    verifiedKey = key
                }
                keyLatestIssueDate = keyVendorDate
            }
         }

        guard let verifiedKey else
        {
            let badDate = Date(timeIntervalSince1970: 0)
            let errorCode = MMKErrorCodex.asInt(.downloadVerificationTimestampFailed)
            let error = NSError.operationError(.kaba, errorCode: errorCode, additionalData: ["MPG Issued Date": mpgTimestamp ?? badDate,
                                                                                             "Latest Key Issued Date": keyLatestIssueDate ?? badDate])
            return .failure(error)
        }
        return .success(verifiedKey)
    }

    override func userDefaultStorage() -> String {
        return "SaflokKeys"
    }

    // MARK: - Unlock
    override func openDoor(withReservationNumber confirmationNumber: String!, issuedDate: Date!, openingDevice: MHROpeningDevice = .phone, withCompletionBlock completionBlock: MHRVendorOpenDoorCompletionHandler!)
    {
        openDoorCompletionHandler = completionBlock
        minOpeningRssi = (openingDevice == .phone) ? SaflokConstants.MinPhoneRSSI : SaflokConstants.MinWatchRSSI
        
        guard let currentManager else {
            let error = NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "LegicMobileSdkManager is nil"])
            completionBlock(false, error, [:])
            return
        }

        var isActivated = false
        do {
            isActivated = try currentManager.isRfInterfaceActive(rfInterface: .BLE_CENTRAL)
            if !isActivated {
                try currentManager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: true)
            }
        } catch {
            MRTMKDebugMessageHub.log(.saflok, error, "Activating Bluetooth interface failed")
            DispatchQueue.main.async {
                completionBlock(false, self.wrap(vendorError: error as NSError), [:])
            }
            return
        }

        retrieveDeployedKeys()
        let result = mostRecentKeyMatching(confirmationNumber: confirmationNumber, issuedDate: issuedDate)
        switch result {
        case .success(let key):
            if let actKey = key.vendorKeyObject as? LegicMobileSdk.NeonFile {
                activeKey = actKey
            }
        case .failure(let error):
            DispatchQueue.main.async {
                completionBlock(false, self.wrap(vendorError: error as NSError), [:])
            }
            return
        }

        guard let activeKey else {
            let vendorError = NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "Active key is nil"])
            MRTMKDebugMessageHub.log(.saflok, vendorError, "The KABA 'activeKey' was nil")
            DispatchQueue.main.async {
                completionBlock(false, self.wrap(vendorError: vendorError), [:])
            }
            return
        }

        do {
            try currentManager.setNeonFileDefaultActive(file: activeKey, mode: .LC_PROJECT_DEFAULT, active: true)
        } catch {
            MRTReportError(error, "Setting default file for \(activeKey.getDescription()) failed.")
            MRTMKDebugMessageHub.log(.saflok, error, "Setting default file for %@ failed", activeKey.getDescription())

            DispatchQueue.main.async {
                let vendorError = self.wrap(vendorError: error as NSError)
                completionBlock(false, self.wrap(vendorError: vendorError), [:])
            }
            return
        }

        do {
            try currentManager.setNeonFileActive(file: activeKey, active: true)
        } catch {
            MRTReportError(error, "Saflok: File Activation for \(activeKey.getDescription()) failed.")
            MRTMKDebugMessageHub.log(.saflok, error, "File activation for %@ failed", activeKey.getDescription())
            DispatchQueue.main.async {
                let vendorError = self.wrap(vendorError: error as NSError)
                completionBlock(false, self.wrap(vendorError: vendorError), [:])
            }
        }
    }

    override func stopOpenDoor()
    {
        guard let currentManager else {
            MRTMKDebugMessageHub.log(.saflok, nil, "CurrentManager is nil")
            return
        }

        guard let activeKey else {
            MRTMKDebugMessageHub.log(.saflok, nil, "ActiveKey is nil")
            return
        }

        do {
            try currentManager.setNeonFileActive(file: activeKey, active: false)
            try currentManager.setRfInterfaceActive(rfInterface: .BLE_CENTRAL, active: false)

        } catch {
            // Don't report back an error
            MRTMKDebugMessageHub.log(.saflok, nil, "Saflok calling deactivateFile failed.")
        }
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceReady, withInfo: nil, error: nil)
    }

    private func retrieveDeployedKeys()
    {
        guard let firstKey = mobileKeys.first,
              firstKey.vendorKeyObject == nil,
              let currentManager else {
            MRTMKDebugMessageHub.log(.saflok, nil, "Retrieving deployed keys, the mobile keys array is %@empty", mobileKeys.isEmpty ? "" : "not ")
            return
        }

        // Check to see if any deployed key has a nonnil vendor key object.
        var allFiles: [LegicMobileSdk.NeonFile]?
        do {
            allFiles = try currentManager.getAllNeonFilesWithState(fileState: .DEPLOYED)
        } catch {
            MRTMKDebugMessageHub.log(.saflok, error, "Retrieving deployed keys from SDK database failed")
        }

        guard let allFiles else {
            mobileKeys = []
            return
        }

        var tempKeys: [MHRKey] = []
        for file: LegicMobileSdk.NeonFile in allFiles {
            if let key = createKey(from: file)
            {
                tempKeys.append(key)
            }
        }
        mobileKeys = tempKeys
    }

    private func information(`for` lock: BleDataHandler?) -> [String: Any]
    {
        guard let lock else { return [:] }
        return  [
            MMKLockDeviceInfoKey.accessErrorCodeKey.rawValue: lock.getAccessError(),
            MMKLockDeviceInfoKey.accessFlagsKey.rawValue: lock.getFlags(),
            MMKLockDeviceInfoKey.batteryStatusKey.rawValue: lock.getBatteryStatus() == BleBatteryStatus_OK ? "OK" : "LOW",
            MMKLockDeviceInfoKey.batteryVoltageKey.rawValue: lock.getBatteryVoltage() ?? "N/A"
        ]
    }

    // MARK: - LegicMobileSdk.NeonFileEventDelegate
    
    func readerReadNeonFileEvent(file: LegicMobileSdk.NeonFile, rfInterface: RfInterface)
    {
        guard let currentManager else {
            MRTMKDebugMessageHub.log(.saflok, nil, "currentManager is nil")
            return
        }

        MRTMKDebugMessageHub.log(.saflok, nil, "SAFLOK: Reader read event on file %@.", file)

        // Lock is expecting a TLV encoded payload, sending 0x000101 to trigger unlock.
        let messageData = NSData(bytes: [0x00, 0x01, 0x01] as [UInt8], length: 3) as Data
        do {
            try currentManager.sendLcMessageToReader(message: messageData, mode: .ENCRYPTED_MACED_FILE_KEYS, rfInterface: rfInterface)

            MRTMKDebugMessageHub.log(.saflok, nil, "LC message (Unlock) request sent")
        } catch {
            MRTMKDebugMessageHub.log(.saflok, error, "LC message (Unlock) sending failed")
        }
    }

    // MARK: - LegicMobileSdk.ReaderEventDelegate

    func readerLcMessageEvent(data: Data, mode: LcMessageMode, rfInterface: RfInterface)
    {
        print("LcMessage Event received")
        
        guard currentManager != nil else {
            MRTMKDebugMessageHub.log(.saflok, nil, "currentManager is nil")
            DispatchQueue.main.async {
                self.openDoorCompletionHandler?(false, nil, nil)
            }
            return
        }
        MRTMKDebugMessageHub.log(.saflok, nil, "Response received from reader")
        
        guard let handler = BleDataHandler(message: data) else {
            DispatchQueue.main.async {
                MRTMKDebugMessageHub.log(.saflok, nil, "Error creating BleDataHandler from Data 0,1,1")
                self.openDoorCompletionHandler?(false, nil, nil)
            }
            return
        }
        
        let lockHandlerDetails = information(for: handler)
        if handler.isAccessGranted() == false
        {
            var vendorDetails = lockHandlerDetails
            guard let code = vendorDetails[MMKLockDeviceInfoKey.accessErrorCodeKey.rawValue] as? Int,
                  let accessErrorCode = MMKDigitalKeySaflokErrorCode(rawValue: code)
            else {
                DispatchQueue.main.async {
                    MRTMKDebugMessageHub.log(.saflok, nil, "Error getting 'code' from vendor details")
                    self.openDoorCompletionHandler?(false, nil, nil)
                }
                return
            }
            vendorDetails[NSLocalizedDescriptionKey] = String(format: "BLE Handler: Access was NOT granted. %@",
                                                              errorMessageFromVendorWithErrorCode(errorCode: accessErrorCode))
            
            let vendorError = NSError.vendorError(MMKLockErrorOperationalDomain, code: code, userInfo: vendorDetails)
            let error = wrap(vendorError: vendorError)
            
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MRHVendorLockStateDeviceKeyCardFailedToReleaseLock, withInfo: vendorDetails, error: error)
            DispatchQueue.main.async {
                self.openDoorCompletionHandler?(false, error, lockHandlerDetails)
            }
            return
        }
        
        vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceKeyCardReleasedLock, withInfo: nil, error: nil)
        DispatchQueue.main.async {
            self.openDoorCompletionHandler?(true, nil, lockHandlerDetails)
        }
        MRTMKDebugMessageHub.log(.saflok, nil, "Access to lock has been granted: %@", lockHandlerDetails)
    }

    func readerReceivedReaderFoundReportEvent(readerFoundReport: ReaderFoundReport) {
        let rssi = readerFoundReport.getRssi()
        let report = readerFoundReport.description
        print("Report:", report)
        if !isReaderConnected && rssi >= minOpeningRssi {
            self.currentManager?.connectToReader(readerFoundReport: readerFoundReport, timeout: 10_000)
        }
    }
    
    func readerConnectEvent(identifier: UInt, mode: AddressingMode, readerType: UInt, readerUuid: UUID, rfInterface: RfInterface) {
        isReaderConnected = true
    }
    func readerConnectFailedEvent(sdkStatus: SdkStatus, readerUuid: UUID, rfInterface: RfInterface) {
        isReaderConnected = false
        MRTMKDebugMessageHub.log(.saflok, nil, "Reader failed to connect: %@", readerUuid.uuidString)
    }
    func readerDisconnectEvent(readerUuid: UUID, rfInterface: RfInterface) {
        isReaderConnected = false
    }
    // MARK: - Wrapper Methods / Error Handling

    /// Convert an SDK key to a generic MHRKey
    /// - Parameters:
    ///   - file: The LegicNeon SDK key
    private func createKey(from file: LegicMobileSdk.NeonFile) -> MHRKey?
    {
        let fileMetaData: [String: LegicMobileSdk.NeonFileMetaValue]? = file.getMetaData()
        guard let fileMetaData,
              let metaValue = fileMetaData[SaflokConstants.MetaDataKeyReservationNumberKey],
              let confirmationNumber = metaValue.getStringValue()
        else {
            MRTMKDebugMessageHub.log(.saflok, nil, "Error - Unable to get all info from file's metadata")
            return nil
        }
        let timeIssued: Date? = file.mrt_timestamp()
        let timeExpirationDate: Date? = file.mrt_checkoutTimestamp()

        // NOTE: LegicMobileSdk.NeonFile objects don't conform to NSCoding like the old SDK (WalletApplication) objects.
        // To remedy this, any deployed keys are grabbed from the SDK's local database on vendor start up.
        return MHRKey(vendorKeyObject: file,
                      keyName: confirmationNumber,
                      keyIssued: timeIssued,
                      keyExpiration: timeExpirationDate)
    }

    /// Performs translation of Legic Status error code to short string
    /// - Parameters:
    ///   - staterrorCodes: SDK error code to be translated to a String
    private func errorCodeToString(errorCode: LegicMobileSdk.SdkErrorCode) -> String
    {
        switch errorCode {
        case .OK: return "OK"
        case .GENERAL_ERROR: return "GENERAL_ERROR"
        case .UNREGISTER_WITH_BACKEND_FAILED: return "UNREGISTER_FAILED"
        case .SYNCHRONIZE_WITH_BACKEND_FAILED: return "SYNCHRONIZE_FAILED"
        case .REGISTRATION_WITH_BACKEND_FAILED: return "REGISTRATION_FAILED"
        case .SET_NEON_FILE_ACTIVE_FAILED: return "ACTIVATE_OR_DEACTIVATE_FILE_FAILED"
        case .PASSWORD_SEND_FAILED: return "PASSWORD_SEND_FAILED"
        case .LC_MESSAGE_SEND_FAILED: return "LC_MESSAGE_SEND_FAILED"
        case .REQUEST_ADD_NEON_FILE_FAILED: return "REQUEST_ADD_FILE_FAILED"
        case .REQUEST_REMOVE_NEON_FILE_FAILED: return "REQUEST_REMOVE_FILE_FAILED"
        case .SET_RF_INTERFACE_ACTIVE_FAILED: return "ACTIVATE_OR_DEACTIVATE_RF_INTERFACE_FAILED"
        default: return "UNKNOWN_ERROR_CODE"
        }
    }

    /// Performs translation of Legic Status enum to NSError
    /// - Parameters:
    ///   - status: SDK specific status to be translated to a String
    private func errorFromSdkStatus(status: LegicMobileSdk.SdkStatus) -> NSError?
    {
        // Errors will be wrapped and sent up. The below logs will not indacte the NSError.
        var vendorError: NSError?
        if status.isSuccess() == false
        {
            let reason: LegicMobileSdk.SdkErrorReason! = status.getReason()
            let errorReasonString: String = String(format: "An action failed with the following error: %@", errorCodeToString(errorCode: status.getError()))
            MRTMKDebugMessageHub.log(.saflok, nil, "%@", errorReasonString)

            switch reason.getReasonType()
            {
            case .SDK_ERROR:
                let sdkErrorString = String(format: "SDK internal error: You probably tried actions that are not allowed (unsupported interfaces, activation of non-deployed files, invalid data.)\n%@", reasonErrorToString(errorCode: reason.getSdkErrorCode()))
                MRTMKDebugMessageHub.log(.saflok, nil, "%@", sdkErrorString)

                let vendorDetails: [String: Any] = [NSLocalizedDescriptionKey: sdkErrorString]
                vendorError = NSError.vendorError(MMKLockErrorOperationalDomain, code: reason.getErrorCode(), userInfo: vendorDetails)
            case .BACKEND_ERROR:
                let backendErrorString = String(format: "Backend Error: This is usually caused by invalid configuration data (invalid mobileAppId), incorrect requests (wrong state, not registered) or by problems on the backend system.\n(LEGIC Connect): %@", reason.getErrorDescription())
                MRTMKDebugMessageHub.log(.saflok, nil, "%@", backendErrorString)

                let vendorDetails: [String: Any] = [NSLocalizedDescriptionKey: backendErrorString]
                vendorError = NSError.vendorError(MMKLockErrorOperationalDomain, code: reason.getErrorCode(), userInfo: vendorDetails)
            case .HTTP_ERROR:
                let httpErrorString = String(format: "HTTP error: This could be caused by connection or authentication problems, please check your configuration and/or your network settings.\n%@", reason.getErrorDescription())
                MRTMKDebugMessageHub.log(.saflok, nil, "%@", httpErrorString)

                let vendorDetails: [String: Any] = [NSLocalizedDescriptionKey: httpErrorString]
                vendorError = NSError.vendorError(MMKLockErrorOperationalDomain, code: reason.getErrorCode(), userInfo: vendorDetails)
            default:
                let invalidReason = String(format: "Unknown error reason: %@", reason.getErrorDescription())
                MRTMKDebugMessageHub.log(.saflok, nil, "%@", invalidReason)

                let vendorDetails: [String: Any] = [NSLocalizedDescriptionKey: invalidReason]
                vendorError = NSError.vendorError(MMKLockErrorOperationalDomain, code: reason.getErrorCode(), userInfo: vendorDetails)

            }
            MRTMKDebugMessageHub.log(.saflok, nil, "Full error: %@", reason)
        }
        return vendorError
    }

    // swiftlint:disable cyclomatic_complexity
    /// Performs translation of error codes (received by failures from unlocking) to error messages (provided by a document sent directly from the vendor)..
    /// - Parameters:
    ///   - errorCode: SDK specific error code to be translated to a String
    private func errorMessageFromVendorWithErrorCode(errorCode: MMKDigitalKeySaflokErrorCode) -> String
    {
        var errorDescription: String = ""
        // swiftlint:disable line_length
        switch errorCode {
            case .keyShutdown:
                errorDescription = "The lock is in shutdown cycle because 10 or more invalid keys were used. A valid key must be used to terminate shutdown mode."

            case .expirationInvalidValues:
                errorDescription = "Expiration Date and Time or New key Date and Time contain invalid values for month, date, hours or minutes (example: 25: 00, 4/31, etc.). Contact SAFLOK for assistance."

            case .lockLevelNonOperating:
                errorDescription = "Lock level is non‐operating for this key’s type. The key does not belong to this lock."

            case .keyNotMastered:
                errorDescription = "Key is not mastered into the lock. The key does not belong to this lock"

            case .noPassNumber:
                errorDescription = "Key does not have one of the 12 valid pass numbers required for the pass level."

            case .keyDateEarlierThanLock:
                errorDescription = "Key is an old key; its new key date is earlier than the lock’s key data. Replace the key with a current or new key."

            case .keyTimeEarlierThanLock:
                errorDescription = "Key is an old key; its new key time is earlier than the lock’s key data. Replace the key with a current or new key."

            case .sequenceNumberInvalid:
                errorDescription = "Key is an invalid key, lock level is batch and the key’s sequence number is invalid (not equal to 1‐32). Contact SAFLOK for assistance."

            case .keyDateTimeEarlierThanLock:
                errorDescription = "Key is an old key, its new key date and time is earlier than the lock’s key data. Replace key with a current or new key. "

            case .keySequenceNumberOlderThanLock:
                errorDescription = "Key is an old key, level has unlimited sequence range but key’s sequence number is older than the lock’s key data. Replace key with a current or new key. Use a re‐sequence key if necessary."

            case .keyLimitedSequence:
                errorDescription = "Key is an old key, level has limited sequence range (1‐15) but key’s sequence number is older than the lock’s key data. Replace key with a current or new key. Use a re‐sequence key if necessary."

            case .doorDeadBolted:
                errorDescription = "The key is a new key but the door is dead bolted and the new key cannot be accepted. If key is for a new guest, the room is still occupied. Assign new guest to another room."

            case .keyExpired:
                errorDescription = "The key is expired based on the lock’s clock date and time. Replace key with a duplicate key with a later expiration date and time."

            case .keyInhibited:
                errorDescription = "Key is current but key’s level is inhibited. Replace key with a new key."

            case .lockNotOperational:
                errorDescription = "The lock’s level is pass but it only operates during certain hours of the day and does not operate at this time of day"

            case .electronicLockout:
                errorDescription = "Key’s level is electronically locked out. If this key is a dual, electronic lock/unlock, inhibit level, or unlatch/latch key; it will not perform its function. The electronic unlock key must be used to remove the electronic lockout."

            case .lockDeadBolted:
                errorDescription = "Key is an opening key, but the lock is dead bolted and the key cannot override it."

            case .lowBatteryNoSpecialFunction:
                errorDescription = "Opening key, low battery lockout. Lock level for this key is locked out when a low battery condition exists; this key did not perform any special function and was not allowed to open the door. Use another master level key to open the door and replace the batteries."

            case .lowBatterySpecialFunction:
                errorDescription = "Opening key, low battery lockout. Lock level for this key is locked out when a low battery condition exists. This key did perform a special function (inhibit levels or electronic lock) but was not allowed to open the door. Use another master level key to open the door and replace the batteries."

            case .lowBatteryHassleNoSpecialFunction:
                errorDescription = "Opening key, low battery hassle. Lock level for this key is hassled when a low battery condition exists; this key did not perform any special function and was not allow to open the door. Use the key again to open the door. Replace the batteries."

            case .lowBatteryHassleSpecialFunction:
                errorDescription = "Opening key, low battery hassle. Lock level for this key is hassled when a low battery condition exists; this key did perform a special function (inhibit levels or electronic lock) but was not allowed to open the door. Use the key again to open the door and replace the batteries. "

            case .mainFunctionInvalid:
                errorDescription = "Key’s main function equals 3 (invalid). Contact SAFLOK for assistance."

            default:
                errorDescription = "Unmapped error code."

        }
        return errorDescription
    }
    // swiftlint:enable cyclomatic_complexity

    private func reasonErrorToString(errorCode: LegicMobileSdk.SdkErrorReasonSdkError) -> String
    {
        switch errorCode {
            case .OK: return "OK"
            case .BACKEND_COMMUNICATION_ERROR: return "BACKEND_COMMUNICATION_ERROR"
            case .BACKEND_CONFIGURATION_ERROR: return "BACKEND_CONFIGURATION_ERROR"
            case .NEON_FILE_IN_WRONG_STATE: return "NEON_FILE_IN_WRONG_STATE"
            case .NEON_FILE_NOT_FOUND: return "NEON_FILE_NOT_FOUND"
            case .GENERAL_ERROR: return "GENERAL_ERROR"
            case .RF_INTERFACE_NOT_REGISTERED: return "RF_INTERFACE_NOT_REGISTERED"
            case .LC_MESSAGE_QUEUE_FULL: return "LC_MESSAGE_QUEUE_FULL"
            case .NOT_STARTED: return "NOT_STARTED"
            case .PASSWORD_QUEUE_FULL: return "PASSWORD_QUEUE_FULL"
            case .SDK_NOT_REGISTERED: return "SDK_NOT_REGISTERED"
            case .WRONG_PARAMETER: return "WRONG_PARAMETER"
            default: return "UNKNOWN_REASON"
        }
    }

    /// - Returns: Result<Bool, Error> if SDK has been configured with correct credentials, NO if any errors occured.
    private func startSDKifNotStarted() -> Result<Bool, Error>
    {
        guard let currentManager else {
            return .failure(NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "LegicMobileSdkManager is nil"]))
        }
        var isStarted = false
        do {
            isStarted = try currentManager.isStarted()
            if !isStarted
            {
                MRTMKDebugMessageHub.log(.saflok, nil, "SDK starting...")
                do {
                    try currentManager.start(lcMobileAppId: SaflokConstants.SaflokAppId,
                                             lcTechUsername: SaflokConstants.SaflokTechUser,
                                             lcTechPassword: AppEnvironment.current.saflokKey,
                                             lcUrl: AppEnvironment.current.legicBaseUrl)

                    return .success(true)
                } catch {
                    MRTMKDebugMessageHub.log(.saflok, error, "Starting with credentials failed")
                    return .failure(error)
                }
            }
            return .success(true)
        }
        catch {
            MRTMKDebugMessageHub.log(.saflok, error, "SDK already running check failed")
            return .failure(error)
        }
    }

    /// - Returns: Result<Bool, Error> if SDK has been configured with correct credentials, NO if any errors occured.
    private func setLcProjectAdressingModeIfNotSet() -> Result<Bool, Error>
    {
        guard let currentManager else {
            let error = NSError.vendorError(MMKLockErrorOperationalDomain, code: -1, userInfo: [MMKLockErrorKey: "LegicMobileSdkManager is nil"])
            return .failure(error)
        }
        
        var isActive = false
        do {
            isActive = try currentManager.isLcProjectAddressingModeActive()
        }
        catch {
            MRTMKDebugMessageHub.log(.saflok, error, "Obtaining project address mode failed")
            return .failure(error)
        }

        if !isActive
        {
            do {
                try currentManager.setLcProjectAddressingModeActive(active: true)
            }
            catch {
                MRTMKDebugMessageHub.log(.saflok, error, "Setting project address mode failed")
                return .failure(error)
            }
        }
        
        do {
            isActive = try currentManager.isLcProjectAddressingModeActive()
        }
        catch {
            MRTMKDebugMessageHub.log(.saflok, error, "Obtaining project address mode failed")
            return .failure(error)
        }
        
        return .success(isActive)
    }

    override func translateFromVendorError(vendorCode: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode
    {
        if let error = translate(from: vendorCode) { // Check the first set of codes
            return error
        }
       
        var errorCode: MMKErrorCodex.MMKDigitalKeyOperationErrorCode = .genericUnknown

        guard let code = LegicMobileSdk.SdkErrorCode(rawValue: vendorCode) else {
            return errorCode
        }
        
        switch code {
            case .REQUEST_ADD_NEON_FILE_FAILED,
                 .SYNCHRONIZE_WITH_BACKEND_FAILED:
                errorCode = .downloadFailedSyncFailed

            case .SET_RF_INTERFACE_ACTIVE_FAILED:
                errorCode = .bleNotAvailable

            case .REGISTRATION_WITH_BACKEND_FAILED:
                errorCode = .registrationFailedVendorRequest

            case .SET_NEON_FILE_ACTIVE_FAILED,
                 .LC_MESSAGE_SEND_FAILED:
                errorCode = .unlockRequestLockPairing

            case    .GENERAL_ERROR,
                    .LC_MESSAGE_TO_BACKEND_FAILED,
                    .PASSWORD_SEND_FAILED,
                    .REQUEST_REMOVE_NEON_FILE_FAILED,
                    .UNREGISTER_WITH_BACKEND_FAILED:
                errorCode = .generic
                
            default:
                break
        }
        
        return errorCode
    }

    private func translate(from vendorCode: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode?
    {
        // NOTE: Translations for these codes should be revisited with E_LegicMobileSdkErrorReasonSdkError
        // ErrorCode and ReasonSdk enums share integer values for their enums and can't be used here.
        // ReasonSDK enums should be converted to equivalent .E_LegicMobileSdkErrorCode or MRTSaflokErrorCode types.

        var errorCode: MMKErrorCodex.MMKDigitalKeyOperationErrorCode?
        guard let code = MMKDigitalKeySaflokErrorCode(rawValue: vendorCode)
        else {
            return nil
        }
        switch code  {
            case .electronicLockout,
                    .keyShutdown:
                errorCode = .unlockRequestLockIsOffline

            case .lowBatteryNoSpecialFunction,
                    .lowBatterySpecialFunction,
                    .lowBatteryHassleNoSpecialFunction,
                    .lowBatteryHassleSpecialFunction:
                errorCode = .unlockRequestLowBattery

            case .lockNotOperational:
                errorCode = .unlockRequestLockHasRestrictedHours

            case .doorDeadBolted,
                    .lockDeadBolted:
                errorCode = .unlockRequestBoltLatched

            case .keyDateEarlierThanLock,
                    .keyDateTimeEarlierThanLock,
                    .keyExpired,
                    .keyLimitedSequence,
                    .keySequenceNumberOlderThanLock,
                    .keyTimeEarlierThanLock,
                    .sequenceNumberUsed:
                errorCode = .unlockRequestKeyExpired

            case .keyNotMastered,
                    .lockLevelNonOperating:
                errorCode = .unlockRequestIncorrectLock

            case .expirationInvalidValues,
                    .mainFunctionInvalid,
                    .sequenceNumberInvalid:
                errorCode = .unlockRequestContactVendor

            case .keyInhibited,
                    .noPassNumber:
                errorCode = .unlockRequestInvalidKey

            case .registrationOutOfSync:
                errorCode = .downloadFailedSyncFailed
        }
        
        return errorCode
    }

    private func wrapVendorError(from sdkStatus: LegicMobileSdk.SdkStatus) -> NSError?
    {
        guard let vendorError = errorFromSdkStatus(status: sdkStatus) else
        {
            return nil
        }
        return wrap(vendorError: vendorError)
    }
}

fileprivate extension LegicMobileSdk.NeonFile
{
    func mrt_checkoutTimestamp() -> Date?
    {
        let checkoutTimestampString = getMetaDataStringValue(SaflokConstants.MetaDataKeyCheckoutDateKey)
        return DateFormatter.mrt_keyVendorFormatter(from: "yyyy-MM-dd HH:mm:ss").date(from: checkoutTimestampString)
    }

    func mrt_timestamp() -> Date?
    {
        let checkoutTimestampString = getMetaDataStringValue(SaflokConstants.MetaDataKeyTimeStampKey)
        return DateFormatter.mrt_keyVendorFormatter(from: "yyyy-MM-dd HH:mm:ss").date(from: checkoutTimestampString)

    }
}

// MARK: - Vault Saflok Key
public struct SaflokKey: AppEnvironmentKey {
    public static var defaultValue: String = ""
    public static var storageKey: String = "SAFLOK_KEY"
}

public extension AppEnvironment {
    var saflokKey: String {
        self[SaflokKey.self]
    }
}

public struct LegicBaseUrl: AppEnvironmentKey {
    public static var defaultValue: String = ""
    public static var storageKey: String = "LEGIC_BASE_URL"
}

public extension AppEnvironment {
    var legicBaseUrl: String {
        self[LegicBaseUrl.self]
    }
}
