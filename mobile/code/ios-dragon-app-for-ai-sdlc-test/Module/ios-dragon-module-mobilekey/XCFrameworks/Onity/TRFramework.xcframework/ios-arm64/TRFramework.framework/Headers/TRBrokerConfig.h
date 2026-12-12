//
//  TRBrokerConfig.h
//  TRFramework
//
//  Created by Ryan DeVore on 11/16/17.
//  Copyright © 2017 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

@class TRComponentVersion;
@class DKTimedAccess;
@class TRDevice;
@class DKModuleAccessHours;

/**
 `TRBrokerConfig` represents the configuration settings of the  DirectKey™
 module.
 */
@interface TRBrokerConfig : NSObject

#pragma mark - Module Information
/**
 The module Serial Number
 */
@property (assign, readonly) UInt32 serialNumber;

/**
 The module System Code
 */
@property (assign, readonly) UInt32 systemCode;

/**
 The family code of the module
 */
@property (assign, readonly) UInt8 familyCode;

/**
 The whole configuration bits
 */
@property (assign, readonly) UInt8 configBits;

/**
 The product code of the module.
 */
@property (assign, readonly) UInt8 productCode;

/**
 The battery level of the module.
 */
@property (assign, readonly) UInt8 batteryLevel;

/**
 The battery voltage as a float.
 */
@property (assign, readonly) float batteryVoltage;

/**
 The firmware version of the module
 */
@property (assign, readonly) UInt8 firmwareVersion;

/**
 Unique Product Identifier
 */
@property (assign, readonly) UInt32 upi;

/**
 Raw response of the module from the connect command
 */
@property (nonatomic, strong, nonnull, readonly) NSData* connectResponse;

/**
 Bluetooth mac address
 */
@property (nonatomic, strong, nonnull, readonly) NSData* bluetoothMacAddress;





#pragma mark - Advertisement Configuration

/**
 Flag indicating if Lock calibibration is supported.
 */
@property (assign, readonly) BOOL isLockCalibrationSupported;

/**
 Power level that the module transmits
 */
@property (assign, readwrite) UInt8 txPower;

/**
 Raw advertising rate of the DirectKey™ module. Represents rate in 1/32 of a
 second intervals.
 */
@property (assign, readwrite) UInt8 advertisingRate;


/**
 Advertising rate per second of the DirectKey™ module. Calculated from the
 `advertisingRate`.
 */
@property (assign, readonly) int advertisingRatePerSecond DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``TRBrokerConfig.advertisingInterval``");

/**
 Advertising interval of the DirectKey™ module. Calculated from the
 `advertisingRate`.
 */
@property (assign, readonly) int advertisingInterval;

/**
 Flag indicaing if RMS is supported on the DirectKey™ module
 */
@property (assign, readonly) BOOL rmsIsSupported;

/**
 Flag indicaing if RMS event is enabled on the DirectKey™ module
 */
@property (assign, readwrite) BOOL rmsEventEnabled;

/**
 Flag indicaing if RMS encryption is enabled on the DirectKey™ module
 */
@property (assign, readwrite) BOOL rmsEncryptionEnabled;

#pragma mark - iBeacon Configuration

/**
 Flag indicaing if iBeacon is supported on the DirectKey™ module
 */
@property (assign, readonly) BOOL iBeaconIsSupported;

/**
 Flag indicaing if iBeacon is enabled on the DirectKey™ module
 */
@property (assign, readwrite) BOOL iBeaconEnabled;

/**
 iBeacon UUID
 */
@property (nullable, nonatomic, strong, readwrite) NSData* iBeaconProximityUuid;


/**
 iBeacon power
 */
@property (assign, readwrite) SInt8 iBeaconTxPowerRef;

/**
 iBeacon Major
 */
@property (assign, readwrite) UInt16 iBeaconMajor;

/**
 iBeacon Minor
 */
@property (assign, readwrite) UInt16 iBeaconMinor;

/**
 iBeacon Mac Address
 */
@property (nullable, nonatomic, strong, readonly) NSData* iBeaconMacAddress;

#pragma mark - Module Time/Location Configuration

/**
 The timestamp that will be programmed into the DirectKey™ module.  Nil by default.  If
 nil then the RTC time will be set to the current phone time
 */
@property (nullable, nonatomic, strong, readwrite) NSDate* rtcTimestamp;

/**
 RMS Event Data
 */
@property (nonatomic, strong, nullable, readonly) NSData* rmsEventData;

/**
 Firmware/Hardware Versions on the DirectKey™ module
 */
@property (nonatomic, strong, nullable, readonly) NSArray<TRComponentVersion*>* versions;


/**
 The timestamp of the DirectKey™ module when the `TRBrokerConfig` was read.
 */
@property (nonatomic, strong, nullable, readonly) NSDate* brokerTime;

/**
 The timestamp of the phone when the `TRBrokerConfig` was read.
 */
@property (nonatomic, strong, nullable, readonly) NSDate* phoneTime;


/**
 Test stamp date
 */
@property (nonatomic, strong, nullable, readonly) NSDate* testStampDate;

// Meta Data
/**
 The Location Latitude derived from `TRDevice.latitude`
 */
@property (nonatomic, strong, nullable, readonly) NSNumber* gpsLatitude;

/**
 The Location Latitude derived from `TRDevice.longitude`
 */
@property (nonatomic, strong, nullable, readonly) NSNumber* gpsLongitude;

/**
 @return The DirectKey™ module firmware/hardware version summary derived from
 the `versions` property.
 */
- (nonnull NSString*) firmwareHardwareVersionSummary;

/**
 Formatted Family & Product code
 */
@property (nonatomic, copy, nonnull, readonly) NSString* product;

#pragma mark - Access Configuration
/**
 Flag indicating if timedAccess is supported on the DirectKey™ module.
  
 _Since 4.0_
 */
@property (assign, readonly) BOOL timedAccessSupported;

/**
 Flag indicating if timed access enabled on the DirectKey™ module. The default value is false.
 
 _Since 4.0_
 */
@property (assign, readwrite) BOOL timedAccessEnabled;

/**
 Number of timeslots supported on the DirectKey™ module
 
 _Since 4.0_
 */
@property (assign, readonly) NSUInteger numberOfTimeslotsSupported;

/**
 List of `DKTimedAccess` values on the DirectKey™ module.
 
 _Since 4.0_
 */
@property (nonatomic, nonnull, readonly) NSArray<DKTimedAccess*>* timedAccessList;

/**
 Sets the timed access on the DirectKey™ module.
 @param timedAccess a `DKTimedAccess` object.
 @param index the index of the timed access object
 
 _Since 4.0_
 */
- (void) setTimedAccess:(nonnull DKTimedAccess*)timedAccess atIndex:(NSInteger)index;

/**
 The access hours of the DirectKey™ module.
 */
@property (nonatomic, strong, nullable, readonly) DKModuleAccessHours* accessHours;


/**
 Flag indicating if module code is supported on the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readonly) BOOL moduleCodeSupported;

/**
 Module code of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (nonatomic, strong, nullable, readwrite) NSString* moduleCode;

/**
 Flag indicating if access code is supported on the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readonly) BOOL accessCodeSupported;


/**
 Flag indicating if Access code is required to open the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readwrite) BOOL accessCodeRequired;

/**
 The Access code of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (nonatomic, strong, nullable, readwrite) NSString* accessCode;

#pragma mark - Advanced Beaconing
/**
 Flag indicating if advanced beaconing is supported on the DirectKey™ module.
 
 Advanced beaconing properties include:
 + `burstModeDuration`
 + `burstModeRate`
 + `burstModeTxPower`
 + `normalModeRate`
 + `normalModeTxPower`
 + `lowPowerModeRate`
 + `lowPowerModeTxPower`

 _Since 4.0_
 */
@property (assign, readonly) BOOL advancedBeaconingSupported;

/**
 Burst mode duration of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readwrite) UInt16 burstModeDuration;

/**
 Burst mode advertisement rate of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readwrite) UInt16 burstModeRate;

/**
 Burst mode advertising interval in milliseconds of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readonly) float burstModeInterval;

/**
 Burst mode power of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readwrite) UInt8 burstModeTxPower;

/**
 Normal mode advertisement rate of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readwrite) UInt16 normalModeRate;

/**
 Normal mode advertising interval in milliseconds of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readonly) float normalModeInterval;

/**
 Normal mode power of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readwrite) UInt8 normalModeTxPower;

/**
 Low Power mode advertisement rate of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readwrite) UInt16 lowPowerModeRate;

/**
 Low Power mode advertising interval in milliseconds of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readonly) float lowPowerModeInterval;

/**
 Low Power mode power of the DirectKey™ module.
 
 _Since 4.0_
 */
@property (assign, readwrite) UInt8 lowPowerModeTxPower;

/**
 The raw operation flags
 */
@property (assign, readonly) UInt16 operationalFlags;

/**
 Flag indicating if this module supports the 'Require Key Device Permission for Primary Open' flag
 
 _Since 4.5.0_
 */
@property (assign, readonly) BOOL accessibleByKdpOnlySupported;

/**
 'Require Key Device Permission for Primary Open' flag on the Direct Key module.
 
 _Since 4.5.0_
 */
@property (assign, readwrite) BOOL isKeyDevicePermissionRequiredForPrimaryOpen;


/**
 Creates an instance of `TRBrokerConfig` with default values.
 
 @param device device a `TRDevice` obtained during BLE discovery
 
 _Since 4.0_
 */
- (nullable instancetype) init:(nonnull TRDevice*)device;


/**
 Creates a developer friendly JSON representation of this object
 
 @return an NSString
 */
- (nonnull NSString*) toJsonSummary;

@end
