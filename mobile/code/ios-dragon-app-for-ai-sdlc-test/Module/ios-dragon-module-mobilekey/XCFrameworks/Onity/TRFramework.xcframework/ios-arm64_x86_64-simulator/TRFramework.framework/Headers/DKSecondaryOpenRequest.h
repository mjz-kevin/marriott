//
//  DKSecondaryOpenRequest.h
//  TRFramework
//
//  Created by Rhonda DeVore on 7/15/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>

NS_ASSUME_NONNULL_BEGIN

/**
 A request to perform a Secondary Open operation on a DirectKey™ module
 */
@interface DKSecondaryOpenRequest : DKOperationRequest

/**
 Creates a DKSecondaryOpenRequest
 
 @param device a `TRDevice` obtained during BLE discovery
 @param authentication the `DKOperationAuthentication` to use for the operation
 @param shouldReadConfig flag indicating that a read broker config should also
 be performed prior to operation.
 */
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication
     shouldReadConfig:(BOOL)shouldReadConfig;

@end

NS_ASSUME_NONNULL_END
