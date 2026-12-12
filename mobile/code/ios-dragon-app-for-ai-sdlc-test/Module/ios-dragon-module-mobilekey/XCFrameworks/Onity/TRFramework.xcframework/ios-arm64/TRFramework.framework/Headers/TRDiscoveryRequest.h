//
//  TRDiscoveryRequest.h
//  TRFramework
//
//  Created by Ryan DeVore on 9/4/14.
//  Copyright (c) 2014 UTC Climate Controls & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 Enum determines how beacons are logged during scanning
 
  _Author Ryan DeVore_<br>
  _Since 3.1.0_
 */
typedef NS_ENUM(NSUInteger, TRBeaconLoggingMode)
{
    /**
     No beacon logging is done
     */
    TRBeaconLoggingModeOff,
    
    /**
     Only the first beacon for a discovery is logged
     */
    TRBeaconLoggingModeFirst,
    
    /**
     All beacons are logged.
     
     @warning This will potentially generate a LOT of data which will affect
     sync times and framework performance. Should only be used for targeted
     debugging efforts.
     */
    TRBeaconLoggingModeAll,
};

/**
 Returns a human readable string for a given `TRBeaconLoggingMode` enum

 @param mode a beacon logging mode
 @return Non-null String representation of a `TRBeaconLoggingMode`
 
 _Author Ryan DeVore_<br>
 _Since 3.1.0_
*/
NSString* _Nonnull TRBeaconLoggingModeToString(TRBeaconLoggingMode mode);

/**
 Default RSSI Filter Level. Default value is -120.
 */
extern NSInteger const kTRDiscoveryRequestDefaultRssiFilterLevel;

/**
 Default RSSI Out of Range Filter Level. Default value is -130.
 */
extern NSInteger const kTRDiscoveryRequestDefaultRssiOutOfRangeFilterLevel;

/**
 Default RSSI Average Param. Default value is .75.
 */
extern float const kTRDiscoveryRequestDefaultRssiAverageParam;

/**
 Default Out of range timeout. Default value is 10.0.  Value is in seconds.
 */
extern NSTimeInterval const kTRDiscoveryRequestDefaultOutOfRangeTimeout;

/**
 Default discovery update frequencey. Default value is 1.0.  Value is in seconds.
 */
extern NSTimeInterval const kTRDiscoveryRequestDefaultUpdateFrequency;

/**
 Default for allowing duplicate beacons. Default value is NO.
 */
extern BOOL const kTRDiscoveryRequestDefaultAllowDupBeacons;

/**
 Default Intent to open RSSI threshold.  Default value is -60 dBM
 */
extern float const kTRDiscoveryRequestDefaultIntentToOpenRssi;

/**
 Default Intent to open time is 1.0 seconds.
 */
extern NSTimeInterval const kTRDiscoveryRequestDefaultIntentToOpenTime;

/**
 Default value for `beaconLoggingMode`
 */
extern TRBeaconLoggingMode const kTRDiscoveryRequestDefaultBeaconLoggingMode;

/**
 Default value for `includeUnclaimedModules`
 */
extern BOOL const kTRDiscoveryRequestDefaultIncludeUnclaimedModules;

@class TRDevice;
@class TRDiscoveryRequest;

/**
 Block used to inform callers when a scan has started for `TRDiscoveryRequest`
 */
typedef void (^TRDiscoveryRequestScanStartedBlock)(TRDiscoveryRequest* _Nonnull request);

/**
 Block used to inform callers when a scan has ended for `TRDiscoveryRequest`
 */
typedef void (^TRDiscoveryRequestScanEndedBlock)(TRDiscoveryRequest* _Nonnull request);

/**
 Block used to inform callers when the nearby devices list has changed in
 `TRDiscoveryRequest`
 */
typedef void (^TRDiscoveryRequestNearbyDevicesChangedBlock)(TRDiscoveryRequest* _Nonnull request, NSArray<TRDevice*>* _Nonnull listOfDevices);

/**
 Block used to inform callers of an error in `TRDiscoveryRequest`
 */
typedef void (^TRDiscoveryRequestErrorEncounteredBlock)(TRDiscoveryRequest* _Nonnull request, BOOL discoveryHalted, NSError* _Nonnull error);

/**
 Block used to inform callers when a `TRDevice` enters an intent region
 */
typedef void (^TRDiscoveryRequestDeviceEnteredIntentRegionBlock)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);

/**
 Block used to inform callers when a `TRDevice` exits an intent region
 */
typedef void (^TRDiscoveryRequestDeviceExitedIntentRegionBlock)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);


/**
 Use this block to trigger a pre-connect to devices while a scan is ongoing.
 
 By triggering a connect while scanning, the actual requestOpen operation will
 be percieved to be much faster by end users becuase the device connection has
 already been made.
 */
typedef BOOL (^TRDiscoveryRequestShouldConnectBlock)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);

//

/**
 Use this block to trigger a pre-connect and authenticate while a scan is
 ongoing.
 
 By connecting and authenticating with a device, the open operation will be
 perceived to be much faster by end users.
 
 This operation differs from a simple pre-connect becuase a permission is
 selected and passed to the broker.  In the case where multiple permissions are
 present for a single physical device, the calling application must decide which
 permission to use.  If a pre-authenticate is done with one permission and then
 an open requested with a different permission, the device will have to be
 disconnected from and re-connected to, and then re-authenticated with.
 
 @note If the authenticate filter is set, the connect filter is ignored.
 */
typedef BOOL (^TRDiscoveryRequestShouldAuthenticateBlock)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);

/**
 A discovery request is used to scan for nearby DirectKey™ modules using BTLE.
 
 _Author Ryan DeVore_<br>
 _Since 1.0_
 */
@interface TRDiscoveryRequest : NSObject

/**
 Creates a Discovery Request.

 @return a `TRDiscoveryRequest` object
 */
+ (nonnull instancetype) discoveryRequest;

/**
 Block to be notified when discovery begins.
 */
@property (nonatomic, copy, nullable) TRDiscoveryRequestScanStartedBlock discoveryStartedCallback;

/**
 Block to be notified when the nearby device list changes.
 */
@property (nonatomic, copy, nullable) TRDiscoveryRequestNearbyDevicesChangedBlock nearbyDevicesChangedCallback;

/**
 Block to be notified when the discovery ends.
 */
@property (nonatomic, copy, nullable) TRDiscoveryRequestScanEndedBlock discoveryEndedCallback;


/**
 Block to be notified when there is an error during discovery.
 
 @note Not all errors are fatal so make sure to check the `discoveryHalted` flag.
 */
@property (nonatomic, copy, nullable) TRDiscoveryRequestErrorEncounteredBlock errorEncounteredCallback;

/**
 Block to be notified when a device has crossed the 'Intent to Open' region.
 */
@property (nonatomic, copy, nullable) TRDiscoveryRequestDeviceEnteredIntentRegionBlock deviceEnteredIntentRegion;

/**
 Block to be notified when a device has crossed out of the 'Intent to Open' region.
 */
@property (nonatomic, copy, nullable) TRDiscoveryRequestDeviceExitedIntentRegionBlock deviceExitedIntentRegion;

/**
 Block to let the framework know if it should connect to a device
 */
@property (nonatomic, copy, nullable) TRDiscoveryRequestShouldConnectBlock deviceShouldConnect DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``-[TRFramework requestConnection:]``");


/**
 Block to let the framework know if it should authenticate a device.
 */
@property (nonatomic, copy, nullable) TRDiscoveryRequestShouldAuthenticateBlock deviceShouldAuthenticate DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. ``-[TRFramework requestAuthenticate:authentication:]``");

//Read only inspection properties about this discovery request
/**
 Flag indicating if the discovery is currently active.
 */
@property (nonatomic, readonly) BOOL			discoveryActive;

/**
 Timestamp of when discovery began.
 */
@property (nonatomic, strong, readonly, nullable) NSDate*	discoveryBeginTime;

/**
 Value indicating how long discovery has been going.
 */
@property (nonatomic, readonly) NSTimeInterval	discoveryDuration;

 
// Configuration properties
/**
 Filter threshold on which devices are added to the nearby devices list.
 
 @note default is `kTRDiscoveryRequestDefaultRssiFilterLevel`
 */
@property (nonatomic, strong, nullable) NSNumber*         rssiFilterLevel;


/**
 Filter threshold on which devices are dropped off the nearby devices list.
 
 @note default is `kTRDiscoveryRequestDefaultRssiOutOfRangeFilterLevel`
 */
@property (nonatomic, strong, nullable) NSNumber*         rssiOutOfRangeFilterLevel;


/**
 RSSI averaging parameter used to calcualte the average RSSI during scanning.
 
 The formula is as follows: <br>
 > (Current Average * (rssiAverageParam)) + (New RSSI Reading * (1.0 - rssiAverageParam)) == New Average RSSI
 
 @note default is `kTRDiscoveryRequestDefaultRssiAverageParam`. If set to nil,
 0.5 is used.
 */
@property (nonatomic, strong, nullable) NSNumber*         rssiAverageParam;


/**
 Out of coverage timeout specifies the number of seconds of time without a beacon before a device
 is considered out of range.
 
 @note default is `kTRDiscoveryRequestDefaultOutOfRangeTimeout`. If set to nil,
 the default is used.
 */
@property (nonatomic, strong, nullable) NSNumber*         outOfRangeTimeout;


/**
 Update frequency determines how often the discovery process will check the internal list of
 devices to determine if they are out of coverage.  The `nearbyDevicesChangedCallback` is called
 by this timer if the internal device list has changed since the last callback.
 
 @note default is `kTRDiscoveryRequestDefaultUpdateFrequency`. If set to nil,
 the default is used.
 */
@property (nonatomic, strong, nullable) NSNumber*         discoveryUpdateFrequency;


/**
 Pass through value that if set to YES will set the `CBCentralManagerScanOptionAllowDuplicatesKey`
 option for BTLE scanning calls to `scanForPeripheralsWithServices`
 
 @note default is `kTRDiscoveryRequestDefaultAllowDupBeacons`
 */
@property (nonatomic, strong, nullable) NSNumber*         allowDuplicateBeacons;

/**
 Intent To Open RSSI.
 
 Intent to open is triggered when a device maintains a minimum RSSI value over
 a specified time window.
 
 @note Minimum rssi value used in the intent to open calculation.
 Default is `kTRDiscoveryRequestDefaultIntentToOpenRssi`
 */
@property (nonatomic, strong, nullable) NSNumber*         intentToOpenRssi;


/**
 Number of seconds the device must maintain the minimum RSSI in order to trigger the
 intent to open
 
 @note default is `kTRDiscoveryRequestDefaultIntentToOpenTime`
 */
@property (nonatomic, strong, nullable) NSNumber*         intentToOpenTime;


/**
 Flag indicating whether or not beacons are filtered by presence of a matching
 permission in the local database.  If set to NO, all nearby devices will be
 returned while scanning.  `TRDevice` object's that do not have a matching permission
 will not have meta data like device name or access category.
 
 @note default is YES
 */
@property (nonatomic, strong, nullable) NSNumber*         filterByPermission;

/**
 Used in conjuction with the deviceShouldAuthenticate block.  Authentication
 attempts will use this cached pin code.
 */
@property (nonatomic, copy, nullable) NSString* pinCodeForAuthentication DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``-[TRFramework requestAuthenticate:authentication:]``");

/**
 Gets or sets the beacon logging mode.

 _Author Ryan DeVore_<br>
 _Since 3.1.0_

 @note Setting this to true is only a request to log beacons.  `TRFramework`
 will only log beacons if the current server supports it. Default value is
 `kTRDiscoveryRequestDefaultBeaconLoggingMode`
*/
@property (assign) TRBeaconLoggingMode beaconLoggingMode;

/**
 Gets or sets a BOOL indicating whether owner permissions should be returned
 while scanning.
 
 _Author Ryan DeVore_<br>
 _Since 3.2.0_
 
 @note When set to nil, the framework default behavior is used.  For DKT serial
 numbers, this is set to YES, for normal serial numbers, it is set to NO.
 */
@property (nonatomic, strong, nullable) NSNumber* includeOwnerPermissions;


/**
 
 Gets or sets a BOOL indicating whether unclaimed DirectKey modules will be returned in a discovery
 
 @author Rhonda DeVore
 @since 4.4.0
 
 */
@property (nonatomic, strong, nullable) NSNumber* includeUnclaimedModules;

@end


/**
 Category allowing calling apps to dynamically set the default values used when
 new `TRDiscoveryRequest` objects are created.
 */
@interface TRDiscoveryRequest (TRDiscoveryRequestDefaults)

/**
 @return the Framework default RSSI Filtering level
 */
+ (nonnull NSNumber*) defaultRssiFilterLevel;

/**
 Sets the Framework default RSSI Filtering level. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value an integer.
 */
+ (void) setDefaultRssiFilterLevel:(nullable NSNumber*)value;

/**
 @return the Framework default Out Of Range RSSI Filter level
 */
+ (nonnull NSNumber*) defaultRssiOutOfRangeFilterLevel;

/**
 Sets the Framework default Out of Range RSSI Filtering level. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value an integer.
 */
+ (void) setDefaultRssiOutOfRangeFilterLevel:(nullable NSNumber*)value;

/**
 @return the Framework default RSSI Average Parameter
 */
+ (nonnull NSNumber*) defaultRssiAverageParam;

/**
 Sets the Framework default RSSI Average Parameter. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value a float.
 */
+ (void) setDefaultRssiAverageParam:(nullable NSNumber*)value;

/**
 @return the Framework default Out of Range timeout
 */
+ (nonnull NSNumber*) defaultOutOfRangeTimeout;

/**
 Sets the Framework default Out of Range timeout. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value a float.
 */
+ (void) setDefaultOutOfRangeTimeout:(nullable NSNumber*)value;

/**
 @return the Framework default discovery update frequency
 */
+ (nonnull NSNumber*) defaultUpdateFrequency;

/**
 Sets the Framework default Discovery Update Frequency. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value a float.
 */
+ (void) setDefaultUpdateFrequency:(nullable NSNumber*)value;

/**
 @return the Framework default for allowing duplicate beacons.
 */
+ (nonnull NSNumber*) defaultAllowDupBeacons;

/**
 Sets the Framework default for allowing duplicate beacons. This value is
 stored in the framework local database and filled when a `TRDiscoveryRequest`
 is created.
 
 @param value a BOOL
 */
+ (void) setDefaultAllowDupBeacons:(nullable NSNumber*)value;

/**
 @return the Framework default Intent To Open RSSI threshold
 */
+ (nonnull NSNumber*) defaultIntentToOpenRssi;

/**
 Sets the Framework default Intent To Open RSSI threshold. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value a float.
 */
+ (void) setDefaultIntentToOpenRssi:(nullable NSNumber*)value;

/**
 @return the Framework default Intent To Open time threshold
 */
+ (nonnull NSNumber*) defaultIntentToOpenTime;

/**
 Sets the Framework default Intent To Open Time threshold. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value a float.
 */
+ (void) setDefaultIntentToOpenTime:(nullable NSNumber*)value;

/**
 @return the Framework default Filter By Permission flag
 */
+ (nonnull NSNumber*) defaultFilterByPermission;

/**
 Sets the Framework default Filter By Permission flag. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value an boolean.
 */
+ (void) setDefaultFilterByPermission:(nullable NSNumber*)value;

/**
 @return the Framework default Beacon Logging Mode
 */
+ (TRBeaconLoggingMode) defaultBeaconLoggingMode;

/**
 Sets the Framework default Beacon Logging Mode. This value is stored in the framework
 local database and filled when a `TRDiscoveryRequest` is created.
 
 @param value a `TRBeaconLoggingMode` value.
 */
+ (void) setDefaultBeaconLoggingMode:(TRBeaconLoggingMode)value;

/**

Gets the framework default value for for `includeOwnerPermissions` value.
 
`TRDiscoveryRequest` is initalized with these framework stored defaults.

 _Author Ryan DeVore_<br>
 _Since 3.2.0_

@note Default value is nil
 
*/
+ (nullable NSNumber*) defaultIncludeOwnerPermissions;

/**

Sets the framework default value for for `includeOwnerPermissions` value.

 _Author Ryan DeVore_<br>
 _Since 3.2.0_

*/
+ (void) setDefaultIncludeOwnerPermissions:(nullable NSNumber*)value;


/**

Gets the framework default value for for `includeUnclaimedModules` value.
 
TRDiscoveryRequest is initalized with these framework stored defaults.

@author Rhonda DeVore
@since 4.4.0
 
*/
+ (nullable NSNumber*) defaultIncludeUnclaimedModules;

/**

Sets the framework default value for for includeUnclaimedModeules value.

@author Rhonda DeVore
@since 4.4.0

*/
+ (void) setDefaultIncludeUnclaimedModules:(nullable NSNumber*)value;

@end
