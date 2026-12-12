//
//  TRDeviceName.h
//  TRFramework
//
//  Created by Ryan DeVore on 10/8/18.
//  Copyright © 2018 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

@class TROwner;

/**
 A Device Name is an assignment of a physical DirectKey™ module to a specific
 real world location.
 
 For example, each door in a hotel will have a corresponding Device Name, and
 the process ofvperforming an install operation on a module with a device name
 will create the association in the system for that module being on that
 specific door.
 */
@interface TRDeviceName : NSObject

/**
 The Access Category ID
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *accessCategoryId;

/**
 The Owner ID
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber *ownerId;

/**
 The BLE advertisement rate in milliseconds
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *beaconPeriodMs;

/**
 The BLE transmit power
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *beaconTxPower;

/**
 Informational string describing the device name
 */
@property (nullable, nonatomic, copy, readonly) NSString *desc;

/**
 The user friendly name of this device name
 */
@property (nonnull, nonatomic, copy, readonly) NSString *deviceName;

/**
 The record ID of this object.
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber *deviceNameId;

/**
 The Latitude of this module
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *gpsLatitude;

/**
 The Longitude of this module
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *gpsLongitude;

/**
 Flag indicating whether iBeacon is enabled
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *iBeaconEnabled;

/**
 Flag indicating whether RMS Event Data is enabled
 */
@property (nullable, nonatomic, copy, readonly) NSString *eventDataEnabled;

/**
 iBeacon UUID, in hex string format
 */
@property (nullable, nonatomic, copy, readonly) NSString *iBeaconUUID;

/**
 iBeacon major number
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *iBeaconMajor;

/**
 iBeacon minor number
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *iBeaconMinor;

/**
 iBeacon Transmit power
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *iBeaconPower;

/**
 The System assigned serial number for this Device Name
 */
@property (nullable, nonatomic, strong, readonly) NSNumber* assignedDeviceSerial;

/**
 A `TROwner` object
 */
@property (nonnull, nonatomic, strong, readonly) TROwner* owner;

@end
