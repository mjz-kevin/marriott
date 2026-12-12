//
//  DKModuleActivity.h
//  TRFramework
//
//  Created by Neil Ballard on 6/9/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

@class TRTracking;

NS_ASSUME_NONNULL_BEGIN

/**
 `DKAuditLogRecord` represents "Audit Log" record from a  DirectKey™ module
 */
@interface DKAuditLogRecord : NSObject

/**
 The serial number of the  DirectKey™ module
 */
@property (nonatomic, strong, readonly) NSNumber* deviceSerial;

/**
 The serial of the key that performed the activtiy
 */
@property (nonatomic, strong, readonly) NSNumber* keySerial;

/**
 The timestamp of when the operation occurred
 */
@property (nonatomic, strong, readonly) NSDate* deviceTimestamp;

/**
 String holding application specific information
 */
@property (nonatomic, copy, readonly) NSString* keyInfo;

/**
 The phone time when the audit log was read
 */
@property (nonatomic, strong, readonly) NSDate* keyReadTime;

/**
 Operation code returned by the device
 */
@property (nonatomic, strong, readonly) NSNumber* operationCode;

/**
 Checksum
 */
@property (nullable, nonatomic, strong, readonly) NSNumber* checksum;

/**
 Module reference time returned by the device
 */
@property (nullable, nonatomic, strong, readonly) NSDate* brokerReferenceTime;

/**
 Key system code returned by the device
 */
@property (nullable, nonatomic, strong, readonly) NSNumber* keySystemCode;

@end

NS_ASSUME_NONNULL_END
