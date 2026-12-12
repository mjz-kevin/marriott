//
//  DKModuleTimeWindow.h
//  TRFramework
//
//  Created by Rhonda DeVore on 1/17/24.
//  Copyright © 2024 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>


NS_ASSUME_NONNULL_BEGIN
/**
 DKModuleTimeWindow represents a start and end time that define an access 
 window during which a DirectKey module will allow operations.

 Timed Access is a module level configuration to restrict access to a module
 */
@interface DKModuleTimeWindow : NSObject

/**
 Access start time, in minutes
 */
@property (assign, readwrite) int startTime;

/**
 Access end time, in minutes
 */
@property (assign, readwrite) int endTime;


/**
 Creates a default `DKModuleTimeWindow` object

 @return an instance of DKModuleTimeWindow
 */
- (instancetype) init;

/**
 Creates a `DKModuleTimeWindow` object with a start and end time
 
 @param startTime start time, in minutes from midnight
 @param endTime end time, in minutes from midnight
 @return an instance of DKModuleTimeWindow
 */
- (instancetype) init:(int)startTime
              endTime:(int)endTime;


/**
 Creates a developer friendly NSDictionary representation of this object
 
 @return an NSDictionary
 */
- (NSDictionary*) toDictionary;
@end

NS_ASSUME_NONNULL_END

