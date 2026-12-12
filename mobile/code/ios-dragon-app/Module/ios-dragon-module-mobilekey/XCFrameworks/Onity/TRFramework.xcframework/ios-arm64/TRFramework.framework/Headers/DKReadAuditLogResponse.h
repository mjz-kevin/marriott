//
//  DKReadAuditLogResponse.h
//  TRFramework
//
//  Created by Rhonda DeVore on 6/9/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationResponse.h>
#import <TRFramework/DKAuditLogRecord.h>
#import <TRFramework/DKOperationRequest.h>

@class TRBrokerConfig;

NS_ASSUME_NONNULL_BEGIN
/**
 Response from a Read Audit Log operation
 
 @note See base class `DKOperationResponse` for additional properties.
 */
@interface DKReadAuditLogResponse : DKOperationResponse

/**
 A list of `DKAuditLogRecord` objects that were read during the operation
 */
@property (nonatomic, nullable, strong, readonly) NSArray<DKAuditLogRecord*>* results;

/**
 The `TRBrokerConfig` that was read during the operation
 */
@property (nonatomic, strong, nullable) TRBrokerConfig* brokerConfig;

@end

NS_ASSUME_NONNULL_END
