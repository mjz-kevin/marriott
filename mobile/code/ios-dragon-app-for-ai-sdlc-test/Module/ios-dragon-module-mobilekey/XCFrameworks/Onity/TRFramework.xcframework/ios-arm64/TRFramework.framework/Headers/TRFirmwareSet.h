//
//  TRFirmwareSet.h
//  TRFramework
//
//  Created by Ryan DeVore on 11/2/18.
//  Copyright © 2018 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

@class TRFirmwareImage;

/**
 Represents a grouping of firmware files used to update a DirectKey™ Module.
 */
@interface TRFirmwareSet : NSObject

/**
 The name of the Firmware Set
 */
@property (nonnull, nonatomic, copy, readonly) NSString* name;

/**
 The version of the Firmware Set.
 */
@property (nonnull, nonatomic, copy, readonly) NSString* version;

/**
 The Product code this firmware set belongs to.
 */
@property (nonnull, nonatomic, copy, readonly) NSString* product;

/**
 The source of the Firmware Set, i.e. - Server or SideLoad
 */
@property (nonnull, nonatomic, copy, readonly) NSString* source;

/**
 List of `TRFirmwareImage` contained in this firmware set.
 */
@property (nonnull, nonatomic, strong, readonly) NSArray<TRFirmwareImage*>* images;


/**
 * Single line summary of the firmware images, i.e. - CP 5.5 ST 3.1 AP 5.13
 *
 * @return string
 */
- (nonnull NSString*) firmwareVersionSummary;

@end
