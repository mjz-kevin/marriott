//
//  TRBeacon.h
//  TRFramework
//
//  Created by Ryan DeVore on 4/7/20.
//  Copyright © 2020 UTC Fire & Security. All rights reserved.
//

#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN
/**
 `TRBeacon` holds data captured from a single BLE advertisement from a DirectKey™ module.
 */
@interface TRBeacon : NSObject

/**
 The module Serial Number
 */
@property (nonatomic, assign, readonly) UInt32 serialNumber;

/**
 The module System Code
 */
@property (nonatomic, assign, readonly) UInt32 systemCode;

/**
 Received Signal Strength indicator (RSSI) of the module
 */
@property (nonatomic, assign, readonly) SInt8 rssi;

/**
 Timestamp of the BLE advertisement
 */
@property (nonatomic, strong, readonly) NSDate* timestamp;

/**
 Advertisement Manufacturing data.
 */
@property (nonatomic, strong, readonly) NSData* beaconData;

/**
 `UIApplicationState` of the app when the BLE advertisment was received
 */
@property (nonatomic, assign, readonly) UIApplicationState applicationState;

/**
 Flag indicating whether the phone was locked or not when the BLE advertisement was received
 */
@property (nonatomic, assign, readonly) BOOL isPhoneLocked;

/**
 Flag indicating if the record was a full or partial beacon.
 */
@property (nonatomic, assign, readonly) BOOL isFullBeacon;

/**
 Unique ID for a discovery operation
 */
@property (nonatomic, copy, readonly) NSString* scanId;

/**
 Framework version when the BLE advertisement was captured
 */
@property (nonatomic, copy, readonly) NSString* frameworkVersion;

/**
 Operating System version when the BLE advertisement was captured
 */
@property (nonatomic, copy, readonly) NSString* osVersion;

/**
 Phone platform when the BLE advertisement was captured
 */
@property (nonatomic, copy, readonly) NSString* platform;

/**
 Raw capability bits contained in the BLE advertisement
 */
@property (nonatomic, copy, readonly) NSString* capabilityBits;


@end

NS_ASSUME_NONNULL_END
