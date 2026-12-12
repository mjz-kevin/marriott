//
//  TRComponentVersion.h
//  TRFramework
//
//  Created by Ryan DeVore on 10/3/18.
//  Copyright © 2018 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 Describes a single firmware image inside a DirectKey™ module.
 */
@interface TRComponentVersion : NSObject

/**
 The Major part of the version
 */
@property (assign, readonly) UInt8 major;

/**
 The Minor part of the version
 */
@property (assign, readonly) UInt8 minor;

/**
 Version description
 */
@property (nonatomic, copy, readonly, nonnull) NSString* version;

/**
 * @return Formatted Major.Minor version string
 */
- (nonnull NSString*) formattedVersion;

/**
 * @return Version Component Friendly name
 */
- (nonnull NSString*) friendlyName;

/**
 * @return Version Component Short Name
 */
- (nonnull NSString*) shortName;

/**
 * @return formatted string with short name and version, formatted as 'ShortName: Version'
 */
- (nonnull NSString*) shortNameAndVersion;

@end
