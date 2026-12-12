//
//  DKPrimaryOpenRequest.h
//  TRFramework
//
//  Created by Rhonda DeVore on 5/26/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>

NS_ASSUME_NONNULL_BEGIN
/**
 An operation request to perform a Primary Open operation on a DirectKey™ module
 */
@interface DKPrimaryOpenRequest : DKOperationRequest

/**
 Flag indicating that if a time error occurs, the framework should attempt
 an online RTC update before re-attempting the original operation.
 */
@property (nonatomic, assign) BOOL updateRtcIfNeeded;

/**
Use the following to create the object:
+ ``-[DKPrimaryOpenRequest init:authentication:updateRtcIfNeeded:]``
*/
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication NS_UNAVAILABLE;

/**
 Creates a DKPrimaryOpenRequest.
 
 @param device a `TRDevice` obtained during BLE discovery
 @param authentication the `DKOperationAuthentication` to use for the operation
 @param updateRtcIfNeeded flag indicating that if a time error occurs, the
 framework should attempt an online RTC update before re-attempting the
 original operation.
 */
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication
     updateRtcIfNeeded:(BOOL)updateRtcIfNeeded;

@end

NS_ASSUME_NONNULL_END
