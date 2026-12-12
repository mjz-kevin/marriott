//
//  TRFirmwareImage.h
//  TRFramework
//
//  Created by Ryan DeVore on 11/5/18.
//  Copyright © 2018 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 Represents a single firmware image
 */
@interface TRFirmwareImage : NSObject

/**
 Formatted version string, i.e. - 5.7
 */
@property (nonatomic, copy, readonly, nonnull) NSString* version;

/**
 Long form of the component name, i.e. - Main Controller
 */
@property (nonatomic, copy, readonly, nonnull) NSString* friendlyName;

/**
 Short form of the component name, i.e. - CP
 */
@property (nonatomic, copy, readonly, nonnull) NSString* shortName;

/**
 The Component Index for this image
 */
@property (assign, nonatomic, readonly) NSInteger componentIndex;

/**
 The firmware image format. Either S-Record or Binary
 */
@property (nonatomic, copy, readonly, nonnull) NSString* format;

@end
