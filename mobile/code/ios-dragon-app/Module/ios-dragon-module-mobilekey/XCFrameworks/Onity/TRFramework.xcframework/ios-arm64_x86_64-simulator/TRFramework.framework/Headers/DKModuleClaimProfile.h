//
//  DKModuleClaimProfile.h
//  TRFramework
//
//  Created by Rhonda DeVore on 1/17/24.
//  Copyright © 2024 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

@class DKModuleAccessHours;

NS_ASSUME_NONNULL_BEGIN
/**
 DKModuleClaimProfile represents the configurable fields for a Next Gen module
 that are set during the claim process.
 */
@interface DKModuleClaimProfile : NSObject

/**
 Access hours of the object
 */
@property (nullable, strong, nonatomic, readwrite) DKModuleAccessHours* accessHours;



/**
 Creates a default `DKModuleClaimProfile` object

 @return an instance of DKModuleClaimProfile
 */
- (instancetype) init;


@end


NS_ASSUME_NONNULL_END
