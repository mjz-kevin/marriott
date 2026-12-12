//
//  DKTracking.h
//  TRFramework
//
//  Created by Neil Ballard on 6/15/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKDownloadType.h>

NS_ASSUME_NONNULL_BEGIN
/**
 `DKTracking` represents a single interaction with a DirectKey™ module.  It
 contains information about which operation was performed, any error codes that
 resulted from it, as well as a number of additional metrics and properties
 related to the operation.
 */
@interface DKTracking : NSObject

/**
 The serial number of the credential user who performed the operation.
 */
@property (nonatomic, strong, readonly) NSNumber* keySerial;

/**
 The operation code of the operation
 */
@property (nonatomic, strong, readonly) NSNumber* operationCode;

/**
 The DirectKey™ module serial number
 */
@property (nonatomic, strong, readonly) NSNumber* deviceSerial;

/**
 The phone timestamp when the operation was completed
 */
@property (nonatomic, strong, readonly) NSDate* keyTimestamp;

/**
 The system code of the DirectKey™ module.
 */
@property (nullable, nonatomic, strong, readonly) NSNumber* deviceSystemCode;


/**
 Latitude when the operation was completed
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *latitude;

/**
 Longitude when the operation was completed
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *longitude;

/**
 The Location Accuracy when the operation was completed
 */
@property (nullable, nonatomic, strong, readonly) NSNumber *locationAccuracy;

/**
 The Location timestamp when the operation was completed
 */
@property (nullable, nonatomic, strong, readonly) NSDate* locationTimestamp;

/**
 Remote programming reference id (if applicable)
 */
@property (nonatomic, strong, readonly) NSNumber* remoteProgrammingId;

/**
 Remote programming guid (if applicable)
 */
@property (nullable, strong, readonly) NSString* remoteProgrammingGuid;



/**
 Additional information about the credential user who performed the operation.
 */
@property (nonatomic, strong, readonly) NSString* keyInfo;

/**
 Timestamp in the DirectKey™ module when the operation happened.
 */
@property (nonatomic, strong, readonly) NSDate* activityDate;

/**
 The type of tracking record.
 */
@property (assign, readonly) DKDownloadType downloadType;

/**
 Raw battery status as NSData or Data from the operation
 */
@property (nullable, nonatomic, strong, readonly) NSData *deviceBatteryStatus;

/**
 The record checksum
 */
@property (nullable, nonatomic, strong, readonly) NSNumber* checksum;


/**
 The reference time when the operation was successful.  Only applicable to a
 Primary Open. This time comes from the actual host lock, so may not be in UTC
 */
@property (nullable, nonatomic, strong, readonly) NSDate* brokerReferenceTime;

/**
 The credential user's system code
 */
@property (nullable, nonatomic, strong, readonly) NSNumber* keySystemCode;

/**
 The correlation id for the tracking event.
 */
@property (nonnull, nonatomic, strong, readonly) NSString* correlationId;

/**
 The log tag for the tracking event.
 */
@property (nonnull, nonatomic, strong, readonly) NSString* logTag;

/**
 The framework error code (if any)
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber* frameworkErrorCode;

/**
 The keybox error code (if any)
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber* keyboxErrorCode;

/**
 The permission id used for the action. (if available)
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber* permissionId;


@end

NS_ASSUME_NONNULL_END
