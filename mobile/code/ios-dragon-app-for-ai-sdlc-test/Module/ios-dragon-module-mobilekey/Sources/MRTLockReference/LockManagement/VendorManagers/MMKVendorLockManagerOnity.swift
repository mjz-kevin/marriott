//
//  MRTVendorLockManagerOnity.swift
//  Marriott
//
//  Created by Stephen Cartwright on 7/28/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation
import TRFramework

private enum OnityConstants
{
    static let kOnityGlobalDevicePin = "1234"
    #if PROD
    static let kOnitySyncDnsUrl = "key.directkey.net"
    #else
    static let kOnitySyncDnsUrl = "dkintekey.keytest.net"
    #endif
    
    static let dateFormatter = DateFormatter.mrt_keyVendorFormatter()
    
    static let generationDateKey: String = "KeyGenerationDate"
    static let generationDateFormat: String = "yyyy-MM-dd'T'HH:mm:ssZ"
    static let expirationDateKey: String = "KeyExpirationDate"
    static let notificationSyncKey = "TRSyncNotificationKeySyncRequest"
    static let confirmationNumberKey = "ConfirmationNumber"
}

public extension DateFormatter
{
    static func mrt_keyVendorFormatter(from format: String = "yyyy-MM-dd'T'HH:mm:ssZ") -> Self
    {
        let dateFormatter = Self()
        dateFormatter.locale = .posixUS
        dateFormatter.dateFormat = format
        dateFormatter.timeZone = TimeZone(abbreviation: "UTC") // GMT was renamed to UTC
        var calendar: Calendar = .gregorianUTC
        calendar.locale = .posixUS
        calendar.timeZone = dateFormatter.timeZone
        dateFormatter.calendar = calendar
        
        return dateFormatter
    }
}

public extension String
{
    func asKeyVendorUTCDate(from formatter: DateFormatter = DateFormatter.mrt_keyVendorFormatter()) -> Date?
    {
        return formatter.date(from: self)
    }
}

@objcMembers
final class MMKVendorLockManagerOnity: MMKVendorLockManagerBase
{
    private var isRegistered = false
    private var isOpeningDoor = false
    
    private var activeKeyToOpen: MHRKey?
    private var doorOpenCompletionBlock: MMKVendorOpenDoorCompletionHandler?
    
    private let watchRSSI = -85
    private let phoneRSSI = -65
    
    private let credentialStorage = OnityMKCredentialStorage() // Instantiation auto syncs

    private lazy var initalizedSDK: Error? = {
        var options = [AnyHashable: Any]()
        return TRFramework.initWithPassword(OnityConstants.kOnityGlobalDevicePin,
                                            options: options)
    }()
    
    // If this only runs once, and fails, but later can update... problems?
    private var deviceRegisteredID: String? = {
        do {
            return try MRTKeyManager.deviceUUID()
        }
        catch {
            MRTMKDebugMessageHub.log(.onity, error, "Issue obtaining the device ID")
        }
        
        return nil
    }()
    
    override func deviceRegisteredId() -> String? {
        return deviceRegisteredID
    }
    
    convenience init() {
        self.init(vendorLockType: .onity)
    }
    
    override init(vendorLockType: MRTLockVendorType)
    {
        super.init(vendorLockType: vendorLockType)
        hasStarted = false
    }
    
    override func start()
    {
        guard !hasStarted else {
            return
        }
        
        let initializedSDKError = initalizedSDK
        var nextState: MHRVendorLockState = .MHRVendorLockStateDeviceFailedToInitialize

        guard let vendorLockDelegate else {
            return
        }
        
        var wrappedError: NSError?
        if let error = initializedSDKError as? NSError {
            wrappedError = wrap(vendorError: error)
        }
        if initalizedSDK == nil // No error, continue setup
        {
            hasStarted = true
            nextState = .MHRVendorLockStateDeviceReady
            
            var token: Any?
            token = NotificationCenter.default.addObserver(forName: NSNotification.Name.TRFrameworkAutoSyncEnded, object: nil, queue: nil)
            { [weak self] note in
                guard let self else {
                    return
                }
                
                let error = note.object as? NSError
                
                MRTMKDebugMessageHub.log(.onity, error, "TRFrameworkAutoSyncEndedNotification: Note = %@", note as NSNotification)
                
                if let request = note.userInfo?[OnityConstants.notificationSyncKey] as? TRSyncRequest {
                    self.handleSyncCompleted(request, completed: error == nil, vendorError: error)
                }
                
                NotificationCenter.default.removeObserver(token as Any)
            }
        }
        
        vendorLockDelegate.vendorLockManager(self, changedTo: nextState, withInfo: nil, error: wrappedError)
    }
    
    override func stop()
    {
        hasStarted = false
    }
    
    override func populateMobileKeys(completion: ((Bool) -> Void)!)
    {
        MRTMKDebugMessageHub.log(.onity, nil, "Populating...")
        
        if let framework = TRFramework.shared(),
           framework.activeSyncRequest == nil
        {
            // Populate
            let request = setupSyncRequest(TRSyncTypeCredentials)
            framework.requestSync(withServer: request)
            
            completion(false)
            MRTMKDebugMessageHub.log(.onity, nil, "No active syncs found. Now syncing with Onity server...")
        }
        else
        {
            // Can't sync
            completion(true)
            MRTMKDebugMessageHub.log(.onity, nil, "Active sync found. Finishing operation...")
        }
    }
    
    override func userDefaultStorage() -> String! {
        return "Onitykeys"
    }
    
    override func openDoor(withReservationNumber confirmationNumber: String!, issuedDate: Date!, openingDevice: MHROpeningDevice = .phone, withCompletionBlock completionBlock: MHRVendorOpenDoorCompletionHandler!)
    {
        guard activeKeyToOpen == nil else {
            return
        }
        self.openingDevice = openingDevice
        let match = mostRecentKeyMatching(confirmationNumber: confirmationNumber, issuedDate: issuedDate)
        
        switch match
        {
            case .success(let key):
                isOpeningDoor = false
                doorOpenCompletionBlock = completionBlock
                activeKeyToOpen = key
            case .failure(let error):
                completionBlock(false, wrap(vendorError: error as NSError), nil)
                return
        }
        
        let request = setupDiscoveryRequest()
        TRFramework.shared()?.startDiscovery(request)
    }

    override func sdkVersion() -> String {
        return TRFramework.versionString()
    }
    
    override func stopOpenDoor()
    {
        guard activeKeyToOpen != nil else {
            return
        }
        
        TRFramework.shared()?.stopDiscovery()
        resetOpenDoorContext()
    }
    
    private func verifyKey(`for` lock: TRDevice) -> Bool
    {
        guard let confirmationNumber = lock.metaData[OnityConstants.confirmationNumberKey]
        else {
            return false
        }
        
        let found = mostRecentKeysMatching(confirmationNumber: confirmationNumber).first
        {
            guard let potentialLockName = $0.vendorKeyObject as? String else { return false }
            // In the ObjC framework, we used the runtime to add a property 'roomNumber'
            // that was encoded and set with the deviceName.
            /*
             - (void)_mrt_encodeWithCoder:(NSCoder *)encoder {
                 if(self.deviceName)
                 {
                     self.roomNumber = self.deviceName;
                     [encoder encodeObject:self.roomNumber forKey:@"roomNumber"];
                 }
             }
             */
            return lock.deviceName == potentialLockName
        }
        
        return found != nil
    }
    
    override func registerDevice(_ deviceId: Any!, passingUserInfo userInfo: [AnyHashable: Any]! = [:])
    {
        super.registerDevice(deviceId, passingUserInfo: userInfo)
        
        MRTMKDebugMessageHub.log(.onity, nil, "Token: %@, Pin: %@", handshakeToken.uppercased(), OnityConstants.kOnitySyncDnsUrl)
        
        TRFramework.shared()?.setAuthorizationCode(handshakeToken,
                                                   syncUrl: OnityConstants.kOnitySyncDnsUrl,
                                                   pinCode: OnityConstants.kOnityGlobalDevicePin)
                                                    { [weak self] vendorError in
            MRTMKDebugMessageHub.log(.onity, vendorError, "Framework authorization code has been set.")
            
            guard let self,
                  let vendorLockDelegate = self.vendorLockDelegate
            else {
                MRTReportErrorOnce(NSError(domain: MMKLockErrorVendorDomain as String, code: -1, userInfo: [MMKLockErrorKey: "Can't register device; lock delegate can't change to next state.. it is nil"]) as Error)
                MRTMKDebugMessageHub.log(.onity, vendorError, "Can't register device; lock delegate can't change to next state.. it is nil")
                return
            }
            
            var nextState: MHRVendorLockState = .MHRVendorLockStateDeviceSuccessfullyRegistered
            
            guard let vendorError = vendorError as? NSError
            else {
                // Successful
                isRegistered = true
                vendorLockDelegate.vendorLockManager(self, changedTo: nextState, withInfo: nil, error: nil)
                return
            }
            
            nextState = .MHRVendorLockStateDeviceFailedRegistration
            
            /*
             * The reason behind removing the authorization after a TRFrameworkErrorAlreadyAuthorized error
             * 1- We have a registered device
             * 2- We proceed to re-register, since we have a new source of maintaining registered devices
             * 3- We request a token from Onity. This causes Onity to invalidate the current registration
             * 4- We proceed to use the previous token to register with it. Onity returns TRFrameworkErrorAlreadyAuthorized Error
             * This leaves the current registration invalidated and no new registration was performed. Any subsequent
             * operation will return a TRFrameworkErrorAuthorizationInvalidated error, forcing unregistration, so we
             * proceed to unregister immediately if we get the TRFrameworkErrorAlreadyAuthorized error.
             */
            
            if vendorError.domain == kTRFrameworkErrorDomain &&
                (vendorError.code == TRFrameworkErrorAlreadyAuthorized.rawValue ||
                 vendorError.code == TRFrameworkErrorAuthorizationInvalidated.rawValue)
            {
                unregisterDevice()
            }
            else
            {
                vendorLockDelegate.vendorLockManager(self, changedTo: nextState, withInfo: nil, error: self.wrap(vendorError: vendorError))
            }
        }
    }
    
    override func unregisterDevice()
    {
        TRFramework.shared()?.removeAuthorization { [weak self] vendorError in
            
            MRTMKDebugMessageHub.log(.onity, vendorError, "Framework authorization code has been removed.")
            
            guard let self else {
                MRTMKDebugMessageHub.log(.onity, vendorError, "Can't unregister device; lock delegate can't change to next state.. it is nil")
                return
            }
            
            if let vendorError
            {
                let error = self.wrap(vendorError: vendorError as NSError)
                self.vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedUnregistration, withInfo: nil, error: error)
            }
            else {
                isRegistered = false
                self.vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceSuccessfullyUnregistered, withInfo: nil, error: nil)
            }
        }
    }
    
    override func isEndpointSetupComplete() -> Bool
    {
        return deviceRegisteredID != nil && (TRFramework.shared()?.isAuthorized() ?? false)
    }
    
    private func setupDiscoveryRequest() -> TRDiscoveryRequest
    {
        let discoveryRequest = TRDiscoveryRequest()
        
        discoveryRequest.discoveryStartedCallback = { [weak self] request in
            self?.handleDiscoveryStarted(request)
        }
        
        discoveryRequest.discoveryEndedCallback = { [weak self] request in
            self?.handleDiscoveryEnded(request)
        }
        
        discoveryRequest.errorEncounteredCallback = { [weak self] request, discoveryHalted, error in
            self?.handleDiscovery(request, discoveryHalted: discoveryHalted, error: error as NSError)
        }
        
        discoveryRequest.nearbyDevicesChangedCallback = { [weak self] request, devices in
            self?.handleNearbyDevicesChanged(request, listOfDevices: devices)
        }
        
        return discoveryRequest
    }
    
    private func setupSyncRequest(_ type: TRSyncType) -> TRSyncRequest
    {
        let syncRequest = TRSyncRequest(syncType: type)
        
        syncRequest.syncCompletedCallback = { [weak self] request, syncCompleted, error in
            self?.handleSyncCompleted(request, completed: syncCompleted, vendorError: error)
        }
        
        return syncRequest
    }
    
    private func handleDiscoveryStarted(_ request: TRDiscoveryRequest)
    {
        MRTMKDebugMessageHub.log(.onity, nil, "Started")
    }
    
    private func handleDiscoveryEnded(_ request: TRDiscoveryRequest)
    {
        MRTMKDebugMessageHub.log(.onity, nil, "Ended")
    }
    
    private func handleDiscovery(_ request: TRDiscoveryRequest,
                                 discoveryHalted: Bool,
                                 error: Error)
    {
        MRTMKDebugMessageHub.log(.onity, error, "Discovery \(discoveryHalted ? "could not finish" : "finished")")
        
        if let vendorLockDelegate
        {
            let wrappedError = wrap(vendorError: error as NSError)
            vendorLockDelegate.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToPresentKeyCard, withInfo: nil, error: wrappedError)
        }
        
        resetOpenDoorContext()
    }
    
    private func handleNearbyDevicesChanged(_ request: TRDiscoveryRequest, listOfDevices: [TRDevice])
    {
        MRTMKDebugMessageHub.log(.onity, nil, "Nearby devices changed. %ld nearby.", listOfDevices.count)
        
        guard !listOfDevices.isEmpty else {
            return
        }
        
        _ = objcSyncronized(self)
        {
            let potentialLocks = updatedLocks(listOfDevices)
            
            let foundDoors = findDoors(with: potentialLocks.values.compactMap { $0 },
                                       proximityFilter: isInRangeOf,
                                       verifyFilter: canOpenDoor)
            
            guard let foundDoors else {
                MRTMKDebugMessageHub.log(.onity, nil, "No doors/locks found.")
                return self
            }
            
            foundDoors.forEach { [weak self] device in
                if let self {
                    self.openDoorIfPossible(with: device, request: request)
                }
            }

            return self
        }
    }
    
    private func findDoors(with locks: [TRDevice],
                           proximityFilter: (TRDevice) -> Bool,
                           verifyFilter: (TRDevice) -> Bool) -> [TRDevice]?
    {
        guard let confirmationNumber = activeKeyToOpen?.name else {
            MRTMKDebugMessageHub.log(.onity, nil, "Active key not found")
            return nil
        }
        
        return locks.filter { lock in
            return lock.metaData[OnityConstants.confirmationNumberKey] == confirmationNumber &&
            proximityFilter(lock) &&
            verifyFilter(lock)
        }
        .compactMap { $0 }
    }

    private func isInRangeOf(_ lock: TRDevice) -> Bool
    {
        guard let rssiValue = lock.lastRSSIValue?.intValue else {
            MRTMKDebugMessageHub.log(.onity, nil, "RSSI value not found")
            return false
        }
        /* There was a long series of complicated steps in the ObjC version to compare
         * values for this RSSI threshold value, with a default of -60 when nothing matched.
         * It was untenable, and will/should not be supported going forward.
         */
        return rssiValue >= (openingDevice == .watch ? watchRSSI : phoneRSSI)
    }
    
    private func canOpenDoor(with lock: TRDevice) -> Bool {
        return !isOpeningDoor && verifyKey(for: lock)
    }
    
    private func openDoorIfPossible(with lock: TRDevice, request: TRDiscoveryRequest)
    {
        guard canOpenDoor(with: lock) else {
            MRTMKDebugMessageHub.log(.onity, nil, "Cannot open door with key")
            return
        }
        
        isOpeningDoor = true
        
        // Discovery needs to be stopped in order for the unlock request to proceed; weird restriction on the SDK side
        TRFramework.shared()?.stopDiscovery()
        
        let completionBlock = doorOpenCompletionBlock

        TRFramework.shared()?.primaryOpen(DKPrimaryOpenRequest(lock, authentication: DKOperationAuthentication.userPin(OnityConstants.kOnityGlobalDevicePin), updateRtcIfNeeded: true))
        {
            [weak self] response in
            
            let success = response.error == nil
            
            MRTMKDebugMessageHub.log(.onity, response.error, "Door open was \(success ? "" : "not") successful. Device: %@", response.request.device)

            guard let self else {
                MRTMKDebugMessageHub.log(.onity, nil, "self is nil")
                return
            }

            var wrappedError: NSError?

            if let vendorLockDelegate
            {
                if let error = response.error as? NSError {
                    wrappedError = self.wrap(vendorError: error)
                }
                let nextState: MHRVendorLockState = wrappedError == nil ?
                    .MHRVendorLockStateDeviceKeyCardReleasedLock : .MRHVendorLockStateDeviceKeyCardFailedToReleaseLock

                vendorLockDelegate.vendorLockManager(self, changedTo: nextState, withInfo: nil, error: wrappedError)
            }

            completionBlock?(success, wrappedError, self.information(for: response.request.device))

            if !success
            {
                MRTMKDebugMessageHub.log(.onity, nil, "Restarting discovery...")
                self.restartDiscovery(request)
            }
        }
                                          
    }
    
    private func updatedLocks(_ locks: [TRDevice]) -> [String: TRDevice]
    {
        var reduce = [String: TRDevice]()
        locks.forEach { device in
            
            if let oldLock = reduce[device.deviceName],
               let oldTimeDate = oldLock.metaData[OnityConstants.generationDateKey]?.asKeyVendorUTCDate(),
               let newTimeDate = device.metaData[OnityConstants.generationDateKey]?.asKeyVendorUTCDate()
            {
                // If the current device date is newer than the old date OR
                // the dates are the same but the current device permission is higher, update
                let currentDateIsLater = oldTimeDate.compare(newTimeDate) == .orderedAscending
                let sameDateHigherPermission = (currentDateIsLater && oldLock.permissionId.intValue < device.permissionId.intValue)
                if currentDateIsLater || sameDateHigherPermission
                {
                    reduce[device.deviceName] = device
                }
            }
            else { // Nothing yet, set it
                reduce[device.deviceName] = device
            }
        }
        
        return reduce
    }
    
    // swiftlint:disable collection_alignment
    private func information(`for` lock: TRDevice?) -> [String: Any]
    {
        guard let lock else { return [:] }
        
        return [MRTLockNameKey: lock.deviceName,
        MRTLockSerialNumberKey: lock.serialNumber,
       MRTLockBatteryStatusKey: lock.brokerBatteryCapacity() ?? "N/A"]
    }
    
    private func handleSyncCompleted(_ request: TRSyncRequest, completed: Bool, vendorError: Error?)
    {
        MRTMKDebugMessageHub.log(.onity, vendorError, "Sync \(completed ? "" : "did not") complete.")
        
        if let vendorError = vendorError as NSError?
        {
            vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: wrap(vendorError: vendorError))
            return
        }

        // See how this version works; may need to go to paged version of reservation count >10?
        TRFramework.shared()?.listAuthorizedDevices { [weak self] devices, error in
            
            guard let self else {
                MRTMKDebugMessageHub.log(.onity, nil, "self is nil")
                return
            }
            
            if let error = error as? NSError
            {
                self.vendorLockDelegate?.vendorLockManager(self, changedTo: .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: wrap(vendorError: error))
                return
            }
            
            guard !devices.isEmpty else {
                MRTMKDebugMessageHub.log(.onity, nil, "No devices found")
                return
            }
            
            let activeStayKeyFound = assignKeysAndFindNewKey(from: devices)
            
            self.vendorLockDelegate?.vendorLockManager(self, changedTo: activeStayKeyFound ?
                .MHRVendorLockStateDeviceReceivedKeyCard : .MHRVendorLockStateDeviceFailedToReceiveKeyCard, withInfo: nil, error: nil)
        }
    }
    
    private func assignKeysAndFindNewKey(from devices: [TRDevice]) -> Bool
    {
        var activeStayKeyFound = false
        
        mobileKeys = devices.map
        {
            [weak self] device in
            
            let confirmationNumber = device.metaData[OnityConstants.confirmationNumberKey]
            let timeIssuedString = device.metaData[OnityConstants.generationDateKey]
            let timeExpirationString = device.metaData[OnityConstants.expirationDateKey]
            
            var newKey: MHRKey?
            if  let confirmationNumber,
                let timeIssuedDate = timeIssuedString?.asKeyVendorUTCDate(),
                let timeExpirationDate = timeExpirationString?.asKeyVendorUTCDate()
            {
                newKey = MHRKey(vendorKeyObject: device.deviceName, keyName: confirmationNumber, keyIssued: timeIssuedDate, keyExpiration: timeExpirationDate)
                
                if let hostConfirmationCode = self?.hostConfirmationCode, confirmationNumber.hasPrefix(hostConfirmationCode) {
                    activeStayKeyFound = true
                }
            }
            
            return newKey
        }
        .compactMap { $0 }
        
        return activeStayKeyFound
    }
    
    private func resetOpenDoorContext()
    {
        doorOpenCompletionBlock = nil
        activeKeyToOpen = nil
        isOpeningDoor = false
    }
    
    private func restartDiscovery(_ request: TRDiscoveryRequest)
    {
        TRFramework.shared()?.startDiscovery(request)
        isOpeningDoor = false
    }
    
    private static let errorMapping: [TRFrameworkError: MMKErrorCodex.MMKDigitalKeyOperationErrorCode] = [
        TRFrameworkErrorAlreadyAuthorized: .registrationDeviceAlreadyRegistered,
        TRFrameworkErrorAuthorizationInvalidated: .registrationDeviceRegistrationRevoked,
        TRFrameworkErrorServerTimeout: .failedServerTimeout,
        TRFrameworkErrorSyncFailure: .downloadFailedSyncFailed,
        TRFrameworkErrorDeviceCredentialsNotFound: .downloadFailedSyncFailed,
        TRFrameworkErrorOpenDeviceCardDataNotAccepted: .unlockRequestInvalidKey,
        TRFrameworkErrorTimeValidationFailed: .unlockRequestInvalidKey,
        TRFrameworkErrorDeviceCommunicationFailure: .unlockRequestLockPairing,
        TRFrameworkErrorDeviceConnectionFailure: .unlockRequestLockPairing,
        TRFrameworkErrorPrivacyModeEnabled: .unlockRequestBoltLatched,
        TRFrameworkErrorAccessHourRestriction: .unlockRequestLockHasRestrictedHours,
        TRFrameworkErrorBTLENotSupported: .bleNotAvailable,
        TRFrameworkErrorBTLEOff: .bleNotAvailable,
        TRFrameworkErrorBTLEDisconnected: .bleNotAvailable,
        TRFrameworkErrorUndefined: .genericUnknown,
        TRFrameworkErrorIncorrectAccessCode: .registrationInvalidCode,
        TRFrameworkErrorApiNotInitialized: .generic,
        TRFrameworkErrorSyncActive: .generic,
        TRFrameworkErrorDeviceActive: .generic,
        TRFrameworkErrorDiscoveryCancelled: .generic,
        TRFrameworkErrorInvalidParam: .generic,
        TRFrameworkErrorSerialNumberDisabled: .generic,
        TRFrameworkErrorInitFailureIncorrectPassword: .generic,
        TRFrameworkErrorIncorrectPinCode: .generic,
        TRFrameworkErrorBrokerLockout: .generic,
        TRFrameworkErrorBrokerMaintenanceRequired: .generic,
        TRFrameworkErrorRemoteRtcUpdateDownloadFailed: .generic,
        TRFrameworkErrorInvalidApiCall: .generic,
        TRFrameworkErrorUndefinedDeviceFailure: .generic,
        TRFrameworkErrorHostCommandNotSupported: .generic,
        TRFrameworkErrorUserCancelled: .generic,
        TRFrameworkErrorDeviceCommandPending: .generic,
        TRFrameworkErrorInsufficientKeychainPermissions: .generic,
        TRFrameworkErrorPostFlashDiscoveryFailed: .generic,
        TRFrameworkErrorPostFlashVersionCheckFailed: .generic,
        TRFrameworkErrorBadPin: .generic,
        TRFrameworkErrorTransferNotAllowed: .generic,
        TRFrameworkErrorLicenseNotFound: .generic,
        TRFrameworkErrorIncorrectModuleCode: .generic,
    ]
    
    private func translate(from vendorErrorCode: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode
    {
        return Self.errorMapping[TRFrameworkError(UInt32(vendorErrorCode))] ?? .genericUnknown
    }
    
    override func translateFromVendorError(vendorCode: Int) -> MMKErrorCodex.MMKDigitalKeyOperationErrorCode
    {
        return translate(from: vendorCode)
    }
}

extension TRFrameworkError: Swift.Hashable
{
    static func == (lhs: TRFrameworkError, rhs: TRFrameworkError) -> Bool {
        return lhs.rawValue == rhs.rawValue
    }
    
    public func hash(into hasher: inout Hasher) {
        hasher.combine(self.rawValue)
    }
}

extension UInt32 {
    func asInt() -> Int {
        return Int(self)
    }
}

// @synchronized(blah) replacement
// closures are nonescaping by default in swift 3 +
// What thread does this need to be on?
func objcSyncronized<T>(_ obj: T,
                        _ closure: () throws -> T) rethrows -> T
{
    do {
        objc_sync_enter(obj)
    }
    defer {
        objc_sync_exit(obj)
    }
    
    return try closure()
}
