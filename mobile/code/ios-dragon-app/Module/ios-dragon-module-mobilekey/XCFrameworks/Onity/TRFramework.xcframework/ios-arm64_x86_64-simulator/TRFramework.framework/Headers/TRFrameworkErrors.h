//
//  TRFrameworkErrors.h
//  TRFramework
//
//  Created by Ryan DeVore on 8/26/14.
//  Copyright (c) 2014 UTC Climate Controls & Security. All rights reserved.
//

#ifndef TRFramework_TRFrameworkErrors_h
#define TRFramework_TRFrameworkErrors_h

/**
 Error domain for TRFramework errors
 */
extern NSString * const kTRFrameworkErrorDomain;

/**
 NSError userInfo lookup key for getting at the underlying error
 */
extern NSString * const kTRFrameworkUnderlyingErrorCodeKey;

/**
 NSError userInfo lookup key for getting the module session time
 */
extern NSString * const kTRFrameworkKeyboxSessionTimeKey;

/**
 NSError userInfo lookup key for getting an invalid parameter name
 */
extern NSString * const kTRFrameworkInvalidParamKey;

/**
 NSError userInfo lookup key for getting an invalid parameter reason string
 */
extern NSString * const kTRFrameworkInvalidParamReasonKey;

/**
 NSError userInfo lookup key for getting an invalid api call method name
 */
extern NSString * const kTRFrameworkInvalidApiCallMethodKey;

/**
 NSError userInfo lookup key for getting an invalid api call reason string
 */
extern NSString * const kTRFrameworkInvalidApiCallReasonKey;


/**
 Enum containing errors and codes in TRFramework
 */
typedef enum
{

    /**
     Returned when an API method is attempted prior to the framework being
     provisioned with a valid authorization code
     */
    TRFrameworkErrorApiNotInitialized               = 0x01,
    
    // 0x02 - Unused - Was TRFrameworkErrorInvalidAuthCode
    
    /**
     An attempt was made to set the authorization code when the framework
     was already authorized.  You must first call removeAuthorization in
     order to reauthorize the key.
     */
    TRFrameworkErrorAlreadyAuthorized               = 0x03,
    
    /**
     An attempt was made to begin a sync when an active sync was ongoing.
     */
    TRFrameworkErrorSyncActive                      = 0x04,

    // 0x05 - Unused - Was TRFrameworkErrorDiscoveryActive
    
    /**
     An attempt was made to begin a device operation while one is already
     ongoing.
     */
    TRFrameworkErrorDeviceActive                    = 0x06,
    

    /**
     A request to open a device failed because the card data was rejected by
     the lock.  Application should request a credentials update and try again.
     */
    TRFrameworkErrorOpenDeviceCardDataNotAccepted   = 0x07,
    

    /**
     General communication error has occurred while communicating with a device.
     Application should retry the operation.  If error persists, developers
     should inspect the NSError userInfo for a key <code><a href="../Constants.html#/c:@kTRFrameworkUnderlyingErrorCodeKey">kTRFrameworkUnderlyingErrorCodeKey</a></code>.
     The underlying error will have the internal TRFramework error code.
     In a lot of cases these errors are system configuration or broker
     configuration errors that would be caught during development/qa/etc.  The
     intention of TRFramework is that any actionable errors internally get
     translated into their own specific error codes.
     */
    TRFrameworkErrorDeviceCommunicationFailure      = 0x08,
    

    /**
     General error occurred during a sync.  Application should retry the
     operation.
     */
    TRFrameworkErrorSyncFailure                     = 0x09,
    

    /**
     A TRHostSession command failed because the broker firmware does not
     support Pass-Through command mode
     */
    TRFrameworkErrorHostCommandNotSupported         = 0x0A,
    
    /**
     A TRDevice operation was aborted by a call to TRFramework.closeConnection
     */
    TRFrameworkErrorUserCancelled                   = 0x0B,
    

    /**
     Returned if a device command is sent before a previous command has
     finished.  This can happen when the host session interface is incorrectly
     used.  If this is ever returned from a normal device operation it
     indicates a coding error that should not happen.
     */
    TRFrameworkErrorDeviceCommandPending             = 0x0C,
    

    /**
     Returned from initSharedFramework when the keychain access level is not
     sufficient to read data from the keychain in order to open the framework's
     encrypted database.
    
     The only appropriate action is to do the following:
    
     1. Call `[TRFramework resetSharedFramework]` -> This delete's the framework
        database.
    
     2. Call `[TRKeychain clearKeychain]` -> This removes all internal keychain
        entries so that the keychain access level can be changed. This call
        MUST be made when the app has the same keychain access level that
        was originally used to initialize the framework.
    
     3. Use an appropriate keychain access level when calling
        initSharedFramework.
     */
    TRFrameworkErrorInsufficientKeychainPermissions  = 0x0D,
    

    /**
     Returned from flashFirmware when a broker does not beacon after performing
     a flashing operation.  The amount of time the framework will listen for
     broadcast is configurable in TRFirmwareFlashingRequest.  If this error is
     returned, it could be that too short a timeout was used.  The app should
     attempt a discovery to determine if the broker is beaconing.  If it is
     not, attempt to power cycle the broker.  If power cycling does not work,
     contact Onity.
     */
    TRFrameworkErrorPostFlashDiscoveryFailed = 0x0E,
    

    /**
     Returned from flashFirmware when a flashing operation completes
     successfully but the version read from the broker does not match the
     the version that was expected.
     */
    TRFrameworkErrorPostFlashVersionCheckFailed = 0x0F,
    
    // 0x10 - Unused - Was TRFrameworkErrorCredentialSyncFailure
    

    /**
     While attempting to connect to the peripheral, the link was disconnected.
     Application should retry the operation.
     */
    TRFrameworkErrorDeviceConnectionFailure         = 0x11,
    

    /**
     An attempt was made to perform a device operation with a TRDevice that has
     outdated credentials.  This typically happens when the application holds
     onto a TRDevice object and then a sync happens and the credentials for that
     device are removed from the local store.
     */
    TRFrameworkErrorDeviceCredentialsNotFound       = 0x12,
    
    /**
     A re-entrant call was made to startDiscovery with a different discovery
     request
     */
    TRFrameworkErrorDiscoveryCancelled              = 0x13,
    

    /**
     Core Bluetooth does not support BTLE on this device.  This is the case on
     devices prior to the iPhone 4S
     */
    TRFrameworkErrorBTLENotSupported                = 0x14,
    
    /**
     A device operation was attempted while Bluetooth was off.
     */
    TRFrameworkErrorBTLEOff                         = 0x15,
    

    /**
     The BTLE link was disconnect unexpectedly during device communication.
     Application should retry the operation
     */
    TRFrameworkErrorBTLEDisconnected                = 0x16,
    

    /**
     The broker will enforce the access window of permissions when attempting
     to open it.  In cases where this error occurs, the root cause could either
     be the broker clock being wrong, or the credential access window being off.
    
     Resolution should be to re-sync to the server and try again.  If the
     problem exists, check the broker time.
     */
    TRFrameworkErrorTimeValidationFailed            = 0x17,
    

    /**
     Returned when an invalid parameter has been passed to a framework method.
     Check NSError userInfo for param TRFrameworkInvalidParam key.
     */
    TRFrameworkErrorInvalidParam                    = 0x18,
    

    /**
     Something has occurred that requires the device to be re-authorized.
     This should not occur during the normal operation.  If this does happen,
     you should call removeAuthorizations and then setAuthorizationCode to
     resolve.
     */
    TRFrameworkErrorAuthorizationInvalidated        = 0x19,
    
    // 0x1A - Scanning too frequently - android only
    

    /**
     Only valid is TRFramework setPendingUserPin is called.  When a pin is set
     the server will validate it on an activity sync, and if an incorrect pin
     is set, the server will return an error.
     */
    TRFrameworkErrorBadPin                          = 0x1B,
    
    // 0x1C - location services disabled (Android only)
    // 0x1D - insufficient permissions for scanning (Android only)
    
    /**
     This is not a failure condition.  This error code is returned
     when a Flash request has a non zero startFlashDelay.  When this
     start flash delay is used, the actual flash is just scheduled
     for a future time. The mobile cannot do the normal post-flash
     verification.
     
     Value: 0x1E
     */
    TRFrameworkErrorFlashScheduled                  = 0x1E,
    
    /**
     * The key has attempted too many failed api calls and is locked
     * out from the server.  The key must wait to try again or reset
     * authorization which will reset the lockout counters.
     *
     * <br>
     * Value: 0x1F
     */
    TRFrameworkErrorServerLockout                   = 0x1F,

    // 0x20 - Unused - Was TRFrameworkErrorCredentialsInvalidated
    

    /**
     This LSN has been disabled by the server.  The recovery action is to
     re-enable the LSN on the server and sync again.
     */
    TRFrameworkErrorSerialNumberDisabled            = 0x21,
    
    /**
     An incorrect pin code was passed to initSharedFramework.
     */
    TRFrameworkErrorInitFailureIncorrectPassword    = 0x22,
    
    /**
     An incorrect pin code was passed to a framework method.
     */
    TRFrameworkErrorIncorrectPinCode                = 0x23,
    
    /**
     The lock has privacy mode enabled.
     */
    TRFrameworkErrorPrivacyModeEnabled              = 0x24,
    
    /**
     Too many incorrect pin codes have been tried. Wait 15 minutes and try
     again.
     */
    TRFrameworkErrorBrokerLockout                   = 0x25,
    

    /**
     The broker requires maintenance.  This is an error condition that the BMK
     should be able to diagnose are resolve.
     */
    TRFrameworkErrorBrokerMaintenanceRequired       = 0x26,
    

    /**
     A sync network called failed with a timeout error.  Check the timeout
     value passed to TRFramework:setDefaultSyncTimeout.
     */
    TRFrameworkErrorServerTimeout                   = 0x27,
    

    /**
     An open device operation failed to download a Remote RTC update command
     from the server.
     */
    TRFrameworkErrorRemoteRtcUpdateDownloadFailed   = 0x28,
    
    /**
     An undefined device failure
     */
    TRFrameworkErrorUndefinedDeviceFailure          = 0x29,
    
    /**
     An operation was rejected by the module because the primary lock is disengaged.
     */
    TRFrameworkErrorPrimaryLockDisengaged           = 0x2A,
    
    /**
     An operation was rejected by the module because the secondary lock is disengaged.
     */
    TRFrameworkErrorSecondaryLockDisengaged         = 0x2B,
    
    /**
     * An attempt was made to make a network api call when another was active.  Wait until the current
     * operation is finished and try again.  It is up to the calling application to maintain completion
     * blocks to know the context of what was attempted.  It will be either a sync or one of the
     * few one off online network calls.
     * <br>
     * Value: 0x2C
     */
    TRFrameworkErrorNetworkApiCallActive             = 0x2C,
    
    
    /**
     * The temperature is outside of normal operation range.
     *
     * <br>
     * Value: 0x2D
     */
    TRFrameworkErrorTemperatureOutOfRange           = 0x2D,
    
    /**
     The framework failed to download a remote command from the server.  Check the
     internet connection and try again.
     */
    TRFrameworkErrorRemoteCommandDownloadFailed     = 0x2E,
    
    /**
     A TRFramework api was called incorrectly.
     */
    TRFrameworkErrorInvalidApiCall                  = 0x30,
    
    /**
     An install operation failed at Assign Room on server when MRR Inventory
     transfers are performed.
     */
    TRFrameworkErrorTransferNotAllowed              = 0x31,
    
    /**
     An install operation failed at Assign Room on server when MRR License
     exhausted for the Owner.
     */
    TRFrameworkErrorLicenseNotFound                 = 0x32,
    
    /**
     An Incorrect Module Code was used
     */
    TRFrameworkErrorIncorrectModuleCode             = 0x33,
    
    /**
     An Incorrect Access Code was used
     */
    TRFrameworkErrorIncorrectAccessCode             = 0x34,
    
    /**
     The Direct Key Module is being accessed outside of access hours
     */
    TRFrameworkErrorAccessHourRestriction           = 0x35,

    
    /**
     * The Direct Key Module is processing a firmware flash.
     *
     * <br>
     * Value: 0x3B
     */
    TRFrameworkErrorFlashingInProgress              = 0x3B,

    /**
     * The Direct Key Module requires a Key Device Permission for Primary Open
     *
     * <br>
     * Value: 0x3C
     */
    TRFrameworkErrorRequiresKeyDevicePermission     = 0x3C,

    /**
     * The Direct Key Module has already been claimed.
     *
     * <br>
     * Value: 0x3D
     */
    TRFrameworkErrorAlreadyClaimed                  = 0x3D,
    
    /**
     * The Direct Key Module has failed to recover from a motor jam.
     *
     * <br>
     * Value: 0x3E
     */
    TRFrameworkErrorJamRecoveryFailure              = 0x3E,
    
    /**
     Undefined error.  This indicates an unknown or unexpected error condition
     has occurred in TRFramework.  Developers should inspect the
     TRFrameworkUnderlyingError error for more information and contact
     Developer Support
     */
    TRFrameworkErrorUndefined                       = 0xFFFF,
    
} TRFrameworkError;

/**
 Extensions on NSError used by TRFramwork
 */
@interface NSError (TRFramework)

/**
 @return the `TRFrameworkError` code associated with the NSError
 */
- (TRFrameworkError) trErrorCode;

@end

#endif
