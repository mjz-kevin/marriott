//
//  TRLogEntry.h
//  TRFramework
//
//  Created by Ryan DeVore on 4/16/15.
//  Copyright (c) 2015 UTC Climate Controls & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 Class to hold simple diagnostic information about server and device operations done with TRFramework
 */
@interface TRLogEntry : NSObject

/**
 Timestamp of when the log event occurred
 */
@property (nonatomic, strong, nonnull, readonly) NSDate* timestamp;

/**
 Severity
 */
@property (nonatomic, strong, nonnull, readonly) NSNumber* severity;

/**
 App string
 */
@property (nonatomic, copy, nonnull, readonly) NSString* app;

/**
 Logging category
 */
@property (nonatomic, copy, nonnull, readonly) NSString* category;

/**
 The action performed
 */
@property (nonatomic, copy, nonnull, readonly) NSString* action;

/**
 The log message itself
 */
@property (nonatomic, copy, nonnull, readonly) NSString* logMessage;

/**
 Credential user serial number
 */
@property (nonatomic, strong, nonnull, readonly) NSNumber* keySerialNumber;

/**
 DirectKey™ module serial number
 */
@property (nonatomic, strong, nullable, readonly) NSNumber* deviceSerialNumber;

/**
 Additional logging context
 */
@property (nonatomic, copy, nullable, readonly) NSString* otherContext;

/**
 Machine name (ie - device hardware id)
 */
@property (nonatomic, copy, nonnull, readonly) NSString* machineName;

/**
 Duration (in milliseconds) of the event.
 */
@property (nonatomic, strong, nullable, readonly) NSNumber* actionDuration;

/**
 Formatted log line
 */
@property (nonatomic, copy, nonnull, readonly) NSString* formattedLogLine;

@end
