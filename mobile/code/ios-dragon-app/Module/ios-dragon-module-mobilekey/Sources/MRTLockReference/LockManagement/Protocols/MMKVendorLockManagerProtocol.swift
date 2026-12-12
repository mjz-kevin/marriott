//
//  MMKVendorLockManagerProtocol.swift
//  Marriott
//
//  Created by Rod Spears on 7/27/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//
//  Marriott Guest Services
//
// Objective-C
//  Created by Adam Jones on 2/26/15.
//
//  Change Log:
//    01/10/2016; W. Ryan Walker; Added support to manage device registrations + callback block.
//    07/27/2023; Rod Spears Converted to Swift
//
// Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation

/// Enum that defines the BLE lock vendor type.
public enum MMKLockVendorType: Int {
    private static let noneMPG = "None"
    private static let vingMPG = "Ving"
    private static let saflokMPG = "Saflok"
    private static let onityMPG = "Onity"

    case none = 0   // specific to properties that do not currently support any BLE lock vendor
    case saflok = 2   // specific to Kaba
    case ving = 4   // specific to Ving
    case onity = 8  // specific to Onity

    var title: String {
        switch self {
        case .none: return Self.noneMPG
        case .saflok: return Self.saflokMPG
        case .ving: return Self.vingMPG
        case .onity: return Self.onityMPG
        }
    }
    
    static func vendorType(from type: String) -> MMKLockVendorType {
        switch type {
        case saflokMPG: return .saflok
        case vingMPG: return .ving
        case onityMPG: return .onity
        default:
            return .none
        }
    }
    
    init(_ mrtLockVendorType: MRTLockVendorType)
    {
        guard let mmkVendor = MMKLockVendorType(rawValue: mrtLockVendorType.rawValue) else {
            self = MMKLockVendorType.none
            return
        }
        self = mmkVendor
    }
}

/// Enum that defines response codes that may be generated for an open door failure; vendor agnostic, the vendor
/// lock manager classes must interpret any unlock failure events and attempt to set the openDoorFailureCode
/// property with a value that corresponds to one of the following choices.
public enum MMKOpenDoorFailureCode: Int {
    case unknown             // open door attempt failed, unknown reason
    case failed              // open door attempt failed, no specific reason
    case busy                // open door attempt failed, some process was busy, hardware or software
    case lockHardware        // open door attempt failed, lock hardware issue
    case bluetooth           // open door attempt failed, bluetooth issue
    case lockNotFound        // open door attempt failed, lock wasn't found
    case network             // open door attempt failed, network failure
    case operationNotAllowed // open door attempt failed, operation not allowed
    case invalidKey          // open door attempt failed, invalid key
}

public enum MMKOpeningDevice: Int {
    case phone             // the guest is presenting the phone to open the door
    case watch              // the guest is presenting the watch to open the door
}


public typealias MMKVendorDeviceRegistrationCompletionHandler = ([String: Any], NSError) -> Void
// TODO: let's add implicit argument labels
public typealias MMKVendorOpenDoorCompletionHandler = (Bool, NSError?, [String: Any]?) -> Void

/// Protocol that defines a common type for BLE lock vendor SDKs.  Each vendor SDK should be 'wrapped' in a manager
/// class that conforms to this protocol.  This will help ensure that the behavior is consistent for any vendor SDK.
public protocol MMKVendorLockManagerProtocol {

    var deviceId: String { get set }
    var handshakeToken: String { get set }
    var hostConfirmationCode: String { get set }
    var hostPropertyCode: String { get set }
    var timestampIssued: Date? { get set }
    var isRunning: Bool { get set }
    var lockType: MMKLockVendorType { get set }
    var lockDelegate: MMKVendorLockDelegate? { get set }

    /// All @see MHRKey key(s) available for display to the user interface or for performing an unlock.

    var mobileKeys: [MHRKey] { get set }


    /// For any open door failure, this code will contain the reason code as defined by the @see MMKOpenDoorFailureCode enumeration.
    /// The vendor-specific implementation is responsible for translating the vendor error code and assigning the correct MMKOpenDoorFailureCode.
    var openDoorFailure: MMKOpenDoorFailureCode { get set }

    /// If the target vendor requires the device to register in order to gain access to desired features the
    /// subclass should implement this method to manage the registration process. This method's implementation
    /// should be non-blocking and call the supplied completion block to send feedback to the caller.
    /// - Parameters:
    ///   - deviceId: UUID or unique identifier that will identify the device.
    ///   - userInfo: holds user defined params required by the target vendor's registration process.
    func registerDevice(deviceId: String, passingUserInfo userInfo: [String: Any]) // Fix me - DeviceId is a UUID String?


    /// Returns the number of failed unlock attempts and optionally increments the count.  This method is used to track
    /// critical failures so that future unlock attemps can be prevented, once a threshold has been reached.
    /// - Parameters:
    ///   - shouldIncrement: Set to YES or NO to indicate whether the failed unlock attempts counter should be incremented.
    /// - Returns: the number of current unlock attempt failures.
    func getUnlockAttemptFailuresWithIncrement(shouldIncrement: Bool) -> Int


    /// Resets the counter for failed unlock attempts.  Usually this will be called when there is a successful unlock.
    func resetUnlockAttempts()

    /// Should be called on the BLE Lock Manager to ensure that the vendor SDK is properly intiialized to receive messages.
    func start()

    /// Each vendor SDK will behave differently.  Calling this method will generally deallocate the SDK manager instance.
    /// Make sure the start method is called again before interacting with the vendor SDK manager.
    func stop()

    /// Populate all mobile keys that are usable for the device.  Vendors treat the idea of keys differently so it's possible
    /// that some keys aren't usable for the target hotel configuration.  For example, some keys may be either active, inactive,
    /// deployed, availale, etc.  The specific vendor implementation should make sure to filter the selection of keys so
    /// that any single key is usable on a valid BLE lock.
    /// Important: This method call will generate the keys.  In order to maintain consistency across varying vendor implementations,
    /// this method should always end by setting the mobileKeys property.  The mobileKeys property will always contain the latest
    /// collection of usable mobile keys for a vendor implementation.
    /// - Parameters:
    ///   - with: async completion block
    func populateMobileKeys(with completion: @escaping (_ finishEarly: Bool) -> Void)

    /// Deactivate and remove the current cache of mobile keys.
    func deactivateAndRemoveKeys()

    
    /// Attempt to open a BLE lock with the supplied identifier.
    ///   - keyIndex NSInteger index of the vendor key in the current mobile key array. Dependent upon what the vendor SDK expects.
    /// - Parameters:
    ///   - confirmationNumber: Confirmation Number or TripId
    ///   - issuedDate: The date the key was issued
    ///   - with: completion when door opens or fails to open
    func openDoor(with confirmationNumber: String,
                  issuedDate: Date?,
                  openingDevice: MMKOpeningDevice?,
                  _ completionBlock: @escaping MMKVendorOpenDoorCompletionHandler)

    /// Stops the open door attempt, if supported by the vendor SDK.
    func stopOpenDoor()
    
    /// Unregisters device from the vendor source, 
    func unregisterDevice()

    /// If there is some logic that limits whether a vendor SDK can or cannot request keys, based on some application or service status,
    /// the subclass will implement this method.  The default is NO so the subclass should at least override this method to return a YES
    /// if the application uses this method. This method is provided but will likely need to be combined with a similar method that the
    /// application will use to decide if other criteria satisfies a condition where keys can be requested.
    /// For example, the application may need to query the hotel to determine if it is a participating property, thus indicating that
    /// a digital key can be generated.
    /// - Returns: BOOL YES if the request keys can continue, NO if it cannot.
    func canRequestMobileKeys() -> Bool

    /// Returns the id used to register this device with the vendor
    /// - Returns: the string representing the current registered device
    func deviceRegisteredId() -> String?

    /// Determines if the device is registered with the Vendor's cloud through a verification code
    func isEndpointSetupComplete() -> Bool

    func keyIssuedTimestamp(for confirmationNumber: String) -> Date?

    func keyExpirationTimestamp(for confirmationNumber: String) -> Date?

    func verifyKey(with reservationNumber: String, issuedDate: Date?) -> Result<Bool, NSError>

    func trackLock(request: MMKKeyLockVendorRequest)
    func finalizeLock(request: MMKKeyLockVendorRequest) -> MMKLockVendorRequestTimer?

    func sdkVersion() -> String
}
