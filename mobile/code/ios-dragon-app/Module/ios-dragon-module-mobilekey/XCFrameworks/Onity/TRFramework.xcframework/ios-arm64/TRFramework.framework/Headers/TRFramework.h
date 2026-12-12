//
//  TRFramework.h
//  TRFramework
//
//  Created by Jonathan Hays on 7/30/14.
//  Copyright (c) 2014 UTC Climate Controls & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

#import <TRFramework/TRFrameworkErrors.h>
#import <TRFramework/TRSyncRequest.h>
#import <TRFramework/TRDevice.h>
#import <TRFramework/TRDiscoveryRequest.h>
#import <TRFramework/TRLocationProvider.h>
#import <TRFramework/TRLogEntry.h>
#import <TRFramework/TROwner.h>
#import <TRFramework/TRHostSession.h>
#import <TRFramework/TRBrokerConfig.h>
#import <TRFramework/TRComponentVersion.h>
#import <TRFramework/TRDeviceName.h>
#import <TRFramework/TRFirmwareSet.h>
#import <TRFramework/TRFirmwareImage.h>
#import <TRFramework/TRDeviceInstallRequest.h>
#import <TRFramework/TRDeviceFlashRequest.h>
#import <TRFramework/TRPayloadRequest.h>
#import <TRFramework/TRFeature.h>
#import <TRFramework/TRSyncGeoLocationProvider.h>
#import <TRFramework/TRBeacon.h>
#import <TRFramework/TRMetering.h>
#import <TRFramework/DKOwnerPermission.h>
#import <TRFramework/DKCoreData.h>
#import <TRFramework/DKKeychain.h>
#import <TRFramework/DKOperationAuthentication.h>
#import <TRFramework/DKOperationRequest.h>
#import <TRFramework/DKPrimaryOpenRequest.h>
#import <TRFramework/DKOperationRequest.h>
#import <TRFramework/DKOperationResponse.h>
#import <TRFramework/DKPrimaryOpenResponse.h>
#import <TRFramework/DKReadAuditLogRequest.h>
#import <TRFramework/DKReadAuditLogResponse.h>
#import <TRFramework/DKTracking.h>
#import <TRFramework/DKSecondaryOpenRequest.h>
#import <TRFramework/DKSecondaryOpenResponse.h>
#import <TRFramework/DKFrameworkConfig.h>
#import <TRFramework/DKReadConfigRequest.h>
#import <TRFramework/DKReadConfigResponse.h>
#import <TRFramework/DKTimedAccess.h>
#import <TRFramework/DKWriteConfigRequest.h>
#import <TRFramework/DKWriteConfigResponse.h>
#import <TRFramework/DKModuleAdvertisement.h>
#import <TRFramework/DKStringPair.h>
#import <TRFramework/DKModuleSession.h>
#import <TRFramework/DKClaimModuleRequest.h>
#import <TRFramework/DKClaimModuleResponse.h>
#import <TRFramework/DKModuleClaimProfile.h>
#import <TRFramework/DKModuleAccessHours.h>
#import <TRFramework/DKModuleTimeWindow.h>
#import <TRFramework/DKReturnModuleRequest.h>
#import <TRFramework/DKReturnModuleResponse.h>
#import <TRFramework/DKAuthorizationAction.h>
#import <TRFramework/DKRemoteRebootRequest.h>
#import <TRFramework/DKRemoteRebootResponse.h>

@class DKPrimaryOpenRequest;
@class DKPrimaryOpenResponse;
@class DKOperationResponse;
@class DKReadAuditLogRequest;
@class DKReadAuditLogResponse;
@class DKTracking;
@class DKSecondaryOpenRequest;
@class DKSecondaryOpenResponse;
@class DKReadConfigRequest;
@class DKReadConfigResponse;
@class DKTimedAccess;
@class DKWriteConfigRequest;
@class DKWriteConfigResponse;

#import <TRFramework/DKCoreData.h>
#import <TRFramework/DKKeychain.h>

#pragma mark - Constants


/**
 Project version number for TRFramework.
 */
FOUNDATION_EXPORT double TRFrameworkVersionNumber;


/**
 Project version string for TRFramework.
 */
FOUNDATION_EXPORT const unsigned char TRFrameworkVersionString[];

/**
 `TRFramework` initialization option config key for configuring the value of
 `TRFramework.defaultBrokerCommSetupTimeoutInterval`
 */
extern NSString * __nonnull const TRFrameworkConfigBrokerCommSetupTimeout;

/**
 `TRFramework` initialization option config key for configuring the value of
 `TRFramework.defaultBrokerConnectTimeoutInterval`
 */
extern NSString * __nonnull const TRFrameworkConfigBrokerConnectTimeout;

/**
 `TRFramework` initialization option config key for configuring the value of
 `TRFramework.defaultBrokerConnectAttempts`
 */
extern NSString * __nonnull const TRFrameworkConfigBrokerConnectAttempts;

/**
 `TRFramework` initialization option config key for configuring the value of
 `TRFramework.defaultBrokerMessageTimeoutInterval`
 */
extern NSString * __nonnull const TRFrameworkConfigBrokerMessageTimeout;

/**
 `TRFramework` initialization option config key for configuring the value of
 `TRFramework.defaultSyncTimeoutInterval`
 */
extern NSString * __nonnull const TRFrameworkConfigServerCommTimeout;

/**
 `TRFramework` initialization option config key for configuring the keychain
 access level.
 
 For usage, pass a CFTypeRef constant. One of the kSecAttrAccessible* constants
 from Security.framework/SecItem.h.  Example usage:
 
 @code
 NSMutableDictionary* opts = [NSMutableDictionary dictionary];
 [opts setValue:(__bridge id)kSecAttrAccessibleWhenUnlockedThisDeviceOnly forKey:TRFrameworkConfigKeychainAccessLevel];
 @endcode
 */
extern NSString * __nonnull const TRFrameworkConfigKeychainAccessLevel;

/**
 `TRFramework` initialization option config key for configuring the value of
 `TRFramework.autoSyncEnabled`
 */
extern NSString * __nonnull const TRFrameworkConfigAutosyncEnabled;

/**
 `TRFramework` initialization option config key for opting into Passive
 Scanning. When passive scanning is enabled, `TRFramework` will configure Core
 Bluetooth to use the State restoration functionality to scan for for BLE
 peripherals even when the application is not running.
 */
extern NSString * __nonnull const TRFrameworkConfigPassiveScanningEnabled;


/**
 Notification posted when the Core Bluetooth central manager state changes.
 Applications can you this to listen for changes in bluetooth availability.

 Notification object is an NSNumber with integer value matching the
 CBManagerState from the core bluetooth API.
 */
extern NSString * __nonnull const TRFrameworkBluetoothStateChangedNotification;


/**
 Notification posted when an AutoSync is finished.
 Applications can use this to listen for error object in Autosync.

 Notification object is a NSError.
 */
extern NSString * __nonnull const  TRFrameworkAutoSyncEndedNotification;

/**
 Default value for `TRFramework.defaultBrokerCommSetupTimeoutInterval`
 
 @note Value is 60
 */
extern NSTimeInterval const kTRFrameworkDefaultBrokerCommSetupTimeout;

/**
 Default value for `TRFramework.defaultBrokerConnectTimeoutInterval`
 
 @note Value is 10
 */
extern NSTimeInterval const kTRFrameworkDefaultBrokerConnectTimeout;

/**
 Default value for `TRFramework.defaultBrokerConnectAttempts`
 
 @note Value is 5
 */
extern NSUInteger const kTRFrameworkDefaultBrokerConnectAttempts;

/**
 Default value for `TRFramework.defaultBrokerMessageTimeoutInterval`
 
 @note Value is 2.0f
 */
extern NSTimeInterval const kTRFrameworkDefaultBrokerMessageTimeout;

/**
 Default value for `TRFramework.defaultSyncTimeoutInterval`
 
 @note Value is 60
 */
extern NSTimeInterval const kTRFrameworkDefaultServerCommTimeout;

/**
 Default value for `TRFramework.invalidFrameAckLimit`
 
 @note Value is 2
 */
extern NSUInteger const kTRFrameworkDefaultInvalidFrameAckLimit;

/**
 Default value for `TRFramework.credentialSyncFrequency`
 
 @note Value is 1440 minutes (Once per 24 hours)
 */
extern NSUInteger const kTRFrameworkDefaultCredentialSyncFrequency;

/**
 Default value for `TRFramework.noDeviceOnScanSyncDelay`
 
 @note Value is 10 seconds
 */
extern NSUInteger const kTRFrameworkDefaultNoDeviceOnScanSyncDelay;

/**
 Default value for `TRFramework.autoSyncEnabled`
 
 @note Value is YES
 */
extern BOOL const kTRFrameworkDefaultAutosyncEnabled;


/**
 Module advertisement rate is defined by a UInt8 value where each value is
 32 milliseconds.  This constant value is 32 and can be used by a calling
 application to calculate the advertisement rate in milliseconds for a raw
 value.

 RawValue * kTRFrameworkBrokerAdvertisementConstant = Advertisement Rate In
 Milliseconds
 */
extern NSUInteger const kTRFrameworkBrokerAdvertisementConstant;


/**
 For advanced beaconing, module advertisement rate is defined by a UInt16 value
 where each value is 625 microseconds.

 RawValue * kTRFrameworkBrokerAdvertisementMicrosecondsConstant = Advertisement
 Rate In Milliseconds
 */
extern float const kTRFrameworkBrokerAdvertisementMicrosecondsConstant;


/**
 Default inventory api URL.  The default is for all production systems.
 */
extern NSString * __nonnull const kTRFrameworkDefaultInventoryApiUrl;

#pragma mark - Block Declarations

/**
 Block used to notify callers of completion on certain module operations.
 
 Used in the following:
 + ``-[TRFramework requestOpen:pinCode:completionBlock:]``
 + ``-[TRFramework requestOpen:pinCode:updateRtcIfNeeded:completionBlock:]``
 + ``-[TRFramework remoteUpdateRtc:completionBlock:]``

 @param device the `TRDevice`
 @param success BOOL indicating success or failure. (deprecated)
 @param error error of the operation
 
 @note BOOL success is a deprecated parameter and will be removed in a future
 version of `TRFramework`
 */
typedef void (^TRDeviceOperationBlock)(TRDevice* _Nonnull device, BOOL success, NSError* _Nullable error);

/**
 Block used to notify caller in the completion of the following operation:
 
 ``-[TRFramework cancelRequest:completionBlock:]``
 
 @param device the `TRDevice`
 */
typedef void (^TRDeviceBlock)(TRDevice* _Nonnull device);

/**
 Block used to notify caller in the completion of the following operation:
 
 ``-[TRFramework primaryOpen:completionBlock:]``
 
 @param response the `DKPrimaryOpenResponse`
 */
typedef void (^DKPrimaryOpenBlock)(DKPrimaryOpenResponse* _Nonnull response);

/**
 Block used to notify caller in the completion of the following operation:
 
 ``-[TRFramework secondaryOpen:completionBlock:]``
 
 @param response the `DKSecondaryOpenResponse`
 */
typedef void (^DKSecondaryOpenBlock)(DKSecondaryOpenResponse* _Nonnull response);

/**
 Block used to notify caller in the completion of the following operation:

 ``-[TRFramework readAuditLog:progressBlock:completionBlock:]``
 
 @param response the `DKReadAuditLogResponse`
 */
typedef void (^DKReadAuditLogCompletionBlock)(DKReadAuditLogResponse* _Nonnull response);

/**
 Block used to notify caller in the completion of the following operation:

 ``-[TRFramework readConfig:completionBlock:]``
 
 @param response the `DKReadConfigResponse`
 */
typedef void (^DKReadConfigBlock)(DKReadConfigResponse* _Nonnull response);

/**
 Block used to notify caller in the completion of the following operation:

 ``-[TRFramework writeConfig:completionBlock:]``
 
 @param response the `DKWriteConfigResponse`
 */
typedef void (^DKWriteConfigBlock)(DKWriteConfigResponse* _Nonnull response);

/**
 * Delegate definition for delivering progress status during a Claim Module operation
 */
typedef void (^DKClaimModuleProgressBlock)(DKClaimModuleRequest* _Nonnull request);

/**
 * Delegate definition to signal the completion of a Claim Module operation
 */
typedef void (^DKClaimModuleCompletionBlock)(DKClaimModuleResponse* _Nonnull response);


/**
 * Delegate definition for delivering progress status during a Return Module operation
 */
typedef void (^DKReturnModuleProgressBlock)(DKReturnModuleRequest* _Nonnull request);

/**
 * Delegate definition to signal the completion of a Return Module operation
 */
typedef void (^DKReturnModuleCompletionBlock)(DKReturnModuleResponse* _Nonnull response);

/**
 * Delegate definition to signal the completion of a Remote Reboot operation
 */
typedef void (^DKRemoteRebootCompletionBlock)(DKRemoteRebootResponse* _Nonnull response);


@class TRBeacon;


#pragma mark - Initialization


/**
 TRFramework defines the mobile interface in the Onity Hospitality system.
 
 _Author Ryan DeVore_<br>
 _Since 1.0_
 */
FOUNDATION_EXPORT @interface TRFramework : NSObject

/**
 Initializes the singleton interface to TRFramework.
 
 __IMPORTANT:__ This must be called prior to accessing
 TRFramework.sharedFramework!
 
 The following is a code sample on how to initialize the framework:
 @code
 
 NSMutableDictionary* opts = [NSMutableDictionary dictionary];
 [opts setValue:(__bridge id)kSecAttrAccessibleWhenUnlockedThisDeviceOnly forKey:TRFrameworkConfigKeychainAccessLevel];
 [opts setValue:@(YES) forKey:TRFrameworkConfigPassiveScanningEnabled];
 
 NSError* error = [TRFramework initWithPassword:@"MY_USER_PASSWORD" options:opts];
 
 @endcode
 
 
 @param userPassword database password
 @param options extra initialization options
 @since 3.0
 
 @return nil on success or an `NSError`. Possible `TRFrameworkError` values
 from <code><a href="../Categories/NSError%28TRFramework%29.html#/c:objc(cs)NSError%28TRFramework%29(py)trErrorCode">-[NSError trErrorCode]</a></code>  are:
 <ul>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidApiCall">TRFrameworkErrorInvalidApiCall</a></code> - <i>returned when the framework
 is already initialized.  Safe to ignore, with understanding that if
 different options were passed, they will not be applied.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code> - <i>returned when userPassword
 is nil.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorUndefined">TRFrameworkErrorUndefined</a></code> - <i>returned when an unknwon error
 occurs with database setup. Should not occur under normal circumstances.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInitFailureIncorrectPassword">TRFrameworkErrorInitFailureIncorrectPassword</a></code>  - <i>returned when
 an incorrect password is used.</i></li>
 </ul>
 */
+ (nullable NSError*) initWithPassword:(nonnull NSString*)userPassword options:(nullable NSDictionary*)options;


/**
 Resets the shared framework without clearing the keychain
 
 @note This method essentially calls
 ``+[TRFramework resetSharedFramework:]`` and passes __NO__ for the
 clearing keychain parameter
 */
+ (nullable NSError*) resetSharedFramework;


/**
 Deletes the encrypted data store and resets the sharedFramework to nil.

 @warning You __MUST__ call ``+[TRFramework initWithPassword:options:]`` to
 use the framework again.

 @param clearKeychain - If this parameter is __YES__, all keychain items
 are cleared. Set this to __YES__ only when a change in the keychain access
 level is desired.

 @return nil on success or an `NSError`. Possible `TRFrameworkError` values
 from <code><a href="../Categories/NSError%28TRFramework%29.html#/c:objc(cs)NSError%28TRFramework%29(py)trErrorCode">-[NSError trErrorCode]</a></code>  are:
 <ul>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInsufficientKeychainPermissions">TRFrameworkErrorInsufficientKeychainPermissions</a></code> - <i>Returned
 when there are not sufficient keychain permissions to read and write the
 keychain.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSyncActive">TRFrameworkErrorSyncActive</a></code> - <i>returned when a sync is
 active.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorDeviceActive">TRFrameworkErrorDeviceActive</a></code>  <b></b> - <i>returned when there is an
 active BLE operation on a DirectKey module.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorUndefined">TRFrameworkErrorUndefined</a></code> - <i>Returned when an error occurs
 deleting the local database.</i></li>
 </ul>
 */
+ (nullable NSError*) resetSharedFramework:(BOOL)clearKeychain;


/**
 @warning Will return nil if ``+[TRFramework initWithPassword:options:]``
 has not been successfully called
 
 _Since 1.0_
 
 @return the singleton instance of TRFramework
 */
+ (nullable instancetype)	sharedFramework;
@end


#pragma mark - Configuration

/**
 The configuration of `TRFramework` needs to be set before syncing.
 */
@interface TRFramework(Configuration)

/**
 Authorizes TRFramework
 
 @param authorizationCode an authorization code
 @param syncUrl sync URL
 @param pinCode user pin code
 @param callback completion delegate to deliver nil on success or an `NSError`.
 Possible `TRFrameworkError` values from <code><a href="../Categories/NSError%28TRFramework%29.html#/c:objc(cs)NSError%28TRFramework%29(py)trErrorCode">-[NSError trErrorCode]</a></code>  are:
 <ul>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code> - <i>returned when authorizationCode,
 syncUrl, or pinCode are null or empty. Or if authorizationCode is not valid
 Base32.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidApiCall">TRFrameworkErrorInvalidApiCall</a></code> - <i>returned when an authorization
 attempt is currently happening.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorAlreadyAuthorized">TRFrameworkErrorAlreadyAuthorized</a></code> - <i>returned when the framework
 is already authorized.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorServerTimeout">TRFrameworkErrorServerTimeout</a></code> - <i>returned when a network timeout
 occurs.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSyncFailure">TRFrameworkErrorSyncFailure</a></code> - <i>returned when a network error
 occurs.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSerialNumberDisabled">TRFrameworkErrorSerialNumberDisabled</a></code> - <i>returned when the key is
 disabled within the system.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorAuthorizationInvalidated">TRFrameworkErrorAuthorizationInvalidated</a></code> - <i>returned when
 authorization fails. Reset authorization, get a new authorization code
 from the Core Api, and try again.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorApiNotInitialized">TRFrameworkErrorApiNotInitialized</a></code> - <i>returned when required
 pieces of data are not present in local database.  This should not occur under
 normal circumstances, as these values are generated and stored from the
 authorization code inputs.</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorUndefined">TRFrameworkErrorUndefined</a></code> - <i>returned when an unexpected
 exception is caught, or if an unexpected condition occurs from the server
 communication.</i></li>
 </ul>
 
 _Since 1.0_
 
 
 The following is a code sample on usage of setAuthorizationCode
 
 @code
 
 NSString* authorizationCode = @"an auth code";
 NSString* syncUrl = @"a sync url";
 NSString* pinCode = @"a user pin code";
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     [directKey setAuthorizationCode:authorizationCode syncUrl:syncUrl pinCode:pinCode completionBlock:^(NSError * _Nullable error) {
         
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle the success
         }
         
     }];
 }
 
 @endcode
 */
- (void) setAuthorizationCode:(nonnull NSString*)authorizationCode syncUrl:(nonnull NSString*)syncUrl pinCode:(nonnull NSString*)pinCode completionBlock:(nonnull void (^)(NSError* __nullable error))callback;


/**
 Delete's all device credentials stored locally on the device.
 
 @warning After successfully calling this function, you must call
 ``-[TRFramework requestSyncWithServer:]`` before any device operations will
 be functional
 
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     [directKey removeCredentials:^(NSError * _Nullable error)
     {
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 @param callback block that will return nil if the operation was successful
 or an NSError
 
 _Since 1.0_
 */
- (void) removeCredentials:(nonnull void (^)(NSError* __nullable error))callback;


/**
 Clears all data from the framework.
 
 @warning After successfully calling this function, you must call
 ``-[TRFramework setAuthorizationCode:syncUrl:pinCode:completionBlock:]``
 
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     [directKey removeAuthorization:^(NSError * _Nullable error)
     {
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 @param callback block that will return nil if the operation was successful
 or an NSError
 
 _Since 1.0_
 */
- (void) removeAuthorization:(nonnull void (^)(NSError* __nullable error))callback;


/**
 @return the sync url used by the framework
 
 _Since 1.0_
 
 @note will return nil if the framework authorization has not been set
 */
- (nullable NSString*) syncURL;


/**
 The current sync timeout interval in sections.
 
 _Since 1.0_
 
 @note default value is `kTRFrameworkDefaultServerCommTimeout`
 */
@property (nonatomic, assign) NSTimeInterval defaultSyncTimeoutInterval;


/**
 Comm Setup is the entire connection process, BTLE connect, service discovery,
 characteristic setup.  This is an overall watchdog timeout around all of the
 calls required to setup a connection with a broker.
 
 _Since 2.0.1_
 
 @note default value is `kTRFrameworkDefaultBrokerCommSetupTimeout`
 */
@property (nonatomic, assign) NSTimeInterval defaultBrokerCommSetupTimeoutInterval;


/**
 Timeout value for each internal BTLE Api call used during the connection
 sequence.
 The connection process involves several BTLE Api Calls.

 @note Default value is `kTRFrameworkDefaultBrokerConnectTimeout`.
 */
@property (nonatomic, assign) NSTimeInterval defaultBrokerConnectTimeoutInterval;


/**
 Number of connection attempts to make.

 During the comm setup phase of connecting to a broker, several BTLE api
 calls are made.  If any of those timeout or return a connection error
 (anything that would map to 0x11), then the connection logic will attempt
 to retry the BTLE connection.

 @note default value is `kTRFrameworkDefaultBrokerConnectAttempts`
 */
@property (nonatomic, assign) NSUInteger defaultBrokerConnectAttempts;


/**
 Configures the broker message timeout. Should only be used after
 consultation with Onity.  This configures an additional timeout inside the
 broker firmware to give it more time to process messages.  Changing this value
 can potentially affect communication stability and speed.
 
 @note default value is  `kTRFrameworkDefaultBrokerMessageTimeout`
 */
@property (nonatomic, assign) NSTimeInterval defaultBrokerMessageTimeoutInterval;


/**
 Configures the invalid Frame Ack limit.

 This is a special value used when communicating to brokers.  When a specific
 error code is returned this many times in a row, we assume the
 authorization of the key has become invalid and will emit an
 `TRFrameworkErrorAuthorizationInvalidated` instead of a normal broker
 communications error.

 @note default value is `kTRFrameworkDefaultInvalidFrameAckLimit`
 */
@property (nonatomic, assign) NSUInteger invalidFrameAckLimit;

/**
 The current location provider.  Because location API's typically require extra
 device permissions and user interaction, the `TRLocationProvider` provides an
 abstraction layer so that TRFramework itself won't be required to access these
 optional features.
 
 _Since 1.0_
 */
@property (nonatomic, strong, nullable) NSObject<TRLocationProvider>* locationProvider;


/**
 The current sync geolocation provider.  This callback is used as the default
 passed to `TRSyncRequest` when a sync is performed.
 */
@property (nonatomic, strong, nullable) NSObject<TRSyncGeoLocationProvider>* syncGeolocationProvider;

@end


#pragma mark - Sync functionality

/**
 TRFramework Sync
 */
@interface TRFramework(Sync)

/**
 Current active sync request. Will be nil if no sync is active.
 
 _Since 1.0_
 */
@property (nonatomic, strong, readonly, nullable) TRSyncRequest* activeSyncRequest;


/**
 When enabled, the framework will automatic trigger a full sync after certain
 operations.

 > The framework by default will automatically perform sync's to attempt to keep
 > the permission list updated as well as report activity to the server.  A new
 > framework property 'autoSyncEnabled' can turn this functionality off.  When
 > enabled, the framework will perform the following logic:
 >
 > A sync check is performed after the following events.
 >   a. After any call to requestOpen finishes.
 >   b. After successful authorization.
 >   c. When a scan is started.
 >   d. After framework initialization if the framework is authorized.
 >
 > A sync check is simply a point in the application code where the framework
 > will check to see if a sync is actually needed.  When the sync check is
 > triggered, the following rules determine whether or not a sync is performed:
 >
 > 1. If framework autosync flag is off, no sync is performed.
 > 2. If ``-[TRFramework needsToSync]`` is false, no sync is performed
 */
@property (nonatomic, assign) BOOL autoSyncEnabled;


/**
 Credential sync frequency in minutes
 
 @note default is `kTRFrameworkDefaultCredentialSyncFrequency`
 */
@property (nonatomic, assign) NSUInteger credentialSyncFrequency;


/**
 The current no device on scan sync delay
 
 When a scan is started, if no devices have been returned within this timeout
 then an autosync is performed. Value of zero will disable this sync check.
 
 @note default is `kTRFrameworkDefaultNoDeviceOnScanSyncDelay`
 */
@property (nonatomic, assign) NSUInteger noDeviceOnScanSyncDelay;

/**
 Flag indicating if the framework determines that a sync is necessary.
 
 > 1. If the local device credential is expired, a full sync is done.
 > 2. If there are pending tracking records to upload to the server, a full sync
 > is done.
 > 3. If there are no credentials stored in the local database, a full sync is
 > done.
 > 4. If credentials have not been downloaded in
 > `TRFramework.credentialSyncFrequency` minutes a full sync is done.
 
 @return flag indicating if a sync is necessary
 */
- (BOOL) needsToSync;


/**
 Requests a sync with the server
  
 _Since 1.0_

 The following is a code sample on how to request a sync:
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRSyncRequest* request = [TRSyncRequest requestWithSyncType:TRSyncTypeFull];
     
     request.syncCompletedCallback = ^(TRSyncRequest* request, BOOL syncCompleted, NSError* error)
     {
         //Sync is complete handle error if necessary
     };
     
     [directKey requestSyncWithServer:request];
 }
 
 @endcode
 
 @param request a `TRSyncRequest` object. The following describes possible errors
 that can be returned from a sync operation. Those errors are delivered through
 `TRSyncRequest.syncCompletedCallback`.
 <br>
 <br>
 Possible `TRFrameworkError` values from <code><a href="../Categories/NSError%28TRFramework%29.html#/c:objc(cs)NSError%28TRFramework%29(py)trErrorCode">-[NSError trErrorCode]</a></code>  are:
 <ul>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorApiNotInitialized">TRFrameworkErrorApiNotInitialized</a></code> - <b>(0x01)</b> <i>Returned if a sync is attempted prior to authorizing the framework. (Verify that the local device serial number is not null prior to performing a sync.)</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSyncActive">TRFrameworkErrorSyncActive</a></code> - <b>(0x04)</b> <i>Returned if a sync is already active. (Wait for the existing sync to complete.)</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSyncFailure">TRFrameworkErrorSyncFailure</a></code> - <b>(0x09)</b> <i>Returned when the server operations fails because of a network error. (This error code is mapped from underlying OS specific cases indicating there is no network coverage. Try the operation again. If the error persists, verify through some other means that the phone has network connectivity)</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorAuthorizationInvalidated">TRFrameworkErrorAuthorizationInvalidated</a></code> - <b>(0x19)</b> <i>Returned when the framework server returns an HTTP 401 error for any request that is not specifically mapped elsewhere. (Call <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(cm)resetSharedFramework:">+[TRFramework resetSharedFramework]</a></code> and then <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(im)setAuthorizationCode:syncUrl:pinCode:completionBlock:">-[TRFramework setAuthorizationCode:syncUrl:pinCode:completionBlock:]</a></code>)</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSerialNumberDisabled">TRFrameworkErrorSerialNumberDisabled</a></code> <b>(0x21)</b> - <i>Returned when a server call returns an HTTP 401 status code along with an extra error field in the body indicating that the serial number has been disabled.  (A serial number can be re-enabled via the Core API and then performing a sync will succeed again.)</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorServerTimeout">TRFrameworkErrorServerTimeout</a></code> - <b>(0x27)</b> <i>Returned when the underlying network operation times out. (Verify network connectivity and try again.)</i></li>
 <li><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorUndefined">TRFrameworkErrorUndefined</a></code> - <b>(0xFFFF)</b> <i>There are many internal checks while processing the response from the framework server, and if any of these fail, this error is returned.  These are all considering ‘safety coding’ and should not be encountered by users of the framework. (If this error is persistent, inspect the underlying error code and report the problem to DirectKey™ Developer Support.)</i></li>
 </ul>
 
 */
- (void) requestSyncWithServer:(nonnull TRSyncRequest*)request;

/**
 Ping the sync server
 
 @param callback the block used to notify the caller of completion
 <ul>
 <li><b>error</b> - <i>server error on call if any</i></li>
 <li><b>serverResponse</b> - <i>server response as an NSDictionary</i></li>
 <li><b>duration</b> - <i>amount of time the api call took</i></li>
 </ul>
 */
- (void) pingServer:(nonnull void (^)(NSError* _Nullable error, NSDictionary* _Nullable serverResponse, NSNumber* _Nonnull duration))callback;


/**
 Gets the JWT AuthToken
 
 @param completion callback block
 
 _Since_4.3.1_
 */
- (void) getJwtAuthToken:(nonnull void (^)(NSError* _Nullable error, NSString* _Nullable response))completion;

@end

#pragma mark Local Data Access

/**
 TRFramework Local Data Access
 */
@interface TRFramework (LocalDataAccess)

/**
 Returns a count of authorized devices
 
 @param callback the block used to notify the caller of completion
 <ul>
 <li><b>count</b> - <i>number of authorized devices</i></li>
 </ul>
 */
- (void) countAuthorizedDevices:(nonnull void (^)(NSUInteger count))callback;


/**
 Fetches all authorized devices
 
 @param callback the block used to notify the caller of completion
 <ul>
 <li><b>listOfDevices</b> - <i>array of `TRDevice` objects</i></li>
 <li><b>error</b> - <i>error during operation</i></li>
 </ul>
 */
- (void) listAuthorizedDevices:(nonnull void (^)(NSArray<TRDevice*>* _Nonnull listOfDevices, NSError* _Nullable error))callback;


/**
 Fetches a range of authorized devices
 
 @param offset offset to start from
 @param limit number of records to fetch
 @param callback the block used to notify the caller of completion
 <ul>
 <li><b>listOfDevices</b> - <i>array of `TRDevice` objects</i></li>
 <li><b>error</b> - <i>error during operation</i></li>
 </ul>
 */
- (void) listAuthorizedDevices:(nullable NSNumber*)offset limit:(nullable NSNumber*)limit callback:(nonnull void (^)(NSArray<TRDevice*>* _Nonnull listOfDevices, NSError* _Nullable error))callback;


/**
 Fetches all owners
 
 @param callback the block used to notify the caller of completion
 <ul>
 <li><b>listOfOwners</b> - <i>array of `TROwner` objects</i></li>
 <li><b>error</b> - <i>error during operation</i></li>
 </ul>
 */
- (void) listOwners:(nonnull void (^)(NSArray<TROwner*>* _Nonnull listOfOwners, NSError* _Nullable error))callback;



/**
 "Audit Log" is a term used to describe a process by which the framework will
 read previous audit log information each time the primaryOpen or requestOpen
 method is used. This process is used to crowd source the tracking data in
 scenarios where a key may lose the ability to sync. By having each open event
 also record the prior N open events, the system has a higher probability of
 getting all open events up into the system
 
 @return number of previous audit logs to be automatically read each time the
 primaryOpen or requestOpen method is used. This value is configured in the
 server and comes down during a Credential or Full sync.
 */
-(NSInteger) getAutomaticAuditLogReadCount;


/**
 Fetches all owner permissions
 
 @param callback the block used to notify the caller of completion
 <ul>
 <li><b>results</b> - <i>array of `DKOwnerPermission` objects</i></li>
 <li><b>error</b> - <i>error during operation</i></li>
 </ul>
 */
- (void) listOwnerPermissions:(nonnull void (^)(NSArray<DKOwnerPermission*>* _Nonnull results, NSError* _Nullable error))callback;

@end


/**
 TRFramework Discovery Category
 */
@interface TRFramework(Discovery)

/**
 The active discovery request, or nil if there is none
 
 _Since 1.0_
 */
@property (nonatomic, strong, readonly, nullable) TRDiscoveryRequest* activeDiscovery;


/**
 Begins a device discovery
 
 _Since 1.0_
 
 The following is a code sample on how to start a device discovery:
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDiscoveryRequest* discoveryRequest = [TRDiscoveryRequest discoveryRequest];
     
     discoveryRequest.discoveryStartedCallback = ^(TRDiscoveryRequest * _Nonnull request)
     {
         //Discovery has started
     };
     
     discoveryRequest.discoveryEndedCallback = ^(TRDiscoveryRequest * _Nonnull request)
     {
         //Discovery has ended
     };
     
     discoveryRequest.nearbyDevicesChangedCallback = ^(TRDiscoveryRequest * _Nonnull request, NSArray<TRDevice *> * _Nonnull listOfDevices)
     {
         //The list of nearby devices has changed
     };
     
     discoveryRequest.errorEncounteredCallback = ^(TRDiscoveryRequest * _Nonnull request, BOOL discoveryHalted, NSError * _Nonnull error)
     {
         //An error was encountered during discovery
     };
     
     [directKey startDiscovery:discoveryRequest];
 }
 
 @endcode
 
 @param discoveryRequest a `TRDiscoveryRequest` object
 */
- (void) startDiscovery:(nonnull TRDiscoveryRequest*)discoveryRequest;


/**
 Stops the active discovery
 
 _Since 1.0_
 */
- (void) stopDiscovery;
@end


#pragma mark - Device interaction functionality

/**
 TRFramework Device Interaction
 */
@interface TRFramework(DeviceInteraction)


/**
 @return List of devices that have active communication sessions ongoing
 */
- (nonnull NSArray<TRDevice*>*) activeDevices;


/**
 @return List of devices that have active hosts sessions ongoing
 */
- (nonnull NSArray<TRHostSession*>*) activeHostSessions DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.2.0. Use ``-[TRFramework activeModuleSessions]``");


/**
 @return List of active module sessions
 */
- (nonnull NSArray<DKModuleSession*>*) activeModuleSessions;


/**
 Cancels an active connection to a `TRDevice`.  If an active
 requestOpen/primaryOpen is going, this cuts off communication and will result
 in a `TRFrameworkErrorUserCancelled` to be returned for that operation.

 The return value indicates whether the cancel request is able to be handled.
 There are certain cases where this method will return NO, such as when the
 device is not connected, or if a session is already ending, or if it has
 issued the unlock command to a broker.  In all cases, the requestOpen
 completion block will be invoked when the operation is complete.

 In all cases, the completionBlock passed into this method will be invoked
 after the session end block has been called.  In the case of a disconnected
 session, the completion block is immediately invoked.
 
 @param device the `TRDevice` to cancel a request on
 @param callback the `TRDeviceBlock` to notify caller of completion
 */
- (BOOL) cancelRequest:(nonnull TRDevice*)device completionBlock:(nonnull TRDeviceBlock)callback;

/**
 Checks whether there is an active session with a module.  If there is, then calling any module interaction method will return in error 0x06 Device Active.
 */
- (BOOL) isSessionLocked:(nonnull TRDevice*)device;

/**
 Request that the device be opened.
 
 _Since 1.0_
 
 @param device the device to open
 @param pinCode user pin code
 @param callback block used to notify caller of completion
 */
- (void) requestOpen:(nonnull TRDevice*)device
             pinCode:(nonnull NSString*)pinCode
     completionBlock:(nonnull TRDeviceOperationBlock)callback DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.2.0. Use ``-[TRFramework primaryOpen:completionBlock:]``");


/**
 Request that the device be opened.
 
 _Since 1.0_
 
 @param device the device to open
 @param pinCode user pin code
 @param updateRtcIfNeeded flag indicating if an automatic RTC update will be
 performed in certain error conditions. This action requires network access.
 @param callback block used to notify caller of completion
 */
- (void) requestOpen:(nonnull TRDevice*)device
             pinCode:(nonnull NSString*)pinCode
   updateRtcIfNeeded:(BOOL)updateRtcIfNeeded
     completionBlock:(nonnull TRDeviceOperationBlock)callback DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.2.0. Use ``-[TRFramework primaryOpen:completionBlock:]``");


/**
 Requests a device primary open operation
 
 _Since 4.0_
 
 The following is a code sample on how use primary open to open a device
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     NSString* pinCode = @"a user pin code";
     BOOL updateRtc = YES;

     
     DKOperationAuthentication* authentication = [DKOperationAuthentication userPin:pinCode];
     DKPrimaryOpenRequest* request = [[DKPrimaryOpenRequest alloc] init:device authentication:authentication updateRtcIfNeeded:updateRtc];
     
     [directKey primaryOpen:request completionBlock:^(DKPrimaryOpenResponse * _Nonnull response)
     {
         NSError* error = response.error;
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorOpenDeviceCardDataNotAccepted">TRFrameworkErrorOpenDeviceCardDataNotAccepted</a></code></td>
 <td>0x07</td>
 <td>
 The host lock has rejected the payload.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x904C - The host lock rejected the payload.</li>
 </ul>
 </td>
 <td>Verify the correct permission was used and try again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code></td>
 <td>0x18</td>
 <td>
 The calling application has passed an invalid parameter to the method.  Inspect the userInfo property in
 the NSError object for additional information.
 Possible reasons for this error:<br>
 <ul>
 <li>Any of the common errors referred to by <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></li>
 <li>If the <code><a href="../Classes/DKOperationAuthentication.html">DKOperationAuthentication</a></code> is created with module code auth and not a user pin.</li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorPrivacyModeEnabled">TRFrameworkErrorPrivacyModeEnabled</a></code></td>
 <td>0x24</td>
 <td>
 The DirectKey™ module has privacy mode enabled (i.e. – deadbolt is engaged).
 The following underlying errors cause this:<br>
 <ul>
 <li>0x907B - The DirectKey™ module rejected an open request because privacy mode is enabled.</li>
 </ul>
 </td>
 <td>Turn off privacy mode and try again. Privacy mode is a lock specific operation and will vary based on actual implementations.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorIncorrectAccessCode">TRFrameworkErrorIncorrectAccessCode</a></code></td>
 <td>0x34</td>
 <td>
 An incorrect access code was used.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9077 - An incorrect Access code was used.</li>
 </ul>
 </td>
 <td>Verify the correct access code is used and try the operation again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorAccessHourRestriction">TRFrameworkErrorAccessHourRestriction</a></code></td>
 <td>0x35</td>
 <td>
 The DirectKey™ module has rejected the open attempt because it is outside of the
 module's defined access hours.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x907A - Access hour restriction.</li>
 </ul>
 </td>
 <td>Wait until the access window and try again.  There is no way to determine the access
 hours programmatically unless the key is a DKT user.</td>
 </tr>
 </table>
 
 
 @param request the primary open request
 @param callback the block used to notify the caller of completion
 */
- (void) primaryOpen:(nonnull DKPrimaryOpenRequest*)request
     completionBlock:(nonnull DKPrimaryOpenBlock)callback;


/**
 Requests's a device secondary open operation
 
 _Since 4.0_
 
 The following is a code sample on how use secondary open to open a device
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     NSString* moduleCode = @"a module code";
     BOOL shouldReadConfig = YES; //Always recommend to pass true

     
     DKOperationAuthentication* authentication = [DKOperationAuthentication module:moduleCode];
     DKSecondaryOpenRequest* request = [[DKSecondaryOpenRequest alloc] init:device authentication:authentication shouldReadConfig:shouldReadConfig];
     
     [directKey secondaryOpen:request completionBlock:^(DKSecondaryOpenResponse * _Nonnull response)
     {
         NSError* error = response.error;
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code></td>
 <td>0x18</td>
 <td>
 The calling application has passed an invalid parameter to the method.  Inspect the userInfo property in
 the NSError object for additional information.
 Possible reasons for this error:<br>
 <ul>
 <li>Any of the common errors referred to by <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></li>
 <li>If the <code><a href="../Classes/DKOperationAuthentication.html">DKOperationAuthentication</a></code> is created with user pin auth and the credential user is not a DKT type user.</li>
 <li>If the module does not support secondary open.</li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 </table>
 
 
 @param request the secondary open request
 @param callback the block used to notify the caller of completion
 */
- (void) secondaryOpen:(nonnull DKSecondaryOpenRequest*)request
       completionBlock:(nonnull DKSecondaryOpenBlock)callback;


/**
 Remotely update a device RTC
  
 _Since 1.0_
 
 The following is a code sample on how update the RTC on a device
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     
     [directKey remoteUpdateRtc:device completionBlock:^(TRDevice * _Nonnull device, BOOL success, NSError * _Nullable error)
     {
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorRemoteRtcUpdateDownloadFailed">TRFrameworkErrorRemoteRtcUpdateDownloadFailed</a></code></td>
 <td>0x28</td>
 <td>The framework was unable to download the RTC update cookie from the server.</td>
 <td>Verify the mobile device has internet access and try again.</td>
 </tr>
 </table>
 
 
 @param device the device to update
 @param callback the block used to notify the caller of completion
 */
- (void) remoteUpdateRtc:(nonnull TRDevice*)device
         completionBlock:(nonnull TRDeviceOperationBlock)callback;

/**
 Triggers a soft reset of the DirectKey module.
  
 _Since 4.5.1_
 
 The following is a code sample on how soft reset a module.  Note: this operation requires online connectivity.
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     DKRemoteRebootRequest* request = [[DKRemoteRebootRequest alloc] init:device];

     [directKey remoteReboot:request completion:^(DKRemoteRebootResponse * _Nonnull response)
     {
         if (response.error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorRemoteRtcUpdateDownloadFailed">TRFrameworkErrorRemoteRtcUpdateDownloadFailed</a></code></td>
 <td>0x28</td>
 <td>The framework was unable to download the soft reset command from the server.</td>
 <td>Verify the mobile device has internet access and try again.</td>
 </tr>
 </table>
 
 
 @param request the request to reboot
 @param callback the block used to notify the caller of completion
 */
- (void) remoteReboot:(nonnull DKRemoteRebootRequest*)request
           completion:(nonnull DKRemoteRebootCompletionBlock)completion;

/**
 @return the current value of the CoreBluetooth manager state used by
 TRFramework.
 */
- (nullable NSNumber*) currentBluetoothState;


/**
 Requests a read of all audit log records on a device
 
 _Since 4.0_
 
 The following is a code sample on how to request an audit log read on a device
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     NSString* pinCode = @"a user pin code";
     
     DKOperationAuthentication* authentication = [DKOperationAuthentication userPin:pinCode];
     DKReadAuditLogRequest* request = [[DKReadAuditLogRequest alloc] init:device authentication:authentication];
     
     [directKey readAuditLog:request progressBlock:^(NSNumber * _Nonnull totalRead)
     {
         
         // Handle Progress Here = totalRead is the number of audit log records that have been read so far

     } completionBlock:^(DKReadAuditLogResponse * _Nonnull response)
     {
         NSError* error = response.error;
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
             
             NSArray* records = response.results;
             //use the returned results
         }
     }];
 }
 
 @endcode
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code></td>
 <td>0x18</td>
 <td>
 The calling application has passed an invalid parameter to the method.  Inspect the userInfo property in
 the NSError object for additional information.
 Possible reasons for this error:<br>
 <ul>
 <li>Any of the common errors referred to by <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></li>
 <li>If the <code><a href="../Classes/DKOperationAuthentication.html">DKOperationAuthentication</a></code> is created with user pin auth and the credential user is not a DKT type user.</li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 </table>
 
 
 @param request the request
 @param progressBlock callback to use if you wish to do view the progress of
 the operation
 @param callback the block used to notify the caller of completion
 */
- (void) readAuditLog:(nonnull DKReadAuditLogRequest*)request
        progressBlock:(nonnull DKReadAuditLogProgressBlock)progressBlock
      completionBlock:(nonnull DKReadAuditLogCompletionBlock)callback;

/**
 Requests that a connection be made to the specified module.  This only makes a
 BLE connection and does not transmit any data.
 
 This can be used in place of implementing the shouldConnect callback of
 `TRDiscoveryRequest`
 
 _Since 4.0.0_
 
 @param device The DirectKey module to connect to
 */
- (void) requestConnection:(nonnull TRDevice*)device;

/**
 Requests that a authenticated connection be made to the specified module.
 This will make a BLE connection to the module and then authenticate with the
 specified permission.
 
 This can be used in place of implementing the shouldConnect callback of
 `TRDiscoveryRequest`
 
 _Since 4.0.0_
 
 @param device The DirectKey module to connect to
 @param authentication The type of authentication to use
 */
- (void) requestAuthenticate:(nonnull TRDevice*)device authentication:(nonnull DKOperationAuthentication*)authentication;

@end

#pragma mark - Broker Configuration functionality

/**
 TRFramework Broker Configuration
 */
@interface TRFramework (BrokerConfiguration)

/**
  @return flag indicating if installer mode is enabled.
 */
- (BOOL) isInstallerModeEnabled;

/**
  @return the name of the framework user
 */
- (nonnull NSString*) keyName;

/**
  @return the description of the framework user
 */
- (nonnull NSString*) keyDescription;


/**
 The URL to the device inventory server.
 
 @warning This value is only used for dev and QA configurations.
 */
@property (nonatomic, copy, nullable) NSString* inventoryUrl;


/**
 Performs a Read Config operation on a DirectKey™ module
 
 The following is a code sample on how to request a read config on a device
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     NSString* moduleCode = @"a module code";
     
     DKOperationAuthentication* authentication = [DKOperationAuthentication module:moduleCode];
     DKReadConfigRequest* request = [[DKReadConfigRequest alloc] init:device authentication:authentication];
     
     [directKey readConfig:request completionBlock:^(DKReadConfigResponse * _Nonnull response)
     {
         NSError* error = response.error;
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
             
             TRBrokerConfig* config = response.brokerConfig;
             // use the returned config
         }
         
     }];
 }
 
 @endcode
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code></td>
 <td>0x18</td>
 <td>
 The calling application has passed an invalid parameter to the method.  Inspect the userInfo property in
 the NSError object for additional information.
 Possible reasons for this error:<br>
 <ul>
 <li>Any of the common errors referred to by <code><a href="../Classes/DKOperationRequest.html#/c:objc(cs)DKOperationRequest(py)intentType">DKOperationRequest.intentType</a></code></li>
 <li>If the <code><a href="../Classes/DKOperationAuthentication.html">DKOperationAuthentication</a></code> is created with user pin auth and the credential user is not a DKT type user.</li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 </table>
 
 @param request the `DKReadConfigRequest` to perform the operation on.
 @param callback block used to notify the caller of completion
 */
- (void) readConfig:(nonnull DKReadConfigRequest*)request
    completionBlock:(nonnull DKReadConfigBlock)callback;

/**
 Performs a Read Config operation on a DirectKey™ module
 
 @param device the device to perform the operation on
 @param pinCode the credential user's pin code
 @param callback block used to notify the caller of completion
 <ul>
 <li><b>brokerConfig</b> - <i>the `TRBrokerConfig` read from the module</i></li>
 <li><b>error</b> - <i>the error on the operation, if any</i></li>
 </ul>
 */
- (void) readBrokerConfig:(nonnull TRDevice*)device
                  pinCode:(nonnull NSString*)pinCode
          completionBlock:(nonnull void (^)(TRBrokerConfig* _Nullable brokerConfig, NSError* _Nullable error))callback DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``-[TRFramework readConfig:completionBlock:]``");


/**
 Performs a Write Config operation on a DirectKey™ module
 
 The following is a code sample on how to request a write config on a device
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     NSString* moduleCode = @"a module code";
     
     // Normal operation is to always read a broker config, and then edit it before writing
     // it back.  This prevents resetting any values because of omission or error.
     TRBrokerConfig* config = [self getBrokerConfigFromRead];
     
     DKOperationAuthentication* authentication = [DKOperationAuthentication module:moduleCode];
     DKWriteConfigRequest* request = [[DKWriteConfigRequest alloc] init:device authentication:authentication config:config];
     
     [directKey writeConfig:request completionBlock:^(DKWriteConfigResponse * _Nonnull response)
     {
         NSError* error = response.error;
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code></td>
 <td>0x18</td>
 <td>
 The calling application has passed an invalid parameter to the method.  Inspect the userInfo property in
 the NSError object for additional information.
 Possible reasons for this error:<br>
 <ul>
 <li>Any of the common errors referred to by <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></li>
 <li>If the <code><a href="../Classes/DKOperationAuthentication.html">DKOperationAuthentication</a></code> is created with user pin auth and the credential user is not a DKT type user.</li>
 <li>If the <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)txPower">TRBrokerConfig.txPower</a></code> is not between 0 and 100.</li>
 <li>If the <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)advertisingRate">TRBrokerConfig.advertisingRate</a></code> is not between 0 and 0xFF.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)iBeaconIsSupported">TRBrokerConfig.iBeaconIsSupported</a></code> is true, and the <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)iBeaconMajor">TRBrokerConfig.iBeaconMajor</a></code> is not between 0 and 0xFFFF.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)iBeaconIsSupported">TRBrokerConfig.iBeaconIsSupported</a></code> is true, and the <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)iBeaconMinor">TRBrokerConfig.iBeaconMinor</a></code> is not between 0 and 0xFFFF.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)iBeaconIsSupported">TRBrokerConfig.iBeaconIsSupported</a></code> is true, and the <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)iBeaconProximityUuid">TRBrokerConfig.iBeaconProximityUuid</a></code> is not exactly 16 bytes.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)moduleCodeSupported">TRBrokerConfig.moduleCodeSupported</a></code> is true, and user pin auth was used for the request, AND <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)moduleCode">TRBrokerConfig.moduleCode</a></code> is non null. Essentially when user pin auth is used, the module code cannot be written.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)moduleCodeSupported">TRBrokerConfig.moduleCodeSupported</a></code> is true, and module code auth was used for the request, AND <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)moduleCode">TRBrokerConfig.moduleCode</a></code>is not exactly 4 digits. Essentially when module code auth is used, the module code must always be written.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)accessCodeSupported">TRBrokerConfig.accessCodeSupported</a></code> is true, and <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)accessCodeRequired">TRBrokerConfig.accessCodeRequired</a></code> is true, and the <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)accessCode">TRBrokerConfig.accessCode</a></code> is not exactly seven digits.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)timedAccessSupported">TRBrokerConfig.timedAccessSupported</a></code> is true, and a <code><a href="../Classes/DKTimedAccess.html#/c:objc(cs)DKTimedAccess(py)startTime">DKTimedAccess.startTime</a></code> is not between 0 and 1440.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)timedAccessSupported">TRBrokerConfig.timedAccessSupported</a></code> is true, and a <code><a href="../Classes/DKTimedAccess.html#/c:objc(cs)DKTimedAccess(py)endTime">DKTimedAccess.endTime</a></code>is not between 0 and 1440.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)timedAccessSupported">TRBrokerConfig.timedAccessSupported</a></code> is true, and a <code><a href="../Classes/DKTimedAccess.html#/c:objc(cs)DKTimedAccess(py)endTime">DKTimedAccess.endTime</a></code>is before <code><a href="../Classes/DKTimedAccess.html#/c:objc(cs)DKTimedAccess(py)startTime">DKTimedAccess.startTime</a></code>.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)timedAccessSupported">TRBrokerConfig.timedAccessSupported</a></code> is true, and a <code><a href="../Classes/DKTimedAccess.html">DKTimedAccess</a></code> does not have any days enabled.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)advancedBeaconingSupported">TRBrokerConfig.advancedBeaconingSupported</a></code> is true, and a <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)burstModeRate">TRBrokerConfig.burstModeRate</a></code> is not between 20ms and 10 seconds.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)advancedBeaconingSupported">TRBrokerConfig.advancedBeaconingSupported</a></code> is true, and a <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)lowPowerModeRate">TRBrokerConfig.lowPowerModeRate</a></code> is not between 20ms and 10 seconds.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)advancedBeaconingSupported">TRBrokerConfig.advancedBeaconingSupported</a></code> is true, and a <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)normalModeRate">TRBrokerConfig.normalModeRate</a></code> is not between 20ms and 10 seconds.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)advancedBeaconingSupported">TRBrokerConfig.advancedBeaconingSupported</a></code> is true, and a <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)burstModeTxPower">TRBrokerConfig.burstModeTxPower</a></code> is not between 0 and 100.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)advancedBeaconingSupported">TRBrokerConfig.advancedBeaconingSupported</a></code> is true, and a <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)lowPowerModeTxPower">TRBrokerConfig.lowPowerModeTxPower</a></code> is not between 0 and 100.</li>
 <li>If <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)advancedBeaconingSupported">TRBrokerConfig.advancedBeaconingSupported</a></code> is true, and a <code><a href="../Classes/TRBrokerConfig.html#/c:objc(cs)TRBrokerConfig(py)normalModeTxPower">TRBrokerConfig.normalModeTxPower</a></code> is not between 0 and 100.</li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 </table>
 
 
 @param request the `DKWriteConfigRequest` to perform the operation on.
 @param callback block used to notify the caller of completion
 */
- (void) writeConfig:(nonnull DKWriteConfigRequest*)request
     completionBlock:(nonnull DKWriteConfigBlock)callback;


/**
 Performs a Write Config operation on a DirectKey™ module
 
 @param device the device to perform theo peration on
 @param pinCode the credential user's pin code
 @param config the `TRBrokerConfig` to write to the DirectKey™ module
 @param callback block used to notify the caller of completion
 <ul>
 <li><b>error</b> - <i>the error on the operation, if any</i></li>
 </ul>
 */
- (void) writeBrokerConfig:(nonnull TRDevice*)device
                   pinCode:(nonnull NSString*)pinCode
                    config:(nonnull TRBrokerConfig*)config
           completionBlock:(nonnull void (^)(NSError* _Nullable error))callback DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``-[TRFramework writeConfig:completionBlock:]``");

/**
 Lists all `TRDeviceName`'s for an Owner
 
 @param owner the `TROwner` to search
 @param callback block used to notify the caller of completion
 <ul>
 <li><b>listOfDeviceNames</b> - <i>array of `TRDeviceName` objects</i></li>
 </ul>
 */
- (void) listDeviceNames:(nonnull TROwner*)owner completionBlock:(nonnull void (^)(NSArray<TRDeviceName*>* _Nonnull listOfDeviceNames))callback;



/**
 Lists all firmware sets in the framework database
 
 @param callback block used to notify the caller of completion
 <ul>
 <li><b>listOfFirmwareSets</b> - <i>array of `TRFirmwareSet` objects</i></li>
 </ul>
 */
- (void) listFirmwareSets:(nonnull void (^)(NSArray<TRFirmwareSet*>* _Nonnull listOfFirmwareSets))callback;


/**
 Lists all firmware sets for a product code in the framework database
 
 @param productCode a product code
 <ul>
 <li><b>listOfFirmwareSets</b> - <i>array of `TRFirmwareSet` objects</i></li>
 </ul>
 */
- (void) listFirmwareSetsForProduct:(nonnull NSString*)productCode completion:(nonnull void (^)(NSArray<TRFirmwareSet*>* _Nonnull listOfFirmwareSets))completion;


/**
 Lists all meterings framework database
 
 @param callback block used to notify the caller of completion
 <ul>
 <li><b>error</b> - <i>the error on the operation, if any</i></li>
 <li><b>listOfMeterings</b> - <i>array of `TRMetering` objects</i></li>
 </ul>
 */
- (void) listMeterings:(nonnull void (^)(NSError* _Nullable error, NSArray<TRMetering*>* _Nullable listOfMeterings))callback;


/**
 Requests a device install
 
 The following is a code sample on how to request a device install
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     TRDeviceName* deviceName = [self getSelectedDeviceName];
     
     NSString* pinCode = @"a user pin code";
     
     DKOperationAuthentication* authentication = [DKOperationAuthentication userPin:pinCode];
     TRDeviceInstallRequest* request = [TRDeviceInstallRequest requestWithDeviceName:deviceName device:device authentication:authentication];
     
     [directKey installDevice:request progressBlock:^(TRDeviceInstallRequest * _Nonnull request)
     {
         
         //Handle progress
         
     } completionBlock:^(TRDeviceInstallRequest * _Nonnull request, NSError * _Nullable error)
     {
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr><td colspan="4">Any sync error, see <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(im)requestSyncWithServer:">-[TRFramework requestSyncWithServer:]</a></code></td></tr>
 <tr>
 <td>TRFrameworkErrorSyncActive</td>
 <td>0x04</td>
 <td>Returned when there is an active network operation in progress.</td>
 <td>Wait until the sync operation is complete and try again.</td>
 </tr>
 <tr>
 <td>TRFrameworkErrorInvalidApiCall</td>
 <td>0x30</td>
 <td>
 The calling application has passed an invalid parameter to the method.  Inspect the userInfo property in
 the NSError object for additional information.
 Possible reasons for this error:<br>
 <ul>
 <li>
 Returned if the current user is not a Toolkit user.
 <br><br>
 Check <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(im)isInstallerModeEnabled:">-[TRFramework isInstallerModeEnabled:]</a></code>
 </li>
 <li>
 Returned if the product does not support installation
 </li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 </table>
 
 @param request the request to use, a `TRDeviceInstallRequest` object.
 @param progressCallback block used to notify caller of operation progress
 <ul>
 <li><b>request</b> - <i>install request</i></li>
 </ul>
 @param callback block used to notify the caller of completion
 <ul>
 <li><b>request</b> - <i>install request</i></li>
 <li><b>error</b> - <i>the error on the operation, if any</i></li>
 </ul>
 */
- (void) installDevice:(nonnull TRDeviceInstallRequest*)request
         progressBlock:(nonnull void (^)(TRDeviceInstallRequest* _Nonnull request))progressCallback
       completionBlock:(nonnull void (^)(TRDeviceInstallRequest* _Nonnull request, NSError* _Nullable error))callback;

/**
 Requests that the framework interrupt and cancel an Install operation.
 
 @param request the `TRDeviceInstallRequest` to cancel
 */
- (void) cancelInstall:(nonnull TRDeviceInstallRequest*)request;


/**
 Claims a DirectKey module.  Claiming a DirectKey module is the process by 
 which a NextGen DirectKey module is transferred from manufacturing inventory
 into a specific customer inventory.

 This process involves both BLE communication to the module, as well as online 
 communication to the DirectKey cloud services.
 
 The following is a code sample on how to use claimModule
 @code
 
 //Step 1: Discovery of a module to attempt claim
 
 //Callers must request that unclaimed modules be returned in the discovery.
 TRDiscoveryRequest* discoveryRequest = [TRDiscoveryRequest discoveryRequest];
 discoveryRequest.includeUnclaimedModules = @(YES);
 
 discoveryRequest.nearbyDevicesChangedCallback = ^(TRDiscoveryRequest * _Nonnull request, NSArray<TRDevice *> * _Nonnull listOfDevices)
 {
     for (TRDevice* device in listOfDevices)
     {
         if (device.isUnclaimed)
         {
             // Device is eligible to attempt a claimModule operation on.
         }
     }
 };
 
 
 //Step 2: Perform the claim
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     DKClaimModuleRequest* claimModuleRequest = [[DKClaimModuleRequest alloc] init:device];

     [directKey claimModule:claimModuleRequest progressCallback:^(DKClaimModuleRequest * _Nonnull request)
     {
         //Handle progress. The state property on the request object will
         //change as the claim operation progresses
         DKClaimModuleRequestState state = request.state;
         
     } completionCallback:^(DKClaimModuleResponse * _Nonnull response)
     {
         if (response.error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
         
         
     }];
 }
 
 @endcode
 
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr>
 <td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code>
 </td>
 </tr>
 <tr>
 <td colspan="4">Any sync error, see <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(im)requestSyncWithServer:">-[TRFramework requestSyncWithServer:]</a></code>
 </td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorOpenDeviceCardDataNotAccepted">TRFrameworkErrorOpenDeviceCardDataNotAccepted</a></code></td>
 <td>0x07</td>
 <td>The host lock has rejected the payload. The following underlying errors cause this:<br>
 <ul>
 <li>0x904C - The host lock rejected the payload</li>
 </ul>
 </td>
 <td>Verify the correct permission was used and try again</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code></td>
 <td>0x18</td>
 <td>
 The calling application has passed an invalid parameter to the method. Inspect the userInfo
 dictionary for additional information. Inspect <code><a href="../Constants.html#/c:@kTRFrameworkInvalidParamKey">kTRFrameworkInvalidParamKey</a></code> and <code><a href="../Constants.html#/c:@kTRFrameworkInvalidParamReasonKey">kTRFrameworkInvalidParamReasonKey</a></code> for more information.
 Possible reasons for this error:<br>
 <ul>
 <li>Any of the common errors referred to by <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></li>
 <li>If the <code><a href="../Classes/TRDevice.html">TRDevice</a></code> is already claimed.</li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidApiCall">TRFrameworkErrorInvalidApiCall</a></code></td>
 <td>0x30</td>
 <td>
 The calling application incorrectly called this method. Inspect the userInfo
 dictionary for additional information. Inspect <code><a href="../Constants.html#/c:@kTRFrameworkInvalidApiCallMethodKey">kTRFrameworkInvalidApiCallMethodKey</a></code> and <code><a href="../Constants.html#/c:@kTRFrameworkInvalidApiCallReasonKey">kTRFrameworkInvalidApiCallReasonKey</a></code> for more information.
 Possible reasons for this error:<br>
 <ul>
 <li>
 Returned if the module does not support the claim operation.  Only NextGen modules support this.
 <br><br>
 Check <code><a href="../Classes/TRDevice.html#/c:objc(cs)TRDevice(im)supportsClaimModule">-[TRDevice supportsClaimModule]</a></code>
 </li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSyncActive">TRFrameworkErrorSyncActive</a></code></td>
 <td>0x04</td>
 <td>Returned when there is an active network operation in progress.</td>
 <td>Wait until the sync operation is complete and try again.</td>
 </tr>
 </table>
 
 @param request the claim request
 @param progressCallback the progress callback
 @param completionCallback the completion callback
 */
- (void) claimModule:(nonnull DKClaimModuleRequest*)request
    progressCallback:(nonnull DKClaimModuleProgressBlock)progressCallback
  completionCallback:(nonnull DKClaimModuleCompletionBlock)completionCallback;



/**
 Requests that the framework interrupt and cancel a Claim Module operation
 
 @param request the `DKClaimModuleRequest` to cancel
 */
- (void) cancelClaimModule:(nonnull DKClaimModuleRequest*)request;




/**
 Returns a DirectKey module.  Return a DirectKey module is the process by which 
 a NextGen DirectKey module is transferred from customer inventory into back
 into manufacturing inventory

 This process involves both BLE communication to the module, as well as online 
 communication to the DirectKey cloud services.
 
 The following is a code sample on how to use returnModule
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     DKReturnModuleRequest* returnModuleRequest = [[DKReturnModuleRequest alloc] init:device];
     
     [directKey returnModule:returnModuleRequest progressCallback:^(DKReturnModuleRequest * _Nonnull request)
     {
         //Handle progress. The state property on the request object will
         //change as the return operation progresses
         DKReturnModuleRequestState state = request.state;
         
     } completionCallback:^(DKReturnModuleResponse * _Nonnull response)
     {
         if (response.error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 <table class="striped">
 <caption>Error summary</caption>
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr>
 <td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code>
 </td>
 </tr>
 <tr>
 <td colspan="4">Any sync error, see <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(im)requestSyncWithServer:">-[TRFramework requestSyncWithServer:]</a></code>
 </td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorOpenDeviceCardDataNotAccepted">TRFrameworkErrorOpenDeviceCardDataNotAccepted</a></code></td>
 <td>0x07</td>
 <td>The host lock has rejected the payload. The following underlying errors cause this:<br>
 <ul>
 <li>0x904C - The host lock rejected the payload</li>
 </ul>
 </td>
 <td>Verify the correct permission was used and try again</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code></td>
 <td>0x18</td>
 <td>
 The calling application has passed an invalid parameter to the method. Inspect the userInfo
 dictionary for additional information. Inspect <code><a href="../Constants.html#/c:@kTRFrameworkInvalidParamKey">kTRFrameworkInvalidParamKey</a></code> and <code><a href="../Constants.html#/c:@kTRFrameworkInvalidParamReasonKey">kTRFrameworkInvalidParamReasonKey</a></code> for more information.
 Possible reasons for this error:<br>
 <ul>
 <li>Any of the common errors referred to by <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></li>
 <li>If the <code><a href="../Classes/TRDevice.html">TRDevice</a></code> is already claimed.</li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidApiCall">TRFrameworkErrorInvalidApiCall</a></code></td>
 <td>0x30</td>
 <td>
 The calling application incorrectly called this method. Inspect the userInfo
 dictionary for additional information. Inspect <code><a href="../Constants.html#/c:@kTRFrameworkInvalidApiCallMethodKey">kTRFrameworkInvalidApiCallMethodKey</a></code> and <code><a href="../Constants.html#/c:@kTRFrameworkInvalidApiCallReasonKey">kTRFrameworkInvalidApiCallReasonKey</a></code> for more information.
 Possible reasons for this error:<br>
 <ul>
 <li>Returned if the module does not support the claim operation.  Only NextGen modules support this.
 <br><br>
 Check <code><a href="../Classes/TRDevice.html#/c:objc(cs)TRDevice(im)supportsClaimModule">-[TRDevice supportsClaimModule]</a></code>
 </li>
 <li>Returned if the current user is not a Toolkit user.
 <br><br>
 Check <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(im)isInstallerModeEnabled">-[TRFramework isInstallerModeEnabled]</a></code>
 </li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSyncActive">TRFrameworkErrorSyncActive</a></code></td>
 <td>0x04</td>
 <td>Returned when there is an active network operation in progress.</td>
 <td>Wait until the sync operation is complete and try again.</td>
 </tr>
 </table>

 @param request the return request
 @param progressCallback the progress callback
 @param completionCallback the completion callback
*/
- (void) returnModule:(nonnull DKReturnModuleRequest*)request
     progressCallback:(nonnull DKReturnModuleProgressBlock)progressCallback
   completionCallback:(nonnull DKReturnModuleCompletionBlock)completionCallback;


/**
 Requests that the framework interrupt and cancel a Return Module operation
 
 @param request the `DKReturnModuleRequest` to cancel
 */
- (void) cancelReturnModule:(nonnull DKReturnModuleRequest*)request;



/**
 Begins a Firmware Flashing operation
 
 The following is a code sample on how to request a firmware flash on a device
 @code
 
 TRFramework* directKey = [TRFramework sharedFramework];
 
 if (directKey != nil)
 {
     TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
     TRFirmwareSet* firmwareSet = [self getSelectedFirmwareSet];
     
     NSString* pinCode = @"a user pin code";
     
     DKOperationAuthentication* authentication = [DKOperationAuthentication userPin:pinCode];
     TRDeviceFlashRequest* request = [TRDeviceFlashRequest requestWithFirmwareSet:firmwareSet device:device authentication:authentication];
     
     [directKey flashFirmware:request progressBlock:^(TRDeviceFlashRequest * _Nonnull request)
     {
         
         //Handle progress
         
     } completionBlock:^(TRDeviceFlashRequest * _Nonnull request, NSError * _Nullable error)
     {
         if (error != nil)
         {
             //Handle the error
         }
         else
         {
             //Handle success
         }
     }];
 }
 
 @endcode
 
 
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr><td colspan="4">Any common error, see <code><a href="../Classes/DKOperationResponse.html#/c:objc(cs)DKOperationResponse(py)error">DKOperationResponse.error</a></code></td></tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorSyncActive">TRFrameworkErrorSyncActive</a></code></td>
 <td>0x04</td>
 <td>Returned when there is an active network operation in progress.</td>
 <td>Wait until the sync operation is complete and try again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidApiCall">TRFrameworkErrorInvalidApiCall</a></code></td>
 <td>0x30</td>
 <td>
 The calling application incorrectly called this method  Inspect the userInfo property in
 the NSError object for additional information.
 Possible reasons for this error:<br>
 <ul>
 <li>
 Returned if the current user is not a Toolkit user.
 <br><br>
 Check <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(im)isInstallerModeEnabled:">-[TRFramework isInstallerModeEnabled:]</a></code>
 </li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 </table>
 
 
 @param request the `TRDeviceFlashRequest` to use
 @param progressCallback block used to notify caller of progress
 <ul>
 <li><b>request</b> - <i>flash request</i></li>
 </ul>
 @param callback block used to notify the caller of completion
 <ul>
 <li><b>request</b> - <i>flash request</i></li>
 <li><b>error</b> - <i>the error on the operation, if any</i></li>
 </ul>
 */
- (void) flashFirmware:(nonnull TRDeviceFlashRequest*)request
         progressBlock:(nonnull void (^)(TRDeviceFlashRequest* _Nonnull request))progressCallback
       completionBlock:(nonnull void (^)(TRDeviceFlashRequest* _Nonnull request, NSError* _Nullable error))callback;

/**
 Begins a Firmware Flashing operation
 
 @param request the `TRDeviceFlashRequest` to use
 @param pinCode credential users Pin Code
 @param progressCallback block used to notify caller of progress
 <ul>
 <li><b>request</b> - <i>flash request</i></li>
 </ul>
 @param callback block used to notify the caller of completion
 <ul>
 <li><b>request</b> - <i>flash request</i></li>
 <li><b>error</b> - <i>the error on the operation, if any</i></li>
 </ul>
 */
- (void) flashFirmware:(nonnull TRDeviceFlashRequest*)request
               pinCode:(nonnull NSString*)pinCode
         progressBlock:(nonnull void (^)(TRDeviceFlashRequest* _Nonnull request))progressCallback
       completionBlock:(nonnull void (^)(TRDeviceFlashRequest* _Nonnull request, NSError* _Nullable error))callback DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use  ``-[TRFramework flashFirmware:progressBlock:completionBlock:]``");


/**
 Requests to cancel a Flashing operation
 
 @param request the `TRDeviceFlashRequest` to cancel
 */
- (void) cancelFlash:(nonnull TRDeviceFlashRequest*)request;


/**
 Method to update Payload for a particular key by validating Payload String.
 
 _Since 3.0.3.111_

 
 @param request Plain/Decrypted Payload String.
 @param callback block used to notify caller of completion
 <ul>
 <li><b>request</b> - <i>payload request</i></li>
 <li><b>error</b> - <i>the error on the operation, if any</i></li>
 </ul>
 */
- (void) updatePayload:(nonnull TRPayloadRequest*)request
       completionBlock:(nonnull void (^)(TRPayloadRequest* _Nonnull request, NSError* _Nullable error))callback;


/**
 Saves a user pin that is uploaded upon the next activity or full sync.
 
 @param pin a credential user PIN code
 */
- (void) setPendingUserPin:(nonnull NSString*)pin;

@end

#pragma mark - Device Diagnostics

/**
 TRFramework Diagnostics
 */
@interface TRFramework(Diagnostics)

/**
 Checks the local database for a local key identity and returns true if it is found.
 
 @note When this method returns NO, then a call to
 ``-[TRFramework setAuthorizationCode:syncUrl:pinCode:completionBlock:]``  is
 needed.
 
 _Since 4.2.0_
 
 @return boolean indicating whether the framework is authorized or not.
 */
- (BOOL) isAuthorized;

 
/**
 Gets the local device serial number
 
 _Since 1.0_
 
 @return a digit string, or nil if the framework has not been authorized
*/
- (nullable NSString*) localDeviceSerialNumber;


/**
 Gets the local device system code
 
 _Since 3.0_
 
 @return a hex string, or nil if the framework has not been authorized
 */
- (nullable NSString*) localDeviceSystemCode;


/**
 Owner for the local device. Returns nil when the framework has not been authorized.
 
 @return local device owner
 */
- (nullable TROwner*) localDeviceOwner;


/**
 Checks to see if BTLE is supported on the current system.
 
 _Since 1.0_
 
 @note This will return NO on devices such as the iPhone 4 that have Core
 Bluettooth but do not have BTLE hardware.
 
 @return flag indicating if BTLE is supported on the current device
 */
- (BOOL) isBTLESupported;


/**
 Checks the local device credential against the system clock
 
 _Since 1.0_
 
 @return YES if the current system time is within the valid window of the
 local device credential
 */
- (BOOL) isLocalDeviceUpToDate;

/**
 Gets the local device credential start time
 
 _Since 1.0_
 
 @return local device credential start date.
 */
- (nullable NSDate*) localDeviceCredentialStartDate;

/**
 Gets the local device credential end time
 
 _Since 1.0_
 
 @return local device credential end date.
 */
- (nullable NSDate*) localDeviceCredentialEndDate;


/**
 @return the number of debug log entries
 */
- (NSUInteger) countDebugLogs;


/**
 Returns a list of `TRLogEntry` objects for all device operations in the past 30 days
 
 @param offset record offset
 @param limit number of records to load
 @return list of log entries
 */
- (nonnull NSArray<TRLogEntry*>*) listDebugLogs:(nullable NSNumber*)offset limit:(nullable NSNumber*)limit;


/**
 Clears the debug log.
 
 @warning If manually cleared the records will not be sync'd to the server.
 */
- (void) clearDebugLog;


/**
 Returns flag indicating if debug logging is enabled for the local serial number.
 
 @return YES if debug logging is enabled, NO if not.
 */
- (BOOL) isDebugLoggingEnabled;

/**
 Adds an entry to the logging database with level of Debug
 
 @param category string category
 @param action string action
 @param duration duration of the operation.  (nil if duration does not apply)
 @param message string message
 @param otherContext string other context.
 */
- (void) logDebug:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;


/**
 Adds an entry to the logging database with level of Info
 
 @param category string category
 @param action string action
 @param duration duration of the operation.  (nil if duration does not apply)
 @param message string message
 @param otherContext string other context.
 */
- (void) logInfo:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;


/**
 Adds an entry to the logging database with level of Warn
 
 @param category string category
 @param action string action
 @param duration duration of the operation.  (nil if duration does not apply)
 @param message string message
 @param otherContext string other context.
 */
- (void) logWarn:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;


/**
 Adds an entry to the logging database with level of Error
 
 @param category string category
 @param action string action
 @param duration duration of the operation.  (nil if duration does not apply)
 @param message string message
 @param otherContext string other context.
 */
- (void) logError:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;



/**
 Adds an entry to the logging database with level of Debug
 
 @param category string category
 @param action string action
 @param duration duration of the operation.  (nil if duration does not apply)
 @param deviceSerialNumber serial number of the `TRDevice`. (nil if device
 serial does not apply)
 @param message string message
 @param otherContext string other context.
 */
- (void) logDebug:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;


/**
 Adds an entry to the logging database with level of Info
 
 @param category string category
 @param action string action
 @param duration duration of the operation.  (nil if duration does not apply)
 @param deviceSerialNumber serial number of the `TRDevice`. (nil if device
 serial does not apply)
 @param message string message
 @param otherContext string other context.
 */
- (void) logInfo:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;


/**
 Adds an entry to the logging database with level of Warn
 
 @param category string category
 @param action string action
 @param duration duration of the operation.  (nil if duration does not apply)
 @param deviceSerialNumber serial number of the `TRDevice`. (nil if device
 serial does not apply)
 @param message string message
 @param otherContext string other context.
 */
- (void) logWarn:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;


/**
 Adds an entry to the logging database with level of Error
 
 @param category string category
 @param action string action
 @param duration duration of the operation.  (nil if duration does not apply)
 @param deviceSerialNumber serial number of the `TRDevice`. (nil if device
 serial does not apply)
 @param message string message
 @param otherContext string other context.
 */
- (void) logError:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;


/**
 @return a count of beacon log records in the framework database
 */
- (NSUInteger) countBeaconLogs;


/**
 Lists a portion of the `TRBeacon` objects from the local database
 
 @param offset the offset to begin fetching from.
 @param limit the total number of records to fetch
 @return a list of `TRBeacon` objects
 */
- (nonnull NSArray<TRBeacon*>*) listBeaconLogs:(nullable NSNumber*)offset limit:(nullable NSNumber*)limit;


/**
 Removes all local database entries in the Beacon Log
 */
- (void) clearBeaconLog;


/**
 Attempts to read a framework keychain entry in order to verify keychain access
 level permissions.
 
 @note This is meant to be used as a pre-flight checking before initializing
 the framework in certain cases where the framework might be used from the
 background (ie - Apple Watch).
 
 @return NO if the keychain access fails with errSecInteractionNotAllowed
 indicating the access level is not sufficient.
 */
+ (BOOL) checkKeychainAccessLevel;

/**
 @return the server api version number.
 */
- (nullable NSNumber*) serverApiVersion;

@end

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
#pragma mark - Client Meta Data
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

/**
 TRFramework Client Meta Data Category
 */
@interface TRFramework (ClientMetaData)

/**
 Clears all client meta data from the local database
 */
- (void) clearClientMetaData;


/**
 @return a dictionary with all client meta data fields in it.
 */
- (nonnull NSDictionary<NSString*, NSString*>*) getAllClientMetaData;


/**
 @param key the key value to lookup
 @return a single client meta data value from the local database.
 */
- (nullable NSString*) getClientMetaDataValue:(nonnull NSString*)key;

/**
 Sets a single client meta data value
 
 @param key key
 @param value value
 */
- (void) setClientMetaDataValue:(nonnull NSString*)key value:(nonnull NSString*)value;


/**
 Removes a single client meta data value
 
 @param key key
 */
- (void) clearClientMetaDataValue:(nonnull NSString*)key;

@end

/**
 TRFramework Features
 */
@interface TRFramework (Feature)


/**
 Method to determine if a given `TRFeature` is available
 
 _Author Ryan DeVore_<br>
 _Since 3.1.0_
 
 @param feature the `TRFeature` to check
 @return YES if the feature is available, NO if not
 */
- (BOOL) hasFeature:(TRFeature)feature;

@end

/**
 TRFramework Build Information
 */
@interface TRFramework (BuildInformation)

/**
 @return the version string
 
 _Author Ryan DeVore_<br>
 _Since 1.0.0_
 */
+ (nonnull NSString*) versionString;

/**
 @return the build branch
 
 _Author Ryan DeVore_<br>
 _Since 3.2.0_
 */
+ (nonnull NSString*) buildBranch;

/**
 @return the full hash of the Git latest git commit
 
 _Author Ryan DeVore_<br>
 _Since 3.2.0_
 */
+ (nonnull NSString*) buildCommitHash;

/**
 @return the date the framework was built on
 
 _Author Ryan DeVore_<br>
 _Since 3.2.0_
 */
+ (nonnull NSString*) buildDate;

@end

/**
 TRFramework Firmware Side Load Category
 */
@interface TRFramework (FirmwareSideLoad)


/**
 Imports a binary firmware file into the framework database
 
 _Author Ryan DeVore_<br>
 _Since 4.0.0_
 
 @param filePath path to the firmware file
 @param product product code
 @param completion block to notify callers when the operation is
 complete
 <ul>
 <li><b>firmwareSet</b> - <i>the `TRFirmwareSet`</i></li>
 <li><b>error</b> - <i>the error (if any) on the operation</i></li>
 </ul>
 */
- (void) importFirmareFile:(nonnull NSURL*)filePath
                   product:(nonnull NSString*)product
                completion:(nonnull void (^)(TRFirmwareSet* _Nullable firmwareSet, NSError* _Nullable error))completion;

/**
 Deletes a SideLoad firmware set from the framework database
 
 _Author Ryan DeVore_<br>
 _Since 4.0.0_
 
 @param firmwareSet firmware set to delete
 @param completion block to notify callers when the operation is complete
 <ul>
 <li><b>error</b> - <i>the error (if any) on the operation</i></li>
 </ul>
 */
- (void) deleteFirmwareSet:(nonnull TRFirmwareSet*)firmwareSet
                completion:(nonnull void (^)(NSError* _Nullable error))completion;


@end

/**
 TRFramework Internal Tools Support
 */
@interface TRFramework (InternalToolsSupport)

/**
 Internal Use Only - For Testing
 
 @param config loads framework configuration
 */
- (void) loadConfig:(nullable NSDictionary*)config;

/**
 Internal Use Only - For Testing
 */
- (void) setEnvironmentKey:(nullable NSData*)data version:(int)version;

@end


/**
 NSData GZip extensions
 */
@interface NSData (DKFrameworkNSDataExtensions)

/**
 Compresses the NSData and returns
 */
- (nullable NSData*) dkGZip;

@end
