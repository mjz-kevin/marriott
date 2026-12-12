//
//  TRMetering.h
//  TRFramework
//
//  Created by Vineela Janjirala on 30/07/20.
//  Copyright © 2020 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 Represents a module installation metering
 */
@interface TRMetering : NSObject

/**
 The metering ID
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber *meteringID;

/**
 The From Owner ID
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber *fromOwnerID;

/**
 The To Owner ID
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber *toOwnerID;

/**
 The number of installs allowed
 */
@property (nonnull, nonatomic, strong, readonly) NSNumber *amount;

@end
