//
//  DKModuleAccessHours.h
//  TRFramework
//
//  Created by Rhonda DeVore on 1/17/24.
//  Copyright © 2024 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>


@class DKModuleTimeWindow;

NS_ASSUME_NONNULL_BEGIN
/**
 DKModuleAccessHours represents the configurable time slots for a Next Gen
 module.
 */
@interface DKModuleAccessHours : NSObject

/**
 Monday access hours
 */
@property (nullable, strong, nonatomic, readwrite) DKModuleTimeWindow* mondayAccessHours;

/**
 Tuesday access hours
 */
@property (nullable, strong, nonatomic, readwrite) DKModuleTimeWindow* tuesdayAccessHours;

/**
 Wednesday access hours
 */
@property (nullable, strong, nonatomic, readwrite) DKModuleTimeWindow* wednesdayAccessHours;

/**
 Thursday access hours
 */
@property (nullable, strong, nonatomic, readwrite) DKModuleTimeWindow* thursdayAccessHours;

/**
 Friday access hours
 */
@property (nullable, strong, nonatomic, readwrite) DKModuleTimeWindow* fridayAccessHours;

/**
 Saturday access hours
 */
@property (nullable, strong, nonatomic, readwrite) DKModuleTimeWindow* saturdayAccessHours;

/**
 Sunday access hours
 */
@property (nullable, strong, nonatomic, readwrite) DKModuleTimeWindow* sundayAccessHours;


/**
 Creates a default `DKModuleAccessHours` object

 @return an instance of DKModuleAccessHours
 */
- (instancetype) init;


/**
 Creates a developer friendly NSDictionary representation of this object
 
 @return an NSDictionary
 */
- (NSDictionary*) toDictionary;

@end


NS_ASSUME_NONNULL_END
