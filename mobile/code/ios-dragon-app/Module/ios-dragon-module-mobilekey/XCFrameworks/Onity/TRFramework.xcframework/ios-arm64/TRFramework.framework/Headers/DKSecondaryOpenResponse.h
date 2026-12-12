//
//  DKSecondaryOpenResponse.h
//  TRFramework
//
//  Created by Rhonda DeVore on 7/15/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationResponse.h>
#import <TRFramework/DKOperationRequest.h>

@class TRBrokerConfig;

NS_ASSUME_NONNULL_BEGIN
/**
 Response to a Secondary Open operation
 
 @note See base class `DKOperationResponse` for additional properties.
 */
@interface DKSecondaryOpenResponse : DKOperationResponse

/**
 The `TRBrokerConfig` that was read during the operation
 */
@property (nonatomic, strong, nullable) TRBrokerConfig* brokerConfig;

@end

NS_ASSUME_NONNULL_END
