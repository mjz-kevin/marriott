//
//  DKTimedAccess.h
//  TRFramework
//
//  Created by Rhonda DeVore on 11/15/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN
/**
 DKTimedAccess represents a single entry in the DirectKey™ module's
 configuration.  DirectKey™ modules support varying number of Timed access
 slots.  Each slot defines a start and end time and a bitmask for which days
 of the week the rules apply to.
 
 Timed Access is a module level configuration to restrict access to a module
 */
@interface DKTimedAccess : NSObject

/**
 The slot index.  Each DirectKey™ module supports N timed access slots, and
 this is the zero based index of which slot this object represents
 */
@property (assign, readonly) int slotIndex;

/**
 Toggle for whether this slot is enabled or not.
 */
@property (assign, readwrite) BOOL isEnabled;

/**
 Start time in total minutes from midnight.
 
 @note To set start time, use the ``-[DKTimedAccess setStartHour:minutes:]``
 */
@property (assign, readwrite) int startTime;

/**
 End time in total minutes from midnight.
 
 @note To set end time, use the ``-[DKTimedAccess setEndHour:minutes:]``
 */
@property (assign, readwrite) int endTime;

/**
 Flag indicating if these timed access rules are applied on Sundays
 */
@property (assign, readwrite) BOOL sundayEnabled;

/**
 Flag indicating if these timed access rules are applied on Mondays
 */
@property (assign, readwrite) BOOL mondayEnabled;

/**
 Flag indicating if these timed access rules are applied on Tuesdays
 */
@property (assign, readwrite) BOOL tuesdayEnabled;

/**
 Flag indicating if these timed access rules are applied on Wednesdays
 */
@property (assign, readwrite) BOOL wednesdayEnabled;

/**
 Flag indicating if these timed access rules are applied on Thursdays
 */
@property (assign, readwrite) BOOL thursdayEnabled;

/**
 Flag indicating if these timed access rules are applied on Fridays
 */
@property (assign, readwrite) BOOL fridayEnabled;

/**
 Flag indicating if these timed access rules are applied on Saturdays
 */
@property (assign, readwrite) BOOL saturdayEnabled;

/**
 int representing the hour of start for the timed access
 */
@property (assign, readonly) int startHour;

/**
 int representing the minute of start for the timed access
 */
@property (assign, readonly) int startMinute;

/**
 int representing the hour of end for the timed access
 */
@property (assign, readonly) int endHour;

/**
 int representing the minute of end for the timed access
 */
@property (assign, readonly) int endMinute;

/**
 Sets the Start Time value from an Hour/Minute pair.
 
 @param hours   a twenty four hour value from 0-23
 @param minutes a minute value that is a multiple of 15
 */
- (void) setStartHour:(int)hours minutes:(int)minutes;

/**
 Sets the End Time value from an Hour/Minute pair.
 
 @param hours   a twenty four hour value from 0-23
 @param minutes a minute value that is a multiple of 15
 */
- (void) setEndHour:(int)hours minutes:(int)minutes;

/**
 @return string representing Days for the access
 */
- (NSString*) readableDaysOfWeek;


/**
 Creates a developer friendly NSDictionary representation of this object
 
 @return an NSDictionary
 */
- (NSDictionary*) toDictionary;

@end

NS_ASSUME_NONNULL_END
