//
//  DKReadConfigResponse.h
//  TRFramework
//
//  Created by Rhonda DeVore on 11/14/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationResponse.h>
#import <TRFramework/TRBrokerConfig.h>

NS_ASSUME_NONNULL_BEGIN
/**
 Response from a Read Config operation
 
 @note See base class `DKOperationResponse` for additional properties.
 */
@interface DKReadConfigResponse : DKOperationResponse

/**
 The `TRBrokerConfig` that was read during the operation
 */
@property (nonatomic, strong, nullable) TRBrokerConfig* brokerConfig;

@end

NS_ASSUME_NONNULL_END
