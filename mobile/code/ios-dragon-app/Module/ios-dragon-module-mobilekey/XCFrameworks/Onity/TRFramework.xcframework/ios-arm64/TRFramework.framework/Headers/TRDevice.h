//
//  TRDevice.h
//  TRFramework
//
//  Created by Ryan DeVore on 9/4/14.
//  Copyright (c) 2014 UTC Climate Controls & Security. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKAuthorizationAction.h>

@class TROwner;
@class DKModuleAdvertisement;

/**
 Enum describing the different states that a module connection can be in
 
 @note To get a string representation, use `TRDeviceConnectionStateToString`
 */
typedef NS_ENUM(NSUInteger, TRDeviceConnectionState)
{
    /**
     There is no BLE connection
     */
    TRDeviceConnectionStateDisconnected,
    
    /**
     The framework is attempting to make a BLE connection to the module.
     */
    TRDeviceConnectionStateConnecting,
    
    /**
     The framework has successfully made a BLE connection to a module.
     */
    TRDeviceConnectionStateConnected,
    
    /**
     The framework is Authenticating with the DirectKey™ module.
     */
    TRDeviceConnectionStateAuthenticating,
    
    /**
     The framework has successfully Authenticated with the DirectKey™ module.
     */
    TRDeviceConnectionStateAuthenticated,
    
    /**
     There is another active TRDevice object that is in the middle of authenticating with the module.
     */
    TRDeviceConnectionStateAuthenticatingOther,
    
    /**
     There is another active TRDevice object that has authenticated with the module.
     */
    TRDeviceConnectionStateAuthenticatedOther,
    
    /**
     The framework is disconnecting from the module.
     */
    TRDeviceConnectionStateDisconnecting,
    
    /**
     The framework is tethered to the module.
     */
    TRDeviceConnectionStateTethered,
};


/**
 @param state a `TRDeviceConnectionState`
 @return string value representing the connection state
 */
NSString* _Nonnull TRDeviceConnectionStateToString(TRDeviceConnectionState state);

/**
 TRDevice encapsulates data commonly requested from a specific device. TRDevice
 objects are used in both the sync, discovery and device interaction portions
 of the framework
 
 _Since 1.0_
 */
@interface TRDevice : NSObject

/**
 The module Serial Number as a string
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*	serialNumber;

/**
 The Device Name from the permission
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*	deviceName;

/**
 The Device Description from the permission
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*	deviceDescription;

/**
 The most recent RSSI value from BLE scanning
 */
@property (nonatomic, strong, readonly, nullable)   NSNumber*	lastRSSIValue;

/**
 The current average RSSI value from BLE scanning
 */
@property (nonatomic, strong, readonly, nullable)   NSNumber*   averageRSSIValue;

/**
 The Access Category from the permission
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*	accessCategory;

/**
 The Access Category Description from the permission
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*	accessCategoryDescription;

/**
 The Owner name from the permission
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*	ownerName;

/**
 The last time this object was updated.  Used to know how stale a BLE advertisement might be.
 */
@property (nonatomic, strong, readonly, nullable)   NSDate*     lastUpdated;

/**
 The Permission ID
 */
@property (nonatomic, strong, readonly, nonnull)    NSNumber*	permissionId;

/**
 The Permission Name
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*	permissionName;

/**
 The Permission Description
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*	permissionDescription;

/**
 The Access Start Date from the permission
 */
@property (nonatomic, strong, readonly, nullable)   NSDate*     accessStartDate;

/**
 The Access End Date from the permission
 */
@property (nonatomic, strong, readonly, nullable)   NSDate*     accessEndDate;

/**
 The Card Category Name from the Permission
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*   cardCategoryName;

/**
 The Card Category Description from the Permission
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*   cardCategoryDescription;

/**
 The Set ID from the permission
 */
@property (nonatomic, copy, readonly, nonnull)      NSString*   setId;

/**
 Permission meta data in a dictionary with string keys and values
 */
@property (nonatomic, strong, readonly, nonnull)    NSDictionary<NSString*, NSString*>* metaData;

/**
 The Location Latitude from the permission
 */
@property (nonatomic, strong, readonly, nullable)   NSNumber*   latitude;

/**
 The Location Longitude from the permission
 */
@property (nonatomic, strong, readonly, nullable)   NSNumber*   longitude;

/**
 @return a nullable authorization action.  Only valid for next gen credentials.  This gives the
 caller extra information about how a credential may be used.  If non nil, cast to a DKAuthenticationAction
 */
@property (nonatomic, assign, nullable) NSNumber* authorizationAction;

/**
 Flag indicating if this module was just discovered
 
 @note When this is set to NO, it means the device has previously been
 discovered and is still in range
 */
@property (assign, readonly) BOOL isNew;

/**
 @return Number of seconds since the last beacon, or 0.
 */
- (NSTimeInterval) timeSinceLastUpdate;

/**
 Flag indicating if this module is within the Intent to Open range
 */
@property (assign, readonly) BOOL isWithinIntentRegion;

/**
 Flag indicating if this module has just entered the Intent To Open Region
 */
@property (assign, readonly) BOOL didEnterIntentRegion;

/**
 Flag indicating if this module has just exited the Intent To Open Region
 */
@property (assign, readonly) BOOL didExitIntentRegion;


/**
 Flag indicating a connected host session is active for this device.
 */
@property (assign, readonly) BOOL hasActiveHostSession;

/**
 Flag indicating if the module uses legacy communication protocols
 */
- (BOOL) usesLockboxSession;

/**
 Flag indicating if the module has been claimed by a customer.
 */
- (BOOL) isUnclaimed;

/**
 Returns a flag indicating if the device supports mode 4 communication
 */
- (BOOL) supportsMode4;

/**
 @return flag indicating if this module supports mode 6 communication
 */
- (BOOL) supportsMode6;

/**
 @return flag indicating if this module supports mode 7 communication
 */
- (BOOL) supportsMode7;

/**
 @return flag indicating if this module supports mode 8 communication
 */
- (BOOL) supportsMode8;

/**
 @return flag indicating if this module supports the claim module action
 */
- (BOOL) supportsClaimModule;

/**
 @return flag indicating if a flash is being processed by the firmware
 */
- (BOOL) isFlashPending;

/**
 @return the BLE friendly name
 */
- (nullable NSString*) bleFriendlyName;

/**
 The most recent `DKModuleAdvertisement`
 */
@property (nonatomic, strong, nullable, readonly) DKModuleAdvertisement* advertisement;

/**
 Returns a value indicating whether the advertisement lock state bits are 
 interpreted differently.<br/>
 <br/>
 When true, use the following methods to query lock state:<br/>
 ``-[TRDevice isLockboxShaftUnlocked]``<br/>
 ``-[TRDevice isLockboxShackleRemoved]``<br/>
 ``-[TRDevice isLockboxKeyContainerRemoved]``<br/>
 <br/>
 When false, the default methods should be used:<br/>
 ``-[TRDevice isDoorOpen]``<br/>
 ``-[TRDevice isDoorUnLocked]``<br/>
 ``-[TRDevice isPrivacyDeadboltSet]``<br/>
 ``-[TRDevice isRtcResetRequired]``<br/>
 <br/>

 @return BOOL indicating if the module uses lockbox state flags
*/
- (BOOL) usesLockboxStateFlags;


/**
 Returns a flag indicating whether this `TRDevice` object can be connected to
 over BTLE.  This flag is true when the `TRDevice` object is obtained from a
 scanning operation, and false if the `TRDevice` is obtained from a list
 authorized devices operation.
 
 @return BOOL indicating if the module can connect
 */
- (BOOL) canConnect;

/**
 @return BOOL indicating if the auth cookie is a Key Device Permission
 */
- (BOOL) isKeyDevicePermission;

/**
 @return BOOL indicating if the auth cookie is a Key Owner Permission
 */
- (BOOL) isKeyOwnerPermission;

/**
 @return BOOL indicating if a Key Device Permission exists for this module
 */
- (BOOL) hasKeyDevicePermission;

/**
 @return BOOL indicating if a Key Owner Permission exists for this module
 */
- (BOOL) hasKeyOwnerPermission;

/**
 @return the underlying `TRDeviceConnectionState` to the module
 */
- (TRDeviceConnectionState) connectionState;


/**
 @return string representing the session state when the request open operation
 was initiated.
 */
- (nullable NSString*) sessionStateOnIntent;


/**
 This flag will be true when the `TRDevice` is obtained from a list authorized
 devices or when scanning.  This flag may false when scanning with
 `TRDiscoveryRequest.filterByPermission` set to false.

 @return BOOL indicating whether this `TRDevice` object has permissions to
 attempt an open
 */
- (BOOL) hasPermission;

/**
 Checks for an active session with this peripheral and returns the session
 locked property. This is a way for calling apps to do a check and make sure
 that there are no ongoing module operations. Calling this should help prevent
 `TRFrameworkErrorDeviceActive` errors from occurring.
 
 @return YES if the module session is locked, NO otherwise
 */
- (BOOL) isSessionLocked;

/**
 @return the broker battery capacity as reported in the last advertisement
 recorded
 
 @note nil if not available, or an integer from 0-100
 */
- (nullable NSNumber*) brokerBatteryCapacity;

/**
 @return BOOL indicating if the door is locked.
 */
- (BOOL) isDoorUnLocked;

/**
 @return BOOL indicating if the door is open
 */
- (BOOL) isDoorOpen;


/**
 @return BOOL indicating if the privacy deadbolt is set
 */
- (BOOL) isPrivacyDeadboltSet;


/**
 @return BOOL indicating if an RTC reset is required
 */
- (BOOL) isRtcResetRequired;


/**
 @return The owner of this device
 */
- (nullable TROwner*) getOwner;


/**
 @return The system code of the device
 */
- (nullable NSString*) brokerSystemCode;

/**
 @return NSNumber representing the event counter of the last advertisement, if
 any
 */
- (nullable NSNumber*) rmsEventCounter;

/**
 @return NSData representing the encrypted event data of the last advertisement
 , if any
 */
- (nullable NSData*) rmsEncryptedEventData;

/**
 @return NSNumber representing the unique identifier for the authentication
 cookie associated with this device
 */
- (nonnull NSNumber*) authCookieNumber;

/**
 Flag indicating whether Tethering is supported for this device.
 
 _Since 4.0.2_
 */
@property (assign, readonly) BOOL tetheringSupported;

/**
 * Returns flag indicating whether Tethering is enabled for this device.
 
 * @since 4.0.2
 */
@property (assign, readonly) BOOL isRemoteRtcUpdateSupported;

/**
 Flag indicating whether Tethering is enabled for this device.
 
 _Since 4.0.2_
 */
@property (assign, readonly) BOOL tetheringEnabled;

/**
 The tethering timeout in seconds.
 
 _Since 4.0.2_
 */
@property (assign, readonly) int tetheringTimeout;

@end


/**
 The TROpenDeviceMetrics category defines a handful of methods that can be
 used to obtain statistical information about the last open device operation
 performed on the `TRDevice` object.
 */
@interface TRDevice (TROpenDeviceMetrics)


/**
 @return the duration (in seconds) of the last action performed on the module
 
 @note returns 0 if no time is available
 */
- (NSTimeInterval) lastActionDuration;

/**
 @return the duration (in seconds) of the active BTLE connect and communication
 time of the last operation performed with this module.
 
 @note returns 0 if no time is available
 */
- (NSTimeInterval) lastActionActiveDuration;


/**
 @return the duration (in seconds) of the connection time on the last action
 performed with this module.
 
 @note returns 0 if no time is available
 */
- (NSTimeInterval) lastActionConnectDuration;


/**
 @return the duration of module communication time (in seconds) of the last
 action performed
 
 @note returns 0 if no time is available
 */
- (NSTimeInterval) lastActionCommDuration;


/**
 @return the duration (in seconds) of the time the last operation was called
 and when it completes.
 
 @note returns 0 if no time is available
 */
- (NSTimeInterval) lastActionUserIntentDuration;

/**
 @return the number of BTLE connection retries needed
 */
- (NSUInteger) connectRetries;

/**
 @return the total BTLE packets sent, or 0
 */
- (NSUInteger) txTotalPackets;

/**
 @return the total number of BTLE packets re-sent, or 0
 */
- (NSUInteger) txRetryPackets;


/**
 @return the total BTLE packets received, or 0
 */
- (NSUInteger) rxTotalPackets;

/**
 @return returns the total number of BTLE packets the module has requested to be
 re-sent, or 0
 */
- (NSUInteger) txMissedPacketRequestCount;


/**
 @return the total number of BTLE packets the phone has requested to be re-sent,
 or 0
 */
- (NSUInteger) rxMissedPacketRequestCount;


/**
 @return the total number of received BTLE packets that have a bad checksum
 */
- (NSUInteger) rxBadChecksumCount;

/**
 @return The current module time when the module communication session was
 established.
 */
- (nullable NSDate*) brokerTime;

/**
 @return host time at last operation completion
 */
- (nullable NSDate*) hostTime;

/**
 @return Phone time when the last communication session was started.
 */
- (nullable NSDate*) keyTime;

/**
 @return Number of seconds of time adjustment sent to the broker during the
 last open operation.
 */
- (NSTimeInterval) brokerTimeAdjustment;


/**
 @return the BLE MTU Size negotiated during the most recent BLE operation
 */
- (NSInteger) mtuFrameSize;


/**
 @return the connection mode used during the most recent BLE operation
 */
- (NSUInteger) connectionMode;


/**
 @return the time the last operation was started
 */
- (nullable NSDate*) lastActionStartTime;


/**
 @return the time the last operation ended
 */
- (nullable NSDate*) lastActionEndTime;


/**
 @return the last BLE command sent to the module
 */
- (long) lastCommand;


/**
 @return the firmware version major number read from the last BLE operation
 */
- (UInt8) firmwareVersion;


/**
 @return the Family Code read from the last BLE operation
 */
- (UInt8) familyCode;


/**
 @return the Product Code read from the last BLE operation
 */
- (UInt8) productCode;

/**
 @return the raw Battery status read from the last BLE operation
 */
- (nullable NSData*) rawBatteryStatus;

/**
 Returns the battery status from the device that was returned from the last operation.
 */
- (nullable NSNumber*) lastActionBatteryPercent;

/**
 The tethering id
 */
@property (nonatomic, nullable, copy, readonly) NSString* tetheringId;

@end

/**
 The LockboxExtensions category defines a handful of methods that can be
 used to obtain additional information the `TRDevice` object.
 
 @note - This only applies to Lockboxes
 */
@interface TRDevice (LockboxExtensions)

/**
 @return BOOL indicating if the Lockbox shaft is unlocked.
 */
- (BOOL) isLockboxShaftUnlocked;

/**
 @return BOOL indicating if the Lockbox key container is removed.
 */
- (BOOL) isLockboxKeyContainerRemoved;

/**
 @return BOOL indicating if the Lockbox shackle is removed.
 */
- (BOOL) isLockboxShackleRemoved;

@end
