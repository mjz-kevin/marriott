//
//  DKWriteConfigRequest.h
//  TRFramework
//
//  Created by Rhonda DeVore on 12/26/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>

@class TRBrokerConfig;

NS_ASSUME_NONNULL_BEGIN

/**
 A request to perform a Write Config operation on a DirectKey™ module
 */
@interface DKWriteConfigRequest : DKOperationRequest

/**
 `TRBrokerConfig` that will be written during the operation
 */
@property (nonnull, strong, nonatomic, readwrite) TRBrokerConfig* config;


/**
 Creation without a `config` object unavailable.
 
 Use the following to create the object:
 + ``-[DKWriteConfigRequest init:authentication:config:]``
 */
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication NS_UNAVAILABLE;

/**
 Creates a DKWriteConfigRequest
 
 @param device a `TRDevice` obtained during BLE discovery
 @param authentication the `DKOperationAuthentication` to use for the operation
 @param config the `TRBrokerConfig` to write during this operation
 */
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication
               config:(nonnull TRBrokerConfig*)config;

@end

NS_ASSUME_NONNULL_END
